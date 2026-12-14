package com.soybean.server.repository;

import com.soybean.server.entity.SysDepartment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SysDepartmentRepository extends JpaRepository<SysDepartment, Long> {

    List<SysDepartment> findAllByOrderByOrderAscIdAsc();

    boolean existsByParentId(Long parentId);

    boolean existsByNameAndParentId(String name, Long parentId);

    boolean existsByNameAndParentIdAndIdNot(String name, Long parentId, Long id);
}
