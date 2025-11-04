package org.vn.az_shop.service;

import org.vn.az_shop.dto.response.GlobalSearchResponse;

public interface IGlobalSearchService {
    
    /**
     * Tìm kiếm toàn cục trong hệ thống
     * @param query Từ khóa tìm kiếm
     * @param limit Giới hạn số kết quả mỗi loại (mặc định 10)
     * @return GlobalSearchResponse
     */
    GlobalSearchResponse globalSearch(String query, Integer limit);
    
    /**
     * Tìm kiếm với filter theo loại
     * @param query Từ khóa tìm kiếm
     * @param types Các loại cần tìm (products, orders, expenses, categories, brands, customers, users)
     * @param limit Giới hạn số kết quả mỗi loại
     * @return GlobalSearchResponse
     */
    GlobalSearchResponse globalSearchWithFilter(String query, String[] types, Integer limit);
}
