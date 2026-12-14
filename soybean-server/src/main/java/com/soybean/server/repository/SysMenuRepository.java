package com.soybean.server.repository;

import com.soybean.server.entity.SysMenu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SysMenuRepository extends JpaRepository<SysMenu, Long> {

    Optional<SysMenu> findByRouteName(String routeName);

    boolean existsByRouteName(String routeName);

    boolean existsByRouteNameAndIdNot(String routeName, Long id);

    List<SysMenu> findByParentId(Long parentId);

    List<SysMenu> findByParentIdIn(Collection<Long> parentIds);
}
