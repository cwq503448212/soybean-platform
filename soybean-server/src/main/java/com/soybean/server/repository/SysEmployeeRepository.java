package com.soybean.server.repository;

import com.soybean.server.entity.SysEmployee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SysEmployeeRepository extends JpaRepository<SysEmployee, Long> {

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);

    boolean existsByDepartmentId(Long departmentId);

    @Query("select e from SysEmployee e where "
            + "(:keyword is null or :keyword = '' or e.name like concat('%', :keyword, '%') "
            + "or e.code like concat('%', :keyword, '%') "
            + "or e.idcard like concat('%', :keyword, '%') "
            + "or e.phone like concat('%', :keyword, '%')) "
            + "and (:status is null or :status = '' or e.status = :status)")
    Page<SysEmployee> search(@Param("keyword") String keyword, @Param("status") String status, Pageable pageable);
}
