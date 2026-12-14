package com.soybean.server.repository;

import com.soybean.server.entity.SysDict;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SysDictRepository extends JpaRepository<SysDict, Long> {

    List<SysDict> findAllByOrderByOrderAscIdAsc();

    boolean existsByParentId(Long parentId);

    boolean existsByNameAndParentId(String name, Long parentId);

    boolean existsByNameAndParentIdAndIdNot(String name, Long parentId, Long id);

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);
}
