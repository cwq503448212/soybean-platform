package com.soybean.server.repository;

import com.soybean.server.entity.SysUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SysUserRepository extends JpaRepository<SysUser, Long>, JpaSpecificationExecutor<SysUser> {

    Optional<SysUser> findByUserName(String userName);

    boolean existsByUserName(String userName);

    boolean existsByUserNameAndIdNot(String userName, Long id);

    @Query("select distinct u from SysUser u join u.roles r where r.id = :roleId")
    List<SysUser> findByRoleId(@Param("roleId") Long roleId);

    @Query("select distinct u from SysUser u join u.roles r where r.id in :roleIds")
    List<SysUser> findByRoleIdIn(@Param("roleIds") Collection<Long> roleIds);
}
