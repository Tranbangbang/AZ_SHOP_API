package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vn.az_shop.dto.request.BannerFilterRequest;
import org.vn.az_shop.dto.request.CreateBannerRequest;
import org.vn.az_shop.dto.request.UpdateBannerRequest;
import org.vn.az_shop.dto.response.BannerResponse;
import org.vn.az_shop.exception.ResourceNotFoundException;
import org.vn.az_shop.model.Account;
import org.vn.az_shop.model.Banner;
import org.vn.az_shop.repository.IAccountRepository;
import org.vn.az_shop.repository.IBannerRepository;
import org.vn.az_shop.service.IBannerService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class BannerServiceImpl implements IBannerService {

    @Autowired
    private IBannerRepository bannerRepository;

    @Autowired
    private IAccountRepository accountRepository;

    @Override
    public synchronized BannerResponse createBanner(CreateBannerRequest request, Long userId) {
        try {
            log.info("Creating banner with title: {}", request.getTitle());

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            // Logic xử lý sortOrder
            Integer finalSortOrder = determineSortOrder(request.getSortOrder(), request.getPosition());
            request.setSortOrder(finalSortOrder);
            log.info("Final sortOrder: {} for position: {}", finalSortOrder, request.getPosition());

            Banner banner = Banner.builder()
                    .title(request.getTitle())
                    .description(request.getDescription())
                    .imageUrl(request.getImageUrl())
                    .linkUrl(request.getLinkUrl())
                    .position(request.getPosition())
                    .sortOrder(request.getSortOrder())
                    .isActive(request.getIsActive())
                    .startDate(request.getStartDate())
                    .endDate(request.getEndDate())

                    .build();

            Banner savedBanner = bannerRepository.save(banner);
            log.info("Banner created successfully with ID: {}", savedBanner.getId());

            return convertToBannerResponse(savedBanner);

        } catch (Exception e) {
            log.error("Error creating banner", e);
            throw new RuntimeException("Đã xảy ra lỗi khi tạo banner: " + e.getMessage());
        }
    }

    @Override
    public BannerResponse updateBanner(Long bannerId, UpdateBannerRequest request, Long userId) {
        try {
            log.info("Updating banner with ID: {}", bannerId);

            Banner banner = bannerRepository.findById(bannerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy banner"));

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            // Lưu sortOrder và position cũ để swap
            Integer oldSortOrder = banner.getSortOrder();
            Integer oldPosition = banner.getPosition();

            // Update fields
            banner.setTitle(request.getTitle());
            banner.setDescription(request.getDescription());
            banner.setImageUrl(request.getImageUrl());
            banner.setLinkUrl(request.getLinkUrl());
            banner.setPosition(request.getPosition());
            banner.setStartDate(request.getStartDate());
            banner.setEndDate(request.getEndDate());


            if (request.getIsActive() != null) {
                banner.setIsActive(request.getIsActive());
            }

            // Xử lý swap sortOrder nếu có thay đổi
            if (request.getSortOrder() != null && !request.getSortOrder().equals(oldSortOrder)) {
                handleSortOrderSwap(banner, oldSortOrder, request.getSortOrder(), request.getPosition());
            } else if (request.getSortOrder() != null) {
                banner.setSortOrder(request.getSortOrder());
            }

            Banner updatedBanner = bannerRepository.save(banner);
            log.info("Banner updated successfully with ID: {}", updatedBanner.getId());

            return convertToBannerResponse(updatedBanner);

        } catch (ResourceNotFoundException e) {
            log.error("Banner not found", e);
            throw e;
        } catch (Exception e) {
            log.error("Error updating banner", e);
            throw new RuntimeException("Đã xảy ra lỗi khi cập nhật banner: " + e.getMessage());
        }
    }

    @Override
    public void deleteBanner(Long bannerId) {
        try {
            log.info("Deleting banner with ID: {}", bannerId);

            Banner banner = bannerRepository.findById(bannerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy banner"));

            bannerRepository.delete(banner);
            log.info("Banner deleted successfully with ID: {}", bannerId);

        } catch (ResourceNotFoundException e) {
            log.error("Banner not found", e);
            throw e;
        } catch (Exception e) {
            log.error("Error deleting banner", e);
            throw new RuntimeException("Đã xảy ra lỗi khi xóa banner: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public BannerResponse getBannerById(Long bannerId) {
        try {
            log.info("Getting banner with ID: {}", bannerId);

            Banner banner = bannerRepository.findById(bannerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy banner"));

            return convertToBannerResponse(banner);

        } catch (ResourceNotFoundException e) {
            log.error("Banner not found", e);
            throw e;
        } catch (Exception e) {
            log.error("Error getting banner", e);
            throw new RuntimeException("Đã xảy ra lỗi khi lấy thông tin banner: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BannerResponse> getAllBanners(BannerFilterRequest filterRequest) {
        try {
            log.info("Getting banners with filters: {}", filterRequest);

            // Tạo Sort object
            Sort sort = createSort(filterRequest.getSortBy(), filterRequest.getSortDirection());
            
            // Tạo Pageable
            Pageable pageable = PageRequest.of(
                    filterRequest.getPage(), 
                    filterRequest.getSize(), 
                    sort
            );

            // Gọi repository với filters
            Page<Banner> bannerPage = bannerRepository.findBannersWithFilters(
                    filterRequest.getKeyword(),
                    filterRequest.getIsActive(),
                    filterRequest.getPosition(),
                    filterRequest.getStartDate(),
                    filterRequest.getEndDate(),
                    pageable
            );

            // Convert sang BannerResponse
            return bannerPage.map(this::convertToBannerResponse);

        } catch (Exception e) {
            log.error("Error getting banners with filters", e);
            throw new RuntimeException("Đã xảy ra lỗi khi lấy danh sách banner: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<BannerResponse> getActiveBanners() {
        try {
            log.info("Getting active banners");

            List<Banner> banners = bannerRepository.findActiveBannersAtTime(LocalDateTime.now());
            return banners.stream()
                    .map(this::convertToBannerResponse)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting active banners", e);
            throw new RuntimeException("Đã xảy ra lỗi khi lấy danh sách banner đang hoạt động: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<BannerResponse> getBannersByPosition(Integer position) {
        try {
            log.info("Getting banners by position: {}", position);

            List<Banner> banners = bannerRepository.findByPositionAndIsActiveOrderBySortOrderAsc(position, true);
            return banners.stream()
                    .map(this::convertToBannerResponse)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting banners by position", e);
            throw new RuntimeException("Đã xảy ra lỗi khi lấy danh sách banner theo vị trí: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<BannerResponse> getActiveBannersByPosition(Integer position) {
        try {
            log.info("Getting active banners by position: {}", position);

            List<Banner> banners = bannerRepository.findActiveBannersByPositionAtTime(position, LocalDateTime.now());
            return banners.stream()
                    .map(this::convertToBannerResponse)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting active banners by position", e);
            throw new RuntimeException("Đã xảy ra lỗi khi lấy danh sách banner đang hoạt động theo vị trí: " + e.getMessage());
        }
    }

    @Override
    public BannerResponse toggleBannerStatus(Long bannerId, Long userId) {
        try {
            log.info("Toggling banner status for ID: {}", bannerId);

            Banner banner = bannerRepository.findById(bannerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy banner"));

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            banner.setIsActive(!banner.getIsActive());

            Banner updatedBanner = bannerRepository.save(banner);
            log.info("Banner status toggled successfully for ID: {}", bannerId);

            return convertToBannerResponse(updatedBanner);

        } catch (ResourceNotFoundException e) {
            log.error("Banner or user not found", e);
            throw e;
        } catch (Exception e) {
            log.error("Error toggling banner status", e);
            throw new RuntimeException("Đã xảy ra lỗi khi thay đổi trạng thái banner: " + e.getMessage());
        }
    }

    @Override
    public void updateBannerSortOrder(Long bannerId, Integer newSortOrder, Long userId) {
        try {
            log.info("Updating banner sort order for ID: {} to {}", bannerId, newSortOrder);

            Banner banner = bannerRepository.findById(bannerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy banner"));

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            banner.setSortOrder(newSortOrder);

            bannerRepository.save(banner);
            log.info("Banner sort order updated successfully for ID: {}", bannerId);

        } catch (ResourceNotFoundException e) {
            log.error("Banner or user not found", e);
            throw e;
        } catch (Exception e) {
            log.error("Error updating banner sort order", e);
            throw new RuntimeException("Đã xảy ra lỗi khi cập nhật thứ tự banner: " + e.getMessage());
        }
    }

    @Override
    public BannerResponse swapBannerSortOrder(Long bannerId, Integer newSortOrder, Long userId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalBanners() {
        return bannerRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long getActiveBannersCount() {
        return bannerRepository.countByIsActive(true);
    }

    @Override
    @Transactional(readOnly = true)
    public long getBannersByPositionCount(Integer position) {
        return bannerRepository.countByPosition(position);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> debugSortOrdersByPosition(Integer position) {
        try {
            Map<String, Object> debug = new HashMap<>();

            // Lấy tất cả banner trong position (cả active và inactive)
            List<Banner> allBanners = bannerRepository.findByPositionOrderBySortOrderAsc(position);
            List<Banner> activeBanners = bannerRepository.findByPositionAndIsActiveOrderBySortOrderAsc(position, true);
            List<Map<String, Object>> allBannerDetails = allBanners.stream().map(banner -> {
                Map<String, Object> detail = new HashMap<>();
                detail.put("id", banner.getId());
                detail.put("title", banner.getTitle());
                detail.put("sortOrder", banner.getSortOrder());
                detail.put("isActive", banner.getIsActive());
                return detail;
            }).collect(Collectors.toList());

            // Lấy tất cả sortOrder
            List<Integer> allSortOrders = bannerRepository.findAllSortOrdersByPosition(position);

            // Lấy max sortOrder
            Integer maxSortOrder = bannerRepository.findMaxSortOrderByPosition(position);

            debug.put("position", position);
            debug.put("totalBanners", allBanners.size());
            debug.put("activeBanners", activeBanners.size());
            debug.put("allBannerDetails", allBannerDetails);
            debug.put("allSortOrders", allSortOrders);
            debug.put("maxSortOrder", maxSortOrder);
            debug.put("nextSortOrder", maxSortOrder + 1);

            return debug;
        } catch (Exception e) {
            log.error("Error debugging sort orders for position: {}", position, e);
            throw new RuntimeException("Lỗi debug sortOrder: " + e.getMessage());
        }
    }

    private BannerResponse convertToBannerResponse(Banner banner) {
        return BannerResponse.builder()
                .id(banner.getId())
                .title(banner.getTitle())
                .description(banner.getDescription())
                .imageUrl(banner.getImageUrl())
                .linkUrl(banner.getLinkUrl())
                .position(banner.getPosition())
                .positionName(getPositionName(banner.getPosition()))
                .sortOrder(banner.getSortOrder())
                .isActive(banner.getIsActive())
                .startDate(banner.getStartDate())
                .endDate(banner.getEndDate())
                .createdAt(banner.getCreatedAt())
                .updatedAt(banner.getUpdatedAt())
                .build();
    }

    private String getPositionName(Integer position) {
        if (position == null) return "Không xác định";
        
        switch (position) {
            case 1: return "Header";
            case 2: return "Sidebar";
            case 3: return "Footer";
            case 4: return "Home Slider";
            case 5: return "Category Page";
            case 6: return "Product Page";
            default: return "Vị trí " + position;
        }
    }

    private Sort createSort(String sortBy, String sortDirection) {
        // Validate sortBy
        String validSortBy;
        switch (sortBy.toLowerCase()) {
            case "title":
                validSortBy = "title";
                break;
            case "position":
                validSortBy = "position";
                break;
            case "sortorder":
            case "sort_order":
                validSortBy = "sortOrder";
                break;
            case "createdat":
            case "created_at":
                validSortBy = "createdAt";
                break;
            case "updatedat":
            case "updated_at":
                validSortBy = "updatedAt";
                break;
            case "isactive":
            case "is_active":
                validSortBy = "isActive";
                break;
            default:
                validSortBy = "sortOrder";
        }

        // Validate sortDirection
        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? 
                Sort.Direction.DESC : Sort.Direction.ASC;

        return Sort.by(direction, validSortBy);
    }

    /**
     * Xác định sortOrder cuối cùng theo logic:
     * - Nếu không truyền sortOrder → Auto-assign = max + 1
     * - Nếu truyền sortOrder <= 0 → Auto-assign = max + 1
     * - Nếu truyền sortOrder > 0:
     *   + Kiểm tra có trùng không
     *   + Nếu trùng → Auto-assign = max + 1
     *   + Nếu không trùng → Dùng sortOrder đã truyền
     */
    private Integer determineSortOrder(Integer requestedSortOrder, Integer position) {
        log.debug("Determining sortOrder for position: {}, requested: {}", position, requestedSortOrder);

        // Case 1: Không truyền sortOrder hoặc <= 0 → Auto-assign
        if (requestedSortOrder == null || requestedSortOrder <= 0) {
            Integer nextSortOrder = getNextSortOrderForPosition(position);
            log.info("Auto-assigned sortOrder: {} (requested was null or <= 0)", nextSortOrder);
            return nextSortOrder;
        }

        // Case 2: Truyền sortOrder > 0 → Kiểm tra trùng
        if (isSortOrderExistsInPosition(position, requestedSortOrder)) {
            Integer nextSortOrder = getNextSortOrderForPosition(position);
            log.warn("SortOrder {} already exists in position {}, auto-assigned: {}",
                    requestedSortOrder, position, nextSortOrder);
            return nextSortOrder;
        }

        // Case 3: sortOrder > 0 và không trùng → Dùng sortOrder đã truyền
        log.info("Using requested sortOrder: {} (no conflict)", requestedSortOrder);
        return requestedSortOrder;
    }

    /**
     * Lấy sortOrder tiếp theo cho position (max + 1)
     */
    private Integer getNextSortOrderForPosition(Integer position) {
        try {
            // Debug: Lấy tất cả sortOrder hiện tại
            List<Integer> existingSortOrders = bannerRepository.findAllSortOrdersByPosition(position);
            log.info("Existing sortOrders for position {}: {}", position, existingSortOrders);

            Integer maxSortOrder = bannerRepository.findMaxSortOrderByPosition(position);
            Integer nextSortOrder = maxSortOrder + 1;

            log.info("Max sortOrder for position {}: {}, next will be: {}", position, maxSortOrder, nextSortOrder);
            return nextSortOrder;
        } catch (Exception e) {
            log.error("Error getting next sortOrder for position: {}", position, e);
            return 1; // Fallback
        }
    }

    /**
     * Kiểm tra sortOrder có tồn tại trong position không
     */
    private boolean isSortOrderExistsInPosition(Integer position, Integer sortOrder) {
        try {
            boolean exists = bannerRepository.existsByPositionAndSortOrder(position, sortOrder);
            log.debug("SortOrder {} exists in position {}: {}", sortOrder, position, exists);
            return exists;
        } catch (Exception e) {
            log.error("Error checking sortOrder existence: position={}, sortOrder={}", position, sortOrder, e);
            return false; // Fallback - assume not exists
        }
    }

    /**
     * Xử lý swap sortOrder giữa 2 banner
     * Logic:
     * - Banner A có sortOrder = 1, muốn chuyển thành sortOrder = 3
     * - Banner B có sortOrder = 3 → sẽ chuyển thành sortOrder = 1
     * - Nếu sortOrder mới chưa tồn tại → chỉ update banner hiện tại
     */
    private void handleSortOrderSwap(Banner currentBanner, Integer oldSortOrder, Integer newSortOrder, Integer position) {
        try {
            log.info("Handling sortOrder swap: Banner ID={}, old={}, new={}, position={}",
                    currentBanner.getId(), oldSortOrder, newSortOrder, position);

            // Tìm banner có sortOrder = newSortOrder trong cùng position
            List<Banner> bannersWithNewSortOrder = bannerRepository.findByPositionAndSortOrder(position, newSortOrder);

            if (!bannersWithNewSortOrder.isEmpty()) {
                // Có banner khác đang dùng sortOrder này → Swap
                Banner targetBanner = bannersWithNewSortOrder.get(0); // Lấy banner đầu tiên

                if (!targetBanner.getId().equals(currentBanner.getId())) {
                    log.info("Swapping sortOrder: Banner {} ({} -> {}), Banner {} ({} -> {})",
                            currentBanner.getId(), oldSortOrder, newSortOrder,
                            targetBanner.getId(), targetBanner.getSortOrder(), oldSortOrder);

                    // Swap: Banner khác nhận sortOrder cũ của banner hiện tại
                    targetBanner.setSortOrder(oldSortOrder);
                    bannerRepository.save(targetBanner);

                    log.info("Swapped successfully: Banner {} now has sortOrder {}",
                            targetBanner.getId(), oldSortOrder);
                }
            } else {
                log.info("No banner found with sortOrder {} in position {}, just updating current banner",
                        newSortOrder, position);
            }

            // Set sortOrder mới cho banner hiện tại
            currentBanner.setSortOrder(newSortOrder);

        } catch (Exception e) {
            log.error("Error handling sortOrder swap", e);
            // Fallback: chỉ set sortOrder mới cho banner hiện tại
            currentBanner.setSortOrder(newSortOrder);
        }
    }
}
