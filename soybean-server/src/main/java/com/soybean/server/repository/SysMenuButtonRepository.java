package com.soybean.server.repository;

import com.soybean.server.entity.SysMenuButton;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SysMenuButtonRepository extends JpaRepository<SysMenuButton, Long> {

    List<SysMenuButton> findByMenuId(Long menuId);

    List<SysMenuButton> findByMenuIdIn(Collection<Long> menuIds);

    List<SysMenuButton> findByIdIn(Collection<Long> ids);

    void deleteByMenuId(Long menuId);

    void deleteByMenuIdIn(Collection<Long> menuIds);
}
