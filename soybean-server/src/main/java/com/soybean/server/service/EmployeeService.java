package com.soybean.server.service;

import com.soybean.server.common.BusinessException;
import com.soybean.server.common.PageResult;
import com.soybean.server.common.ResultCode;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.EmployeeForm;
import com.soybean.server.dto.EmployeeVO;
import com.soybean.server.entity.SysDepartment;
import com.soybean.server.entity.SysEmployee;
import com.soybean.server.repository.SysDepartmentRepository;
import com.soybean.server.repository.SysEmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 员工管理
 */
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private static final String STATUS_ACTIVE = "1";

    private final SysEmployeeRepository employeeRepository;

    private final SysDepartmentRepository departmentRepository;

    @Transactional(readOnly = true)
    public PageResult<EmployeeVO> page(long current, long size, String keyword, String status) {
        int pageSize = (int) Math.min(Math.max(size, 1), 100);
        int pageCurrent = (int) Math.max(current, 1);

        PageRequest pageRequest = PageRequest.of(pageCurrent - 1, pageSize,
                Sort.by(Sort.Direction.DESC, "id"));
        Page<SysEmployee> page = employeeRepository.search(keyword, status, pageRequest);

        List<EmployeeVO> records = page.getContent().stream().map(this::toVO).collect(Collectors.toList());

        return new PageResult<>(records, pageCurrent, pageSize, page.getTotalElements());
    }

    @Transactional
    public void add(EmployeeForm form) {
        validate(form, null);

        SysEmployee employee = new SysEmployee();
        applyForm(employee, form);
        employee.setCreateBy(UserContext.getOperator());
        employee.setCreateTime(LocalDateTime.now());

        employeeRepository.save(employee);
    }

    @Transactional
    public void update(Long id, EmployeeForm form) {
        SysEmployee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("员工不存在"));

        validate(form, id);
        applyForm(employee, form);
        employee.setUpdateBy(UserContext.getOperator());
        employee.setUpdateTime(LocalDateTime.now());

        employeeRepository.save(employee);
    }

    @Transactional
    public void delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new BusinessException("员工不存在");
        }

        employeeRepository.deleteById(id);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择要删除的员工");
        }

        employeeRepository.deleteAll(employeeRepository.findAllById(ids));
    }

    private void validate(EmployeeForm form, Long id) {
        if (form == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "员工信息不能为空");
        }
        if (!StringUtils.hasText(form.getCode())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "员工工号不能为空");
        }
        if (!StringUtils.hasText(form.getName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "员工姓名不能为空");
        }

        String code = form.getCode().trim();
        boolean exists = id == null ? employeeRepository.existsByCode(code)
                : employeeRepository.existsByCodeAndIdNot(code, id);

        if (exists) {
            throw new BusinessException("员工工号已存在");
        }
    }

    private void applyForm(SysEmployee employee, EmployeeForm form) {
        employee.setCode(form.getCode().trim());
        employee.setName(form.getName().trim());
        employee.setSex(form.getSex());
        employee.setAge(form.getAge());
        employee.setIdcard(form.getIdcard());
        employee.setPhone(form.getPhone());
        employee.setEmail(form.getEmail());

        if (form.getDepartmentId() == null) {
            employee.setDepartmentId(null);
            employee.setDepartment(null);
        } else {
            SysDepartment department = departmentRepository.findById(form.getDepartmentId())
                    .orElseThrow(() -> new BusinessException(ResultCode.PARAM_ERROR, "所属部门不存在"));

            employee.setDepartmentId(department.getId());
            employee.setDepartment(department.getName());
        }

        employee.setPosition(form.getPosition());
        employee.setHireDate(form.getHireDate());
        employee.setStatus(StringUtils.hasText(form.getStatus()) ? form.getStatus() : STATUS_ACTIVE);
        employee.setRemark(form.getRemark());
    }

    private EmployeeVO toVO(SysEmployee employee) {
        EmployeeVO vo = new EmployeeVO();
        vo.setId(employee.getId());
        vo.setCode(employee.getCode());
        vo.setName(employee.getName());
        vo.setSex(employee.getSex());
        vo.setAge(employee.getAge());
        vo.setIdcard(employee.getIdcard());
        vo.setPhone(employee.getPhone());
        vo.setEmail(employee.getEmail());
        vo.setDepartmentId(employee.getDepartmentId());
        vo.setDepartment(employee.getDepartment());
        vo.setPosition(employee.getPosition());
        vo.setHireDate(employee.getHireDate());
        vo.setStatus(employee.getStatus());
        vo.setRemark(employee.getRemark());
        vo.setCreateBy(employee.getCreateBy());
        vo.setCreateTime(employee.getCreateTime());
        vo.setUpdateBy(employee.getUpdateBy());
        vo.setUpdateTime(employee.getUpdateTime());

        return vo;
    }
}
