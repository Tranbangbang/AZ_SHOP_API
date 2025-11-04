package org.vn.az_shop.service;

import org.springframework.data.domain.Page;
import org.vn.az_shop.dto.request.BannerFilterRequest;
import org.vn.az_shop.dto.request.CreateBannerRequest;
import org.vn.az_shop.dto.request.UpdateBannerRequest;
import org.vn.az_shop.dto.response.BannerResponse;

import java.util.List;
import java.util.Map;

public interface IBannerService {
    
    // CRUD operations
    BannerResponse createBanner(CreateBannerRequest request, Long userId);
    BannerResponse updateBanner(Long bannerId, UpdateBannerRequest request, Long userId);
    void deleteBanner(Long bannerId);
    BannerResponse getBannerById(Long bannerId);
    
    // List and filter operations
    Page<BannerResponse> getAllBanners(BannerFilterRequest filterRequest);
    List<BannerResponse> getActiveBanners();
    List<BannerResponse> getBannersByPosition(Integer position);
    List<BannerResponse> getActiveBannersByPosition(Integer position);
    
    // Status operations
    BannerResponse toggleBannerStatus(Long bannerId, Long userId);
    void updateBannerSortOrder(Long bannerId, Integer newSortOrder, Long userId);
    BannerResponse swapBannerSortOrder(Long bannerId, Integer newSortOrder, Long userId);
    
    // Statistics
    long getTotalBanners();
    long getActiveBannersCount();
    long getBannersByPositionCount(Integer position);

    // Debug
    Map<String, Object> debugSortOrdersByPosition(Integer position);
}
