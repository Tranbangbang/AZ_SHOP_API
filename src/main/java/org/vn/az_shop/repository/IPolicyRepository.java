package org.vn.az_shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.vn.az_shop.model.Policy;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IPolicyRepository extends JpaRepository<Policy, Long> {

    // Tìm kiếm theo tiêu đề
    Page<Policy> findByTitleContainingIgnoreCase(String title, Pageable pageable);

}
