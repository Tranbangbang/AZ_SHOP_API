package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vn.az_shop.dto.response.GlobalSearchResponse;
import org.vn.az_shop.model.*;
import org.vn.az_shop.repository.*;
import org.vn.az_shop.service.IGlobalSearchService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional(readOnly = true)
public class GlobalSearchServiceImpl implements IGlobalSearchService {

    @Autowired
    private IProductRepository productRepository;
    
    @Autowired
    private IOrderRepository orderRepository;
    
    @Autowired
    private IExpenseRepository expenseRepository;
    
    @Autowired
    private ICategoryRepository categoryRepository;
    
    @Autowired
    private IBrandRepository brandRepository;
    
    @Autowired
    private IAccountRepository accountRepository;

    @Override
    public GlobalSearchResponse globalSearch(String query, Integer limit) {
        return globalSearchWithFilter(query, null, limit);
    }

    @Override
    public GlobalSearchResponse globalSearchWithFilter(String query, String[] types, Integer limit) {
        long startTime = System.currentTimeMillis();
        
        try {
            log.info("Global search for query: '{}' with limit: {}", query, limit);
            
            if (query == null || query.trim().isEmpty()) {
                return createEmptyResponse(query, startTime);
            }
            
            String cleanQuery = query.trim();
            int searchLimit = limit != null ? limit : 10;
            Pageable pageable = PageRequest.of(0, searchLimit);
            
            // Determine which types to search
            Set<String> searchTypes = types != null ? 
                Set.of(types) : 
                Set.of("products", "orders", "expenses", "categories", "brands", "customers", "users");
            
            // Search results
            List<GlobalSearchResponse.ProductSearchResult> products = new ArrayList<>();
            List<GlobalSearchResponse.OrderSearchResult> orders = new ArrayList<>();
            List<GlobalSearchResponse.ExpenseSearchResult> expenses = new ArrayList<>();
            List<GlobalSearchResponse.CategorySearchResult> categories = new ArrayList<>();
            List<GlobalSearchResponse.BrandSearchResult> brands = new ArrayList<>();
            List<GlobalSearchResponse.CustomerSearchResult> customers = new ArrayList<>();
            List<GlobalSearchResponse.UserSearchResult> users = new ArrayList<>();
            
            // Search products
            if (searchTypes.contains("products")) {
                products = searchProducts(cleanQuery, pageable);
            }
            
            // Search orders
            if (searchTypes.contains("orders")) {
                orders = searchOrders(cleanQuery, pageable);
            }
            
            // Search expenses
            if (searchTypes.contains("expenses")) {
                expenses = searchExpenses(cleanQuery, pageable);
            }
            
            // Search categories
            if (searchTypes.contains("categories")) {
                categories = searchCategories(cleanQuery, pageable);
            }
            
            // Search brands
            if (searchTypes.contains("brands")) {
                brands = searchBrands(cleanQuery, pageable);
            }
            
            // Search customers
            if (searchTypes.contains("customers")) {
                customers = searchCustomers(cleanQuery, pageable);
            }
            
            // Search users
            if (searchTypes.contains("users")) {
                users = searchUsers(cleanQuery, pageable);
            }
            
            // Calculate statistics
            GlobalSearchResponse.SearchStatistics statistics = GlobalSearchResponse.SearchStatistics.builder()
                .productCount(products.size())
                .orderCount(orders.size())
                .expenseCount(expenses.size())
                .categoryCount(categories.size())
                .brandCount(brands.size())
                .customerCount(customers.size())
                .userCount(users.size())
                .build();
            
            int totalResults = products.size() + orders.size() + expenses.size() + 
                             categories.size() + brands.size() + customers.size() + users.size();
            
            long searchTime = System.currentTimeMillis() - startTime;
            
            return GlobalSearchResponse.builder()
                .query(cleanQuery)
                .totalResults(totalResults)
                .searchTime(searchTime)
                .products(products)
                .orders(orders)
                .expenses(expenses)
                .categories(categories)
                .brands(brands)
                .customers(customers)
                .users(users)
                .statistics(statistics)
                .build();
                
        } catch (Exception e) {
            log.error("Error in global search", e);
            throw new RuntimeException("Lỗi khi tìm kiếm: " + e.getMessage());
        }
    }
    
    private GlobalSearchResponse createEmptyResponse(String query, long startTime) {
        return GlobalSearchResponse.builder()
            .query(query)
            .totalResults(0)
            .searchTime(System.currentTimeMillis() - startTime)
            .products(new ArrayList<>())
            .orders(new ArrayList<>())
            .expenses(new ArrayList<>())
            .categories(new ArrayList<>())
            .brands(new ArrayList<>())
            .customers(new ArrayList<>())
            .users(new ArrayList<>())
            .statistics(GlobalSearchResponse.SearchStatistics.builder()
                .productCount(0).orderCount(0).expenseCount(0)
                .categoryCount(0).brandCount(0).customerCount(0).userCount(0)
                .build())
            .build();
    }
    
    private List<GlobalSearchResponse.ProductSearchResult> searchProducts(String query, Pageable pageable) {
        try {
            List<Product> products = productRepository.globalSearchProducts(query, pageable);
            return products.stream().map(product -> {
                String matchField = determineProductMatchField(product, query);
                String highlightedText = highlightText(getProductFieldValue(product, matchField), query);
                
                return GlobalSearchResponse.ProductSearchResult.builder()
                    .id(product.getId())
                    .name(product.getName())
                    .serialNumber(product.getSerialNumber())
                    .description(product.getDescription())
                    .categoryName(product.getCategory().getName())
                    .brandName(product.getBrand().getName())
                    .status(product.getStatus().name())
                    .sellingPrice(product.getSellingPrice())
                    .matchField(matchField)
                    .highlightedText(highlightedText)
                    .build();
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error searching products", e);
            return new ArrayList<>();
        }
    }
    
    private List<GlobalSearchResponse.OrderSearchResult> searchOrders(String query, Pageable pageable) {
        try {
            List<Order> orders = orderRepository.globalSearchOrders(query, pageable);
            return orders.stream().map(order -> {
                String matchField = determineOrderMatchField(order, query);
                String highlightedText = highlightText(getOrderFieldValue(order, matchField), query);
                
                return GlobalSearchResponse.OrderSearchResult.builder()
                    .id(order.getId())
                    .orderNumber(order.getOrderNumber())
                    .customerName(order.getCustomerName())
                    .customerEmail(order.getCustomerEmail())
                    .customerPhone(order.getCustomerPhone())
                    .status(order.getOrderStatus().name())
                    .totalAmount(order.getTotalAmount())
                    .createdAt(order.getCreatedAt())
                    .matchField(matchField)
                    .highlightedText(highlightedText)
                    .build();
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error searching orders", e);
            return new ArrayList<>();
        }
    }
    
    private List<GlobalSearchResponse.ExpenseSearchResult> searchExpenses(String query, Pageable pageable) {
        try {
            List<Expense> expenses = expenseRepository.globalSearchExpenses(query, pageable);
            return expenses.stream().map(expense -> {
                String matchField = determineExpenseMatchField(expense, query);
                String highlightedText = highlightText(getExpenseFieldValue(expense, matchField), query);
                
                return GlobalSearchResponse.ExpenseSearchResult.builder()
                    .id(expense.getId())
                    .expenseName(expense.getExpenseName())
                    .expenseType(expense.getExpenseType())
                    .description(expense.getDescription())
                    .amount(expense.getAmount())
                    .createdAt(expense.getCreatedAt())
                    .matchField(matchField)
                    .highlightedText(highlightedText)
                    .build();
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error searching expenses", e);
            return new ArrayList<>();
        }
    }
    
    private List<GlobalSearchResponse.CategorySearchResult> searchCategories(String query, Pageable pageable) {
        try {
            List<Category> categories = categoryRepository.globalSearchCategories(query, pageable);
            return categories.stream().map(category -> {
                String matchField = determineCategoryMatchField(category, query);
                String highlightedText = highlightText(getCategoryFieldValue(category, matchField), query);
                Long productCount = categoryRepository.countProductsByCategory(category.getId());
                
                return GlobalSearchResponse.CategorySearchResult.builder()
                    .id(category.getId())
                    .name(category.getName())
                    .description(category.getDescription())
                    .isActive(category.getIsActive())
                    .productCount(productCount.intValue())
                    .matchField(matchField)
                    .highlightedText(highlightedText)
                    .build();
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error searching categories", e);
            return new ArrayList<>();
        }
    }
    
    private List<GlobalSearchResponse.BrandSearchResult> searchBrands(String query, Pageable pageable) {
        try {
            List<Brand> brands = brandRepository.globalSearchBrands(query, pageable);
            return brands.stream().map(brand -> {
                String matchField = determineBrandMatchField(brand, query);
                String highlightedText = highlightText(getBrandFieldValue(brand, matchField), query);
                Long productCount = brandRepository.countProductsByBrand(brand.getId());
                
                return GlobalSearchResponse.BrandSearchResult.builder()
                    .id(brand.getId())
                    .name(brand.getName())
                    .description(brand.getDescription())
                    .isActive(brand.getIsActive())
                    .productCount(productCount.intValue())
                    .matchField(matchField)
                    .highlightedText(highlightedText)
                    .build();
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error searching brands", e);
            return new ArrayList<>();
        }
    }
    
    // Helper methods sẽ được implement trong phần tiếp theo
    private String determineProductMatchField(Product product, String query) {
        String lowerQuery = query.toLowerCase();
        if (product.getName().toLowerCase().contains(lowerQuery)) return "name";
        if (product.getSerialNumber().toLowerCase().contains(lowerQuery)) return "serialNumber";
        if (product.getDescription() != null && product.getDescription().toLowerCase().contains(lowerQuery)) return "description";
        if (product.getCategory().getName().toLowerCase().contains(lowerQuery)) return "category";
        if (product.getBrand().getName().toLowerCase().contains(lowerQuery)) return "brand";
        return "name";
    }
    
    private String getProductFieldValue(Product product, String field) {
        switch (field) {
            case "name": return product.getName();
            case "serialNumber": return product.getSerialNumber();
            case "description": return product.getDescription();
            case "category": return product.getCategory().getName();
            case "brand": return product.getBrand().getName();
            default: return product.getName();
        }
    }
    
    private String highlightText(String text, String query) {
        if (text == null || query == null) return text;
        
        String lowerText = text.toLowerCase();
        String lowerQuery = query.toLowerCase();
        
        int index = lowerText.indexOf(lowerQuery);
        if (index >= 0) {
            String before = text.substring(0, index);
            String match = text.substring(index, index + query.length());
            String after = text.substring(index + query.length());
            return before + "<mark>" + match + "</mark>" + after;
        }
        
        return text;
    }

    private List<GlobalSearchResponse.CustomerSearchResult> searchCustomers(String query, Pageable pageable) {
        try {
            List<Object[]> results = orderRepository.globalSearchCustomers(query, pageable);
            return results.stream().map(result -> {
                String customerName = (String) result[0];
                String customerEmail = (String) result[1];
                String customerPhone = (String) result[2];
                Long orderCount = ((Number) result[3]).longValue();
                BigDecimal totalSpent = (BigDecimal) result[4];
                LocalDateTime lastOrderDate = (LocalDateTime) result[5];

                String matchField = determineCustomerMatchField(customerName, customerEmail, customerPhone, query);
                String highlightedText = highlightText(getCustomerFieldValue(customerName, customerEmail, customerPhone, matchField), query);

                return GlobalSearchResponse.CustomerSearchResult.builder()
                    .name(customerName)
                    .email(customerEmail)
                    .phone(customerPhone)
                    .orderCount(orderCount.intValue())
                    .totalSpent(totalSpent != null ? totalSpent : BigDecimal.ZERO)
                    .lastOrderDate(lastOrderDate)
                    .matchField(matchField)
                    .highlightedText(highlightedText)
                    .build();
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error searching customers", e);
            return new ArrayList<>();
        }
    }

    private List<GlobalSearchResponse.UserSearchResult> searchUsers(String query, Pageable pageable) {
        try {
            List<Account> users = accountRepository.globalSearchUsers(query, pageable);
            return users.stream().map(user -> {
                String matchField = determineUserMatchField(user, query);
                String highlightedText = highlightText(getUserFieldValue(user, matchField), query);

                String roles = user.getUserRoles().stream()
                    .map(ur -> ur.getRole().getName())
                    .collect(Collectors.joining(", "));

                return GlobalSearchResponse.UserSearchResult.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .isActive(user.getIsActive())
                    .roles(roles)
                    .createdAt(user.getCreatedAt())
                    .matchField(matchField)
                    .highlightedText(highlightedText)
                    .build();
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error searching users", e);
            return new ArrayList<>();
        }
    }

    // Additional helper methods
    private String determineOrderMatchField(Order order, String query) {
        String lowerQuery = query.toLowerCase();
        if (order.getOrderNumber().toLowerCase().contains(lowerQuery)) return "orderNumber";
        if (order.getCustomerName().toLowerCase().contains(lowerQuery)) return "customerName";
        if (order.getCustomerEmail().toLowerCase().contains(lowerQuery)) return "customerEmail";
        if (order.getCustomerPhone().toLowerCase().contains(lowerQuery)) return "customerPhone";
        if (order.getCustomerAddress() != null && order.getCustomerAddress().toLowerCase().contains(lowerQuery)) return "customerAddress";
        return "orderNumber";
    }

    private String getOrderFieldValue(Order order, String field) {
        switch (field) {
            case "orderNumber": return order.getOrderNumber();
            case "customerName": return order.getCustomerName();
            case "customerEmail": return order.getCustomerEmail();
            case "customerPhone": return order.getCustomerPhone();
            case "customerAddress": return order.getCustomerAddress();
            default: return order.getOrderNumber();
        }
    }

    private String determineExpenseMatchField(Expense expense, String query) {
        String lowerQuery = query.toLowerCase();
        if (expense.getExpenseName().toLowerCase().contains(lowerQuery)) return "expenseName";
        if (expense.getExpenseType().toLowerCase().contains(lowerQuery)) return "expenseType";
        if (expense.getDescription() != null && expense.getDescription().toLowerCase().contains(lowerQuery)) return "description";
        return "expenseName";
    }

    private String getExpenseFieldValue(Expense expense, String field) {
        switch (field) {
            case "expenseName": return expense.getExpenseName();
            case "expenseType": return expense.getExpenseType();
            case "description": return expense.getDescription();
            default: return expense.getExpenseName();
        }
    }

    private String determineCategoryMatchField(Category category, String query) {
        String lowerQuery = query.toLowerCase();
        if (category.getName().toLowerCase().contains(lowerQuery)) return "name";
        if (category.getDescription() != null && category.getDescription().toLowerCase().contains(lowerQuery)) return "description";
        return "name";
    }

    private String getCategoryFieldValue(Category category, String field) {
        switch (field) {
            case "name": return category.getName();
            case "description": return category.getDescription();
            default: return category.getName();
        }
    }

    private String determineBrandMatchField(Brand brand, String query) {
        String lowerQuery = query.toLowerCase();
        if (brand.getName().toLowerCase().contains(lowerQuery)) return "name";
        if (brand.getDescription() != null && brand.getDescription().toLowerCase().contains(lowerQuery)) return "description";
        return "name";
    }

    private String getBrandFieldValue(Brand brand, String field) {
        switch (field) {
            case "name": return brand.getName();
            case "description": return brand.getDescription();
            default: return brand.getName();
        }
    }

    private String determineCustomerMatchField(String name, String email, String phone, String query) {
        String lowerQuery = query.toLowerCase();
        if (name != null && name.toLowerCase().contains(lowerQuery)) return "name";
        if (email != null && email.toLowerCase().contains(lowerQuery)) return "email";
        if (phone != null && phone.toLowerCase().contains(lowerQuery)) return "phone";
        return "name";
    }

    private String getCustomerFieldValue(String name, String email, String phone, String field) {
        switch (field) {
            case "name": return name;
            case "email": return email;
            case "phone": return phone;
            default: return name;
        }
    }

    private String determineUserMatchField(Account user, String query) {
        String lowerQuery = query.toLowerCase();
        if (user.getUsername().toLowerCase().contains(lowerQuery)) return "username";
        if (user.getEmail().toLowerCase().contains(lowerQuery)) return "email";
        if (user.getFullName() != null && user.getFullName().toLowerCase().contains(lowerQuery)) return "fullName";
        return "username";
    }

    private String getUserFieldValue(Account user, String field) {
        switch (field) {
            case "username": return user.getUsername();
            case "email": return user.getEmail();
            case "fullName": return user.getFullName();
            default: return user.getUsername();
        }
    }
}
