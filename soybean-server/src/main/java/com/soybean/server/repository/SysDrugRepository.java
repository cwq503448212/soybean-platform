package com.soybean.server.repository;

import com.soybean.server.entity.SysDrug;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SysDrugRepository extends JpaRepository<SysDrug, Long> {

    boolean existsByDrugCode(String drugCode);

    boolean existsByDrugCodeAndIdNot(String drugCode, Long id);

    boolean existsByApprovalNo(String approvalNo);

    boolean existsByApprovalNoAndIdNot(String approvalNo, Long id);

    boolean existsByCategoryId(Long categoryId);

    @Query("select d from SysDrug d where "
            + "(:keyword is null or :keyword = '' or d.drugCode like concat('%', :keyword, '%') "
            + "or d.name like concat('%', :keyword, '%') "
            + "or d.commonName like concat('%', :keyword, '%') "
            + "or d.manufacturer like concat('%', :keyword, '%')) "
            + "and (:categoryId is null or d.categoryId = :categoryId) "
            + "and (:prescriptionType is null or :prescriptionType = '' or d.prescriptionType = :prescriptionType) "
            + "and (:status is null or :status = '' or d.status = :status)")
    Page<SysDrug> search(@Param("keyword") String keyword,
                         @Param("categoryId") Long categoryId,
                         @Param("prescriptionType") String prescriptionType,
                         @Param("status") String status,
                         Pageable pageable);
}
