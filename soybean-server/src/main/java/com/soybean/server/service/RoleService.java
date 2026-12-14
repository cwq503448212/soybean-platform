package com.soybean.server.service;

import com.soybean.server.common.BusinessException;
import com.soybean.server.common.PageResult;
import com.soybean.server.common.ResultCode;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.RoleForm;
import com.soybean.server.dto.RoleOptionVO;
import com.soybean.server.dto.RoleQuery;
import com.soybean.server.dto.RoleVO;
import com.soybean.server.entity.SysRole;
import com.soybean.server.entity.SysUser;
import com.soybean.server.repository.SysRoleRepository;
import com.soybean.server.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色管理
 */
@Service
@RequiredArgsConstructor
public class RoleService {

    /** 启用状态 */
    public static final String STATUS_ENABLED = "1";

    private final SysRoleRepository roleRepository;

    private final SysUserRepository userRepository;

    @Transactional(readOnly = true)
    public PageResult<RoleVO> page(RoleQuery query) {
        Pageable pageable = PageRequest.of(toPageIndex(query.getCurrent()), toPageSize(query.getSize()),
                Sort.by(Sort.Direction.ASC, "id"));

        Page<SysRole> page = roleRepository.findAll(buildSpecification(query), pageable);

        List<RoleVO> records = page.getContent().stream().map(this::toVO).collect(Collectors.toList());

        return new PageResult<>(records, query.getCurrent(), query.getSize(), page.getTotalElements());
    }

    /** 所有启用中的角色，用于用户表单的角色下拉 */
    @Transactional(readOnly = true)
    public List<RoleOptionVO> listAllEnabled() {
        return roleRepository.findByStatus(STATUS_ENABLED).stream()
                .map(role -> new RoleOptionVO(role.getId(), role.getRoleName(), role.getRoleCode()))
                .collect(Collectors.toList());
    }

    @Transactional
    public void add(RoleForm form) {
        String roleCode = requireRoleCode(form.getRoleCode());

        if (roleRepository.existsByRoleCode(roleCode)) {
            throw new BusinessException("角色编码已存在");
        }

        SysRole role = new SysRole();
        applyForm(role, form, roleCode);
        role.setCreateBy(UserContext.getOperator());
        role.setCreateTime(LocalDateTime.now());

        roleRepository.save(role);
    }

    @Transactional
    public void update(Long id, RoleForm form) {
        SysRole role = roleRepository.findById(id).orElseThrow(() -> new BusinessException("角色不存在"));
        String roleCode = requireRoleCode(form.getRoleCode());

        if (roleRepository.existsByRoleCodeAndIdNot(roleCode, id)) {
            throw new BusinessException("角色编码已存在");
        }

        applyForm(role, form, roleCode);
        role.setUpdateBy(UserContext.getOperator());
        role.setUpdateTime(LocalDateTime.now());

        roleRepository.save(role);
    }

    @Transactional
    public void delete(Long id) {
        SysRole role = roleRepository.findById(id).orElseThrow(() -> new BusinessException("角色不存在"));

        detachRoleFromUsers(Collections.singletonList(id));
        roleRepository.delete(role);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择要删除的角色");
        }

        detachRoleFromUsers(ids);
        roleRepository.deleteAll(roleRepository.findAllById(ids));
    }

    /** 删除角色前先解除用户与角色的关联，避免外键冲突 */
    private void detachRoleFromUsers(List<Long> roleIds) {
        List<SysUser> users = userRepository.findByRoleIdIn(roleIds);
        if (users.isEmpty()) {
            return;
        }

        for (SysUser user : users) {
            HashSet<Long> targetIds = new HashSet<>(roleIds);
            user.getRoles().removeIf(role -> targetIds.contains(role.getId()));
            user.setUpdateBy(UserContext.getOperator());
            user.setUpdateTime(LocalDateTime.now());
        }

        userRepository.saveAll(users);
    }

    private Specification<SysRole> buildSpecification(RoleQuery query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(query.getRoleName())) {
                predicates.add(criteriaBuilder.like(root.get("roleName"), likeValue(query.getRoleName())));
            }
            if (StringUtils.hasText(query.getRoleCode())) {
                predicates.add(criteriaBuilder.like(root.get("roleCode"), likeValue(query.getRoleCode())));
            }
            if (StringUtils.hasText(query.getStatus())) {
                predicates.add(criteriaBuilder.equal(root.get("status"), query.getStatus()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void applyForm(SysRole role, RoleForm form, String roleCode) {
        if (!StringUtils.hasText(form.getRoleName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "角色名称不能为空");
        }

        role.setRoleName(form.getRoleName().trim());
        role.setRoleCode(roleCode);
        role.setRoleDesc(form.getRoleDesc());
        role.setStatus(StringUtils.hasText(form.getStatus()) ? form.getStatus() : STATUS_ENABLED);
    }

    private RoleVO toVO(SysRole role) {
        RoleVO vo = new RoleVO();
        vo.setId(role.getId());
        vo.setRoleName(role.getRoleName());
        vo.setRoleCode(role.getRoleCode());
        vo.setRoleDesc(role.getRoleDesc());
        vo.setStatus(role.getStatus());
        vo.setCreateBy(role.getCreateBy());
        vo.setCreateTime(role.getCreateTime());
        vo.setUpdateBy(role.getUpdateBy());
        vo.setUpdateTime(role.getUpdateTime());

        return vo;
    }

    private String requireRoleCode(String roleCode) {
        if (!StringUtils.hasText(roleCode)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "角色编码不能为空");
        }

        return roleCode.trim();
    }

    private String likeValue(String value) {
        return "%" + value.trim() + "%";
    }

    private int toPageIndex(long current) {
        return (int) Math.max(current - 1, 0);
    }

    private int toPageSize(long size) {
        return (int) Math.min(Math.max(size, 1), 100);
    }
}
