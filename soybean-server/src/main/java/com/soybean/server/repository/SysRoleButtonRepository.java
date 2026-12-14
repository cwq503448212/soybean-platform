package com.soybean.server.repository;

import com.soybean.server.entity.SysRoleButton;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SysRoleButtonRepository extends JpaRepository<SysRoleButton, Long> {

    void deleteByRoleId(Long roleId);

    void deleteByButtonIdIn(Collection<Long> buttonIds);

    @Query("select rb.buttonId from SysRoleButton rb where rb.roleId = :roleId")
    List<Long> findButtonIdsByRoleId(@Param("roleId") Long roleId);

    @Query("select distinct rb.buttonId from SysRoleButton rb where rb.roleId in :roleIds")
    List<Long> findButtonIdsByRoleIdIn(@Param("roleIds") Collection<Long> roleIds);
}
