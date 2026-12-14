package com.soybean.server.service;

import com.soybean.server.common.BusinessException;
import com.soybean.server.common.PageResult;
import com.soybean.server.common.PasswordUtil;
import com.soybean.server.common.ResultCode;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.UserForm;
import com.soybean.server.dto.UserQuery;
import com.soybean.server.dto.UserVO;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户管理
 */
@Service
@RequiredArgsConstructor
public class UserService {

    /** 启用状态 */
    public static final String STATUS_ENABLED = "1";

    /** 新增用户未指定密码时的默认密码 */
    private static final String DEFAULT_PASSWORD = "123456";

    private final SysUserRepository userRepository;

    private final SysRoleRepository roleRepository;

    @Transactional(readOnly = true)
    public PageResult<UserVO> page(UserQuery query) {
        Pageable pageable = PageRequest.of(toPageIndex(query.getCurrent()), toPageSize(query.getSize()),
                Sort.by(Sort.Direction.ASC, "id"));

        Page<SysUser> page = userRepository.findAll(buildSpecification(query), pageable);

        List<UserVO> records = page.getContent().stream().map(this::toVO).collect(Collectors.toList());

        return new PageResult<>(records, query.getCurrent(), query.getSize(), page.getTotalElements());
    }

    @Transactional
    public void add(UserForm form) {
        String userName = requireUserName(form.getUserName());

        if (userRepository.existsByUserName(userName)) {
            throw new BusinessException("用户名已存在");
        }

        SysUser user = new SysUser();
        applyForm(user, form, userName);
        user.setPassword(PasswordUtil.encode(StringUtils.hasText(form.getPassword()) ? form.getPassword() : DEFAULT_PASSWORD));
        user.setRoles(resolveRoles(form.getUserRoles()));
        user.setCreateBy(UserContext.getOperator());
        user.setCreateTime(LocalDateTime.now());

        userRepository.save(user);
    }

    @Transactional
    public void update(Long id, UserForm form) {
        SysUser user = userRepository.findById(id).orElseThrow(() -> new BusinessException("用户不存在"));
        String userName = requireUserName(form.getUserName());

        if (userRepository.existsByUserNameAndIdNot(userName, id)) {
            throw new BusinessException("用户名已存在");
        }

        applyForm(user, form, userName);
        if (StringUtils.hasText(form.getPassword())) {
            user.setPassword(PasswordUtil.encode(form.getPassword()));
        }
        user.setRoles(resolveRoles(form.getUserRoles()));
        user.setUpdateBy(UserContext.getOperator());
        user.setUpdateTime(LocalDateTime.now());

        userRepository.save(user);
    }

    @Transactional
    public void delete(Long id) {
        SysUser user = userRepository.findById(id).orElseThrow(() -> new BusinessException("用户不存在"));

        userRepository.delete(user);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择要删除的用户");
        }

        userRepository.deleteAll(userRepository.findAllById(ids));
    }

    private Specification<SysUser> buildSpecification(UserQuery query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(query.getUserName())) {
                predicates.add(criteriaBuilder.like(root.get("userName"), likeValue(query.getUserName())));
            }
            if (StringUtils.hasText(query.getNickName())) {
                predicates.add(criteriaBuilder.like(root.get("nickName"), likeValue(query.getNickName())));
            }
            if (StringUtils.hasText(query.getUserPhone())) {
                predicates.add(criteriaBuilder.like(root.get("userPhone"), likeValue(query.getUserPhone())));
            }
            if (StringUtils.hasText(query.getUserEmail())) {
                predicates.add(criteriaBuilder.like(root.get("userEmail"), likeValue(query.getUserEmail())));
            }
            if (StringUtils.hasText(query.getUserGender())) {
                predicates.add(criteriaBuilder.equal(root.get("userGender"), query.getUserGender()));
            }
            if (StringUtils.hasText(query.getStatus())) {
                predicates.add(criteriaBuilder.equal(root.get("status"), query.getStatus()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void applyForm(SysUser user, UserForm form, String userName) {
        user.setUserName(userName);
        user.setNickName(form.getNickName());
        user.setUserGender(form.getUserGender());
        user.setUserPhone(form.getUserPhone());
        user.setUserEmail(form.getUserEmail());
        user.setStatus(StringUtils.hasText(form.getStatus()) ? form.getStatus() : STATUS_ENABLED);
    }

    private Set<SysRole> resolveRoles(List<String> roleCodes) {
        if (roleCodes == null || roleCodes.isEmpty()) {
            return new HashSet<>();
        }

        List<SysRole> roles = roleRepository.findByRoleCodeIn(roleCodes);

        return new HashSet<>(roles);
    }

    private UserVO toVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUserName(user.getUserName());
        vo.setUserGender(user.getUserGender());
        vo.setNickName(user.getNickName());
        vo.setUserPhone(user.getUserPhone());
        vo.setUserEmail(user.getUserEmail());
        vo.setStatus(user.getStatus());
        vo.setCreateBy(user.getCreateBy());
        vo.setCreateTime(user.getCreateTime());
        vo.setUpdateBy(user.getUpdateBy());
        vo.setUpdateTime(user.getUpdateTime());
        vo.setUserRoles(user.getRoles().stream().map(SysRole::getRoleCode).sorted().collect(Collectors.toList()));

        return vo;
    }

    private String requireUserName(String userName) {
        if (!StringUtils.hasText(userName)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户名不能为空");
        }

        return userName.trim();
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
