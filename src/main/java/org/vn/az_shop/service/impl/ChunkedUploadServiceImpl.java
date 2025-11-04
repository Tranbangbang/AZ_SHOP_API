package org.vn.az_shop.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.vn.az_shop.dto.response.ChunkUploadResponse;
import org.vn.az_shop.exception.ResourceNotFoundException;
import org.vn.az_shop.model.Account;
import org.vn.az_shop.model.UploadSession;
import org.vn.az_shop.repository.IAccountRepository;
import org.vn.az_shop.repository.IUploadSessionRepository;
import org.vn.az_shop.service.IChunkedUploadService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class ChunkedUploadServiceImpl implements IChunkedUploadService {

    @Value("${file.upload.dir}")
    private String uploadDir;

    @Value("${file.base-url}")
    private String baseUrl;

    @Autowired
    private IUploadSessionRepository uploadSessionRepository;

    @Autowired
    private IAccountRepository accountRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public ChunkUploadResponse initializeUpload(String fileName, Long fileSize, String fileHash, 
                                              Integer totalChunks, String folder, Long userId) {
        try {
            log.info("Initializing chunked upload for file: {}, size: {}, chunks: {}", fileName, fileSize, totalChunks);

            // Validate user
            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            // Check if file already exists
            UploadSession existingSession = uploadSessionRepository.findByFileHashAndStatus(fileHash, UploadSession.UploadStatus.COMPLETED);
            if (existingSession != null) {
                return ChunkUploadResponse.builder()
                        .uploadId(existingSession.getUploadId())
                        .fileName(existingSession.getFileName())
                        .fileUrl(existingSession.getFinalFileUrl())
                        .fileSize(existingSession.getFileSize())
                        .uploadCompleted(true)
                        .success(true)
                        .message("File đã tồn tại")
                        .progressPercent(100.0)
                        .build();
            }

            // Generate upload ID
            String uploadId = UUID.randomUUID().toString();

            // Create temp directory for chunks
            String tempDir = createTempDirectory(uploadId);

            // Create upload session
            UploadSession session = UploadSession.builder()
                    .uploadId(uploadId)
                    .fileName(fileName)
                    .fileSize(fileSize)
                    .fileHash(fileHash)
                    .totalChunks(totalChunks)
                    .uploadedChunks("[]") // Empty JSON array
                    .folder(folder != null ? folder : "videos")
                    .status(UploadSession.UploadStatus.IN_PROGRESS)
                    .tempDir(tempDir)
                    .expiresAt(LocalDateTime.now().plusHours(24)) // Hết hạn sau 24h

                    .build();

            UploadSession savedSession = uploadSessionRepository.save(session);

            return ChunkUploadResponse.builder()
                    .uploadId(uploadId)
                    .fileName(fileName)
                    .fileSize(fileSize)
                    .totalChunks(totalChunks)
                    .uploadCompleted(false)
                    .success(true)
                    .message("Khởi tạo upload thành công")
                    .uploadedChunks(new ArrayList<>())
                    .missingChunks(generateMissingChunksList(totalChunks, new ArrayList<>()))
                    .progressPercent(0.0)
                    .build();

        } catch (Exception e) {
            log.error("Error initializing upload", e);
            throw new RuntimeException("Lỗi khởi tạo upload: " + e.getMessage());
        }
    }

    @Override
    public ChunkUploadResponse uploadChunk(String uploadId, Integer chunkIndex, MultipartFile chunkFile) {
        try {
            log.info("Uploading chunk {} for upload ID: {}", chunkIndex, uploadId);

            // Get upload session
            UploadSession session = uploadSessionRepository.findById(uploadId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy upload session"));

            // Check session status
            if (session.getStatus() != UploadSession.UploadStatus.IN_PROGRESS) {
                throw new RuntimeException("Upload session không ở trạng thái IN_PROGRESS");
            }

            // Check expiry
            if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
                session.setStatus(UploadSession.UploadStatus.EXPIRED);
                uploadSessionRepository.save(session);
                throw new RuntimeException("Upload session đã hết hạn");
            }

            // Validate chunk index
            if (chunkIndex < 0 || chunkIndex >= session.getTotalChunks()) {
                throw new RuntimeException("Chunk index không hợp lệ: " + chunkIndex);
            }

            // Save chunk to temp directory
            String chunkFileName = String.format("chunk_%d", chunkIndex);
            Path chunkPath = Paths.get(session.getTempDir(), chunkFileName);
            Files.copy(chunkFile.getInputStream(), chunkPath, StandardCopyOption.REPLACE_EXISTING);

            // Update uploaded chunks list
            List<Integer> uploadedChunks = getUploadedChunksList(session.getUploadedChunks());
            if (!uploadedChunks.contains(chunkIndex)) {
                uploadedChunks.add(chunkIndex);
                Collections.sort(uploadedChunks);
            }

            // Update session
            session.setUploadedChunks(objectMapper.writeValueAsString(uploadedChunks));
            session.setUpdatedAt(LocalDateTime.now());

            // Check if all chunks uploaded
            boolean allChunksUploaded = uploadedChunks.size() == session.getTotalChunks();
            if (allChunksUploaded) {
                // Auto complete upload
                return completeUpload(uploadId);
            }

            uploadSessionRepository.save(session);

            List<Integer> missingChunks = generateMissingChunksList(session.getTotalChunks(), uploadedChunks);
            double progressPercent = (double) uploadedChunks.size() / session.getTotalChunks() * 100;

            return ChunkUploadResponse.builder()
                    .uploadId(uploadId)
                    .chunkIndex(chunkIndex)
                    .totalChunks(session.getTotalChunks())
                    .chunkUploaded(true)
                    .uploadCompleted(false)
                    .fileName(session.getFileName())
                    .fileSize(session.getFileSize())
                    .success(true)
                    .message("Upload chunk thành công")
                    .uploadedChunks(uploadedChunks)
                    .missingChunks(missingChunks)
                    .progressPercent(progressPercent)
                    .build();

        } catch (Exception e) {
            log.error("Error uploading chunk", e);
            throw new RuntimeException("Lỗi upload chunk: " + e.getMessage());
        }
    }

    @Override
    public ChunkUploadResponse completeUpload(String uploadId) {
        try {
            log.info("Completing upload for ID: {}", uploadId);

            // Get upload session
            UploadSession session = uploadSessionRepository.findById(uploadId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy upload session"));

            // Verify all chunks uploaded
            List<Integer> uploadedChunks = getUploadedChunksList(session.getUploadedChunks());
            if (uploadedChunks.size() != session.getTotalChunks()) {
                throw new RuntimeException("Chưa upload đủ tất cả chunks");
            }

            // Merge chunks
            String finalFilePath = mergeChunks(session);

            // Verify merged file
            if (!verifyMergedFile(finalFilePath, session.getFileHash())) {
                throw new RuntimeException("File sau khi merge không khớp với hash gốc");
            }

            // Generate final URL
            String finalFileName = Paths.get(finalFilePath).getFileName().toString();
            String fileUrl = baseUrl + "/" + session.getFolder() + "/" + finalFileName;

            // Update session
            session.setStatus(UploadSession.UploadStatus.COMPLETED);
            session.setFinalFilePath(finalFilePath);
            session.setFinalFileUrl(fileUrl);
            session.setCompletedAt(LocalDateTime.now());
            uploadSessionRepository.save(session);

            // Cleanup temp directory
            cleanupTempDirectory(session.getTempDir());

            log.info("Upload completed successfully for ID: {}", uploadId);

            return ChunkUploadResponse.builder()
                    .uploadId(uploadId)
                    .fileName(session.getFileName())
                    .fileUrl(fileUrl)
                    .fileSize(session.getFileSize())
                    .totalChunks(session.getTotalChunks())
                    .uploadCompleted(true)
                    .success(true)
                    .message("Upload hoàn thành thành công")
                    .uploadedChunks(uploadedChunks)
                    .progressPercent(100.0)
                    .build();

        } catch (Exception e) {
            log.error("Error completing upload", e);
            throw new RuntimeException("Lỗi hoàn thành upload: " + e.getMessage());
        }
    }

    @Override
    public void cancelUpload(String uploadId) {
        try {
            log.info("Cancelling upload for ID: {}", uploadId);

            UploadSession session = uploadSessionRepository.findById(uploadId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy upload session"));

            // Update status
            session.setStatus(UploadSession.UploadStatus.CANCELLED);
            uploadSessionRepository.save(session);

            // Cleanup temp directory
            cleanupTempDirectory(session.getTempDir());

            log.info("Upload cancelled successfully for ID: {}", uploadId);

        } catch (Exception e) {
            log.error("Error cancelling upload", e);
            throw new RuntimeException("Lỗi hủy upload: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ChunkUploadResponse getUploadStatus(String uploadId) {
        UploadSession session = uploadSessionRepository.findById(uploadId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy upload session"));

        List<Integer> uploadedChunks = getUploadedChunksList(session.getUploadedChunks());
        List<Integer> missingChunks = generateMissingChunksList(session.getTotalChunks(), uploadedChunks);
        double progressPercent = (double) uploadedChunks.size() / session.getTotalChunks() * 100;

        return ChunkUploadResponse.builder()
                .uploadId(uploadId)
                .fileName(session.getFileName())
                .fileUrl(session.getFinalFileUrl())
                .fileSize(session.getFileSize())
                .totalChunks(session.getTotalChunks())
                .uploadCompleted(session.getStatus() == UploadSession.UploadStatus.COMPLETED)
                .success(true)
                .message("Lấy trạng thái thành công")
                .uploadedChunks(uploadedChunks)
                .missingChunks(missingChunks)
                .progressPercent(progressPercent)
                .build();
    }

    @Override
    public List<ChunkUploadResponse> getUserUploads(Long userId) {
        return List.of();
    }


    @Override
    public ChunkUploadResponse checkFileExists(String fileHash) {
        UploadSession existingSession = uploadSessionRepository.findByFileHashAndStatus(fileHash, UploadSession.UploadStatus.COMPLETED);
        
        if (existingSession != null) {
            return ChunkUploadResponse.builder()
                    .uploadId(existingSession.getUploadId())
                    .fileName(existingSession.getFileName())
                    .fileUrl(existingSession.getFinalFileUrl())
                    .fileSize(existingSession.getFileSize())
                    .uploadCompleted(true)
                    .success(true)
                    .message("File đã tồn tại")
                    .progressPercent(100.0)
                    .build();
        }
        
        return ChunkUploadResponse.builder()
                .success(false)
                .message("File chưa tồn tại")
                .build();
    }

    @Override
    public void cleanupExpiredSessions() {
        try {
            log.info("Cleaning up expired upload sessions");
            
            LocalDateTime now = LocalDateTime.now();
            List<UploadSession> expiredSessions = uploadSessionRepository.findByExpiresAtBeforeAndStatusNot(
                    now, UploadSession.UploadStatus.COMPLETED);
            
            for (UploadSession session : expiredSessions) {
                cleanupTempDirectory(session.getTempDir());
            }
            
            uploadSessionRepository.deleteExpiredSessions(now);
            log.info("Cleaned up {} expired sessions", expiredSessions.size());
            
        } catch (Exception e) {
            log.error("Error cleaning up expired sessions", e);
        }
    }

    // Helper methods
    private String createTempDirectory(String uploadId) throws IOException {
        Path tempPath = Paths.get(uploadDir, "temp", uploadId);
        Files.createDirectories(tempPath);
        return tempPath.toString();
    }

    private String mergeChunks(UploadSession session) throws IOException {
        log.info("Merging chunks for upload ID: {}", session.getUploadId());

        // Create final file path
        String finalFileName = generateUniqueFileName(session.getFileName());
        Path finalPath = Paths.get(uploadDir, session.getFolder(), finalFileName);
        Files.createDirectories(finalPath.getParent());

        // Merge chunks in order
        try (FileOutputStream fos = new FileOutputStream(finalPath.toFile())) {
            for (int i = 0; i < session.getTotalChunks(); i++) {
                Path chunkPath = Paths.get(session.getTempDir(), String.format("chunk_%d", i));
                if (!Files.exists(chunkPath)) {
                    throw new RuntimeException("Thiếu chunk: " + i);
                }
                
                try (FileInputStream fis = new FileInputStream(chunkPath.toFile())) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                    }
                }
            }
        }

        log.info("Chunks merged successfully to: {}", finalPath);
        return finalPath.toString();
    }

    private boolean verifyMergedFile(String filePath, String expectedHash) {
        try {
            String actualHash = calculateFileHash(filePath);
            return expectedHash.equalsIgnoreCase(actualHash);
        } catch (Exception e) {
            log.error("Error verifying merged file", e);
            return false;
        }
    }

    private String calculateFileHash(String filePath) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        try (FileInputStream fis = new FileInputStream(filePath)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                md.update(buffer, 0, bytesRead);
            }
        }
        
        byte[] hashBytes = md.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private void cleanupTempDirectory(String tempDir) {
        try {
            Path tempPath = Paths.get(tempDir);
            if (Files.exists(tempPath)) {
                Files.walk(tempPath)
                        .sorted(Comparator.reverseOrder())
                        .map(Path::toFile)
                        .forEach(File::delete);
                log.info("Cleaned up temp directory: {}", tempDir);
            }
        } catch (Exception e) {
            log.error("Error cleaning up temp directory: {}", tempDir, e);
        }
    }

    private String generateUniqueFileName(String originalFileName) {
        String extension = "";
        int lastDotIndex = originalFileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            extension = originalFileName.substring(lastDotIndex);
        }
        
        return "video_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
    }

    private List<Integer> getUploadedChunksList(String uploadedChunksJson) {
        try {
            if (uploadedChunksJson == null || uploadedChunksJson.trim().isEmpty()) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(uploadedChunksJson, new TypeReference<List<Integer>>() {});
        } catch (Exception e) {
            log.error("Error parsing uploaded chunks JSON", e);
            return new ArrayList<>();
        }
    }

    private List<Integer> generateMissingChunksList(Integer totalChunks, List<Integer> uploadedChunks) {
        List<Integer> missingChunks = new ArrayList<>();
        for (int i = 0; i < totalChunks; i++) {
            if (!uploadedChunks.contains(i)) {
                missingChunks.add(i);
            }
        }
        return missingChunks;
    }

    private ChunkUploadResponse convertToResponse(UploadSession session) {
        List<Integer> uploadedChunks = getUploadedChunksList(session.getUploadedChunks());
        List<Integer> missingChunks = generateMissingChunksList(session.getTotalChunks(), uploadedChunks);
        double progressPercent = (double) uploadedChunks.size() / session.getTotalChunks() * 100;

        return ChunkUploadResponse.builder()
                .uploadId(session.getUploadId())
                .fileName(session.getFileName())
                .fileUrl(session.getFinalFileUrl())
                .fileSize(session.getFileSize())
                .totalChunks(session.getTotalChunks())
                .uploadCompleted(session.getStatus() == UploadSession.UploadStatus.COMPLETED)
                .success(true)
                .message("Lấy thông tin thành công")
                .uploadedChunks(uploadedChunks)
                .missingChunks(missingChunks)
                .progressPercent(progressPercent)
                .build();
    }
}
