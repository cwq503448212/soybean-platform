package com.soybean.server.service;

import com.soybean.server.common.BusinessException;
import com.soybean.server.common.PageResult;
import com.soybean.server.common.ResultCode;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.AccessDeviceForm;
import com.soybean.server.dto.AccessDeviceVO;
import com.soybean.server.entity.SysAccessDevice;
import com.soybean.server.repository.SysAccessDeviceRepository;
import com.soybean.server.repository.SysAccessRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 门禁设备管理
 */
@Service
@RequiredArgsConstructor
public class AccessDeviceService {

    private static final String STATUS_ENABLED = "1";

    private final SysAccessDeviceRepository deviceRepository;

    private final SysAccessRecordRepository recordRepository;

    @Transactional(readOnly = true)
    public PageResult<AccessDeviceVO> page(long current, long size, String keyword, String status) {
        int pageSize = (int) Math.min(Math.max(size, 1), 100);
        int pageCurrent = (int) Math.max(current, 1);

        PageRequest pageRequest = PageRequest.of(pageCurrent - 1, pageSize, Sort.by(Sort.Direction.DESC, "id"));
        Page<SysAccessDevice> page = deviceRepository.search(keyword, status, pageRequest);

        List<AccessDeviceVO> records = page.getContent().stream().map(this::toVO).collect(Collectors.toList());

        return new PageResult<>(records, pageCurrent, pageSize, page.getTotalElements());
    }

    /** 全部启用中的门禁设备，供打卡记录表单下拉使用 */
    @Transactional(readOnly = true)
    public List<AccessDeviceVO> listAll() {
        return deviceRepository.findAllByOrderByIdAsc().stream()
                .filter(device -> STATUS_ENABLED.equals(device.getStatus()))
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void add(AccessDeviceForm form) {
        validate(form);

        SysAccessDevice device = new SysAccessDevice();
        device.setDeviceId(UUID.randomUUID().toString());
        applyForm(device, form);
        device.setCreateBy(UserContext.getOperator());
        device.setCreateTime(LocalDateTime.now());

        deviceRepository.save(device);
    }

    @Transactional
    public void update(Long id, AccessDeviceForm form) {
        SysAccessDevice device = deviceRepository.findById(id)
                .orElseThrow(() -> new BusinessException("门禁设备不存在"));

        validate(form);
        applyForm(device, form);
        device.setUpdateBy(UserContext.getOperator());
        device.setUpdateTime(LocalDateTime.now());

        deviceRepository.save(device);
    }

    @Transactional
    public void delete(Long id) {
        removeOne(id);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择要删除的门禁设备");
        }

        for (Long id : ids) {
            removeOne(id);
        }
    }

    private void removeOne(Long id) {
        SysAccessDevice device = deviceRepository.findById(id)
                .orElseThrow(() -> new BusinessException("门禁设备不存在"));

        if (recordRepository.existsByDeviceId(device.getDeviceId())) {
            throw new BusinessException("该门禁下存在打卡记录，无法删除");
        }

        deviceRepository.deleteById(id);
    }

    private void validate(AccessDeviceForm form) {
        if (form == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "门禁信息不能为空");
        }
        if (!StringUtils.hasText(form.getName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "门禁名称不能为空");
        }
    }

    private void applyForm(SysAccessDevice device, AccessDeviceForm form) {
        device.setName(form.getName().trim());
        device.setLocation(form.getLocation());
        device.setStatus(StringUtils.hasText(form.getStatus()) ? form.getStatus() : STATUS_ENABLED);
        device.setRemark(form.getRemark());
    }

    private AccessDeviceVO toVO(SysAccessDevice device) {
        AccessDeviceVO vo = new AccessDeviceVO();
        vo.setId(device.getId());
        vo.setDeviceId(device.getDeviceId());
        vo.setName(device.getName());
        vo.setLocation(device.getLocation());
        vo.setStatus(device.getStatus());
        vo.setRemark(device.getRemark());
        vo.setCreateBy(device.getCreateBy());
        vo.setCreateTime(device.getCreateTime());
        vo.setUpdateBy(device.getUpdateBy());
        vo.setUpdateTime(device.getUpdateTime());

        return vo;
    }
}
