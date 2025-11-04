package org.vn.az_shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.vn.az_shop.model.UploadSession;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IUploadSessionRepository extends JpaRepository<UploadSession, String> {

    // Tìm session đã hết hạn
    List<UploadSession> findByExpiresAtBeforeAndStatusNot(LocalDateTime expiryTime, UploadSession.UploadStatus status);
    
    // Xóa session hết hạn
    @Modifying
    @Query("DELETE FROM UploadSession u WHERE u.expiresAt < :expiryTime AND u.status != 'COMPLETED'")
    void deleteExpiredSessions(@Param("expiryTime") LocalDateTime expiryTime);

    // Tìm session theo file hash (để tránh upload trùng)
    UploadSession findByFileHashAndStatus(String fileHash, UploadSession.UploadStatus status);
}
