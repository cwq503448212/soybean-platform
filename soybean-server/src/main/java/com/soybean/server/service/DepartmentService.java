package com.soybean.server.service;

import com.soybean.server.common.BusinessException;
import com.soybean.server.common.ResultCode;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.DepartmentForm;
import com.soybean.server.dto.DepartmentVO;
import com.soybean.server.entity.SysDepartment;
import com.soybean.server.repository.SysDepartmentRepository;
import com.soybean.server.repository.SysEmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 部门管理
 */
@Service
@RequiredArgsConstructor
public class DepartmentService {

    private static final String STATUS_ENABLED = "1";

    private final SysDepartmentRepository departmentRepository;

    private final SysEmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<DepartmentVO> tree() {
        List<SysDepartment> departments = departmentRepository.findAllByOrderByOrderAscIdAsc();

        Map<Long, DepartmentVO> nodeMap = new LinkedHashMap<>();
        for (SysDepartment department : departments) {
            nodeMap.put(department.getId(), toVO(department));
        }

        List<DepartmentVO> roots = new ArrayList<>();
        for (SysDepartment department : departments) {
            DepartmentVO node = nodeMap.get(department.getId());
            DepartmentVO parent = nodeMap.get(department.getParentId());

            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }

        return roots;
    }

    @Transactional
    public void add(DepartmentForm form) {
        validate(form, null);

        SysDepartment department = new SysDepartment();
        applyForm(department, form);
        department.setCreateBy(UserContext.getOperator());
        department.setCreateTime(LocalDateTime.now());

        departmentRepository.save(department);
    }

    @Transactional
    public void update(Long id, DepartmentForm form) {
        SysDepartment department = departmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("部门不存在"));

        validate(form, id);
        applyForm(department, form);
        department.setUpdateBy(UserContext.getOperator());
        department.setUpdateTime(LocalDateTime.now());

        departmentRepository.save(department);
    }

    @Transactional
    public void delete(Long id) {
        removeOne(id);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择要删除的部门");
        }

        for (Long id : ids) {
            removeOne(id);
        }
    }

    private void removeOne(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw new BusinessException("部门不存在");
        }
        if (departmentRepository.existsByParentId(id)) {
            throw new BusinessException("该部门下存在子部门，请先删除子部门");
        }
        if (employeeRepository.existsByDepartmentId(id)) {
            throw new BusinessException("该部门下存在员工，无法删除");
        }

        departmentRepository.deleteById(id);
    }

    private void validate(DepartmentForm form, Long id) {
        if (form == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "部门信息不能为空");
        }
        if (!StringUtils.hasText(form.getName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "部门名称不能为空");
        }

        String name = form.getName().trim();
        Long parentId = form.getParentId() == null ? 0L : form.getParentId();

        if (parentId != 0L) {
            if (!departmentRepository.existsById(parentId)) {
                throw new BusinessException("上级部门不存在");
            }
            if (Objects.equals(parentId, id)) {
                throw new BusinessException("上级部门不能选择自身");
            }
            if (isDescendant(parentId, id)) {
                throw new BusinessException("上级部门不能选择自己的下级部门");
            }
        }

        boolean exists = id == null ? departmentRepository.existsByNameAndParentId(name, parentId)
                : departmentRepository.existsByNameAndParentIdAndIdNot(name, parentId, id);

        if (exists) {
            throw new BusinessException("同级下已存在同名部门");
        }
    }

    /** 判断 candidateParentId 是否为 id 的下级部门 */
    private boolean isDescendant(Long candidateParentId, Long id) {
        if (id == null) {
            return false;
        }

        Map<Long, Long> parentOf = new HashMap<>();
        departmentRepository.findAll().forEach(department -> parentOf.put(department.getId(), department.getParentId()));

        Long current = candidateParentId;
        while (current != null && current != 0L) {
            if (Objects.equals(current, id)) {
                return true;
            }
            current = parentOf.get(current);
        }

        return false;
    }

    private void applyForm(SysDepartment department, DepartmentForm form) {
        department.setParentId(form.getParentId() == null ? 0L : form.getParentId());
        department.setName(form.getName().trim());
        department.setCode(form.getCode());
        department.setLeader(form.getLeader());
        department.setPhone(form.getPhone());
        department.setOrder(form.getOrder() == null ? 0 : form.getOrder());
        department.setStatus(StringUtils.hasText(form.getStatus()) ? form.getStatus() : STATUS_ENABLED);
        department.setRemark(form.getRemark());
    }

    private DepartmentVO toVO(SysDepartment department) {
        DepartmentVO vo = new DepartmentVO();
        vo.setId(department.getId());
        vo.setParentId(department.getParentId());
        vo.setName(department.getName());
        vo.setCode(department.getCode());
        vo.setLeader(department.getLeader());
        vo.setPhone(department.getPhone());
        vo.setOrder(department.getOrder());
        vo.setStatus(department.getStatus());
        vo.setRemark(department.getRemark());
        vo.setCreateBy(department.getCreateBy());
        vo.setCreateTime(department.getCreateTime());
        vo.setUpdateBy(department.getUpdateBy());
        vo.setUpdateTime(department.getUpdateTime());

        return vo;
    }
}
