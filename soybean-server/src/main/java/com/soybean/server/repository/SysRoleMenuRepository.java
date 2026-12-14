package com.soybean.server.repository;

import com.soybean.server.entity.SysRoleMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SysRoleMenuRepository extends JpaRepository<SysRoleMenu, Long> {

    void deleteByRoleId(Long roleId);

    void deleteByMenuIdIn(Collection<Long> menuIds);

    @Query("select rm.menuId from SysRoleMenu rm where rm.roleId = :roleId")
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);

    @Query("select distinct rm.menuId from SysRoleMenu rm where rm.roleId in :roleIds")
    List<Long> findMenuIdsByRoleIdIn(@Param("roleIds") Collection<Long> roleIds);
}
