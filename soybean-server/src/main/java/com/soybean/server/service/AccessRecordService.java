package com.soybean.server.service;

import com.soybean.server.common.BusinessException;
import com.soybean.server.common.PageResult;
import com.soybean.server.common.ResultCode;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.AccessRecordForm;
import com.soybean.server.dto.AccessRecordVO;
import com.soybean.server.entity.SysAccessDevice;
import com.soybean.server.entity.SysAccessRecord;
import com.soybean.server.entity.SysEmployee;
import com.soybean.server.repository.SysAccessDeviceRepository;
import com.soybean.server.repository.SysAccessRecordRepository;
import com.soybean.server.repository.SysEmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 门禁打卡记录
 */
@Service
@RequiredArgsConstructor
public class AccessRecordService {

    private static final String DEFAULT_DIRECTION = "1";

    private static final String DEFAULT_RESULT = "1";

    private final SysAccessRecordRepository recordRepository;

    private final SysAccessDeviceRepository deviceRepository;

    private final SysEmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public PageResult<AccessRecordVO> page(long current, long size, String deviceId, String keyword, String result,
                                           String direction, String startDate, String endDate) {
        int pageSize = (int) Math.min(Math.max(size, 1), 100);
        int pageCurrent = (int) Math.max(current, 1);

        LocalDateTime startTime = parseStartTime(startDate);
        LocalDateTime endTime = parseEndTime(endDate);

        PageRequest pageRequest = PageRequest.of(pageCurrent - 1, pageSize, Sort.by(Sort.Direction.DESC, "recordTime")
                .and(Sort.by(Sort.Direction.DESC, "id")));
        Page<SysAccessRecord> page = recordRepository.search(deviceId, keyword, result, direction,
                startTime, endTime, pageRequest);

        List<AccessRecordVO> records = page.getContent().stream().map(this::toVO).collect(Collectors.toList());

        return new PageResult<>(records, pageCurrent, pageSize, page.getTotalElements());
    }

    @Transactional
    public void add(AccessRecordForm form) {
        if (form == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "打卡记录不能为空");
        }
        if (!StringUtils.hasText(form.getDeviceId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择门禁设备");
        }
        if (form.getEmployeeId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择打卡员工");
        }

        SysAccessDevice device = deviceRepository.findByDeviceId(form.getDeviceId())
                .orElseThrow(() -> new BusinessException(ResultCode.PARAM_ERROR, "门禁设备不存在"));
        SysEmployee employee = employeeRepository.findById(form.getEmployeeId())
                .orElseThrow(() -> new BusinessException(ResultCode.PARAM_ERROR, "员工不存在"));

        SysAccessRecord record = new SysAccessRecord();
        record.setDeviceId(device.getDeviceId());
        record.setDeviceName(device.getName());
        record.setEmployeeId(employee.getId());
        record.setEmployeeCode(employee.getCode());
        record.setEmployeeName(employee.getName());
        record.setRecordTime(form.getRecordTime() == null ? LocalDateTime.now() : form.getRecordTime());
        record.setDirection(StringUtils.hasText(form.getDirection()) ? form.getDirection() : DEFAULT_DIRECTION);
        record.setResult(StringUtils.hasText(form.getResult()) ? form.getResult() : DEFAULT_RESULT);
        record.setCredential(form.getCredential());
        record.setRemark(form.getRemark());
        record.setCreateBy(UserContext.getOperator());
        record.setCreateTime(LocalDateTime.now());

        recordRepository.save(record);
    }

    @Transactional
    public void delete(Long id) {
        if (!recordRepository.existsById(id)) {
            throw new BusinessException("打卡记录不存在");
        }

        recordRepository.deleteById(id);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择要删除的打卡记录");
        }

        recordRepository.deleteAll(recordRepository.findAllById(ids));
    }

    private LocalDateTime parseStartTime(String startDate) {
        return StringUtils.hasText(startDate) ? LocalDate.parse(startDate).atStartOfDay() : null;
    }

    private LocalDateTime parseEndTime(String endDate) {
        return StringUtils.hasText(endDate) ? LocalDate.parse(endDate).atTime(LocalTime.MAX) : null;
    }

    private AccessRecordVO toVO(SysAccessRecord record) {
        AccessRecordVO vo = new AccessRecordVO();
        vo.setId(record.getId());
        vo.setDeviceId(record.getDeviceId());
        vo.setDeviceName(record.getDeviceName());
        vo.setEmployeeId(record.getEmployeeId());
        vo.setEmployeeCode(record.getEmployeeCode());
        vo.setEmployeeName(record.getEmployeeName());
        vo.setRecordTime(record.getRecordTime());
        vo.setDirection(record.getDirection());
        vo.setResult(record.getResult());
        vo.setCredential(record.getCredential());
        vo.setRemark(record.getRemark());
        vo.setCreateBy(record.getCreateBy());
        vo.setCreateTime(record.getCreateTime());

        return vo;
    }
}
