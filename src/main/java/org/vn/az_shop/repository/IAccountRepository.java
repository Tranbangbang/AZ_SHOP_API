package org.vn.az_shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.vn.az_shop.model.Account;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface IAccountRepository extends JpaRepository<Account,Long> {

    Optional<Account> findByEmail(String email);
    Optional<Account> findByUsername(String username);

    // User management queries
    long countByIsActive(Boolean isActive);

    // Search and filter queries
    @Query("SELECT DISTINCT a FROM Account a LEFT JOIN a.userRoles ur LEFT JOIN ur.role r " +
           "WHERE (:keyword IS NULL OR " +
           "       LOWER(a.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(a.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(a.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:isActive IS NULL OR a.isActive = :isActive) " +
           "AND (:roles IS NULL OR r.name IN :roles) " +
           "AND (:createdFrom IS NULL OR a.createdAt >= :createdFrom) " +
           "AND (:createdTo IS NULL OR a.createdAt <= :createdTo) " +
           "AND (:updatedFrom IS NULL OR a.updatedAt >= :updatedFrom) " +
           "AND (:updatedTo IS NULL OR a.updatedAt <= :updatedTo)")
    Page<Account> findUsersWithFilters(
            @Param("keyword") String keyword,
            @Param("isActive") Boolean isActive,
            @Param("roles") List<String> roles,
            @Param("createdFrom") LocalDateTime createdFrom,
            @Param("createdTo") LocalDateTime createdTo,
            @Param("updatedFrom") LocalDateTime updatedFrom,
            @Param("updatedTo") LocalDateTime updatedTo,
            Pageable pageable
    );

    // Count for statistics with filters
    @Query("SELECT COUNT(DISTINCT a) FROM Account a LEFT JOIN a.userRoles ur LEFT JOIN ur.role r " +
           "WHERE (:keyword IS NULL OR " +
           "       LOWER(a.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(a.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(a.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:isActive IS NULL OR a.isActive = :isActive) " +
           "AND (:roles IS NULL OR r.name IN :roles) " +
           "AND (:createdFrom IS NULL OR a.createdAt >= :createdFrom) " +
           "AND (:createdTo IS NULL OR a.createdAt <= :createdTo) " +
           "AND (:updatedFrom IS NULL OR a.updatedAt >= :updatedFrom) " +
           "AND (:updatedTo IS NULL OR a.updatedAt <= :updatedTo)")
    long countUsersWithFilters(
            @Param("keyword") String keyword,
            @Param("isActive") Boolean isActive,
            @Param("roles") List<String> roles,
            @Param("createdFrom") LocalDateTime createdFrom,
            @Param("createdTo") LocalDateTime createdTo,
            @Param("updatedFrom") LocalDateTime updatedFrom,
            @Param("updatedTo") LocalDateTime updatedTo
    );

    // Global search cho users
    @Query("SELECT a FROM Account a WHERE " +
           "LOWER(a.username) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.fullName) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Account> globalSearchUsers(@Param("query") String query, Pageable pageable);

}
