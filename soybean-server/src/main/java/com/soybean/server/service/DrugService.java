package com.soybean.server.service;

import com.soybean.server.common.BusinessException;
import com.soybean.server.common.PageResult;
import com.soybean.server.common.ResultCode;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.DrugForm;
import com.soybean.server.dto.DrugVO;
import com.soybean.server.entity.SysDrug;
import com.soybean.server.entity.SysDrugCategory;
import com.soybean.server.repository.SysDrugCategoryRepository;
import com.soybean.server.repository.SysDrugRepository;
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
 * 药品档案管理
 */
@Service
@RequiredArgsConstructor
public class DrugService {

    private static final String STATUS_ENABLED = "1";

    private final SysDrugRepository drugRepository;

    private final SysDrugCategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public PageResult<DrugVO> page(long current, long size, String keyword, Long categoryId,
                                   String prescriptionType, String status) {
        int pageSize = (int) Math.min(Math.max(size, 1), 100);
        int pageCurrent = (int) Math.max(current, 1);

        PageRequest pageRequest = PageRequest.of(pageCurrent - 1, pageSize, Sort.by(Sort.Direction.DESC, "id"));
        Page<SysDrug> page = drugRepository.search(keyword, categoryId, prescriptionType, status, pageRequest);

        List<DrugVO> records = page.getContent().stream().map(this::toVO).collect(Collectors.toList());

        return new PageResult<>(records, pageCurrent, pageSize, page.getTotalElements());
    }

    @Transactional
    public void add(DrugForm form) {
        validate(form, null);

        SysDrug drug = new SysDrug();
        applyForm(drug, form);
        drug.setCreateBy(UserContext.getOperator());
        drug.setCreateTime(LocalDateTime.now());

        drugRepository.save(drug);
    }

    @Transactional
    public void update(Long id, DrugForm form) {
        SysDrug drug = drugRepository.findById(id).orElseThrow(() -> new BusinessException("药品不存在"));

        validate(form, id);
        applyForm(drug, form);
        drug.setUpdateBy(UserContext.getOperator());
        drug.setUpdateTime(LocalDateTime.now());

        drugRepository.save(drug);
    }

    @Transactional
    public void delete(Long id) {
        if (!drugRepository.existsById(id)) {
            throw new BusinessException("药品不存在");
        }

        drugRepository.deleteById(id);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择要删除的药品");
        }

        drugRepository.deleteAll(drugRepository.findAllById(ids));
    }

    private void validate(DrugForm form, Long id) {
        if (form == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "药品信息不能为空");
        }
        if (!StringUtils.hasText(form.getDrugCode())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "药品编码不能为空");
        }
        if (!StringUtils.hasText(form.getName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "药品名称不能为空");
        }
        if (form.getCategoryId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "所属分类不能为空");
        }
        if (!categoryRepository.existsById(form.getCategoryId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "所属分类不存在");
        }

        String drugCode = form.getDrugCode().trim();
        boolean codeExists = id == null ? drugRepository.existsByDrugCode(drugCode)
                : drugRepository.existsByDrugCodeAndIdNot(drugCode, id);
        if (codeExists) {
            throw new BusinessException("药品编码已存在");
        }

        String approvalNo = StringUtils.hasText(form.getApprovalNo()) ? form.getApprovalNo().trim() : null;
        if (approvalNo != null) {
            boolean approvalExists = id == null ? drugRepository.existsByApprovalNo(approvalNo)
                    : drugRepository.existsByApprovalNoAndIdNot(approvalNo, id);
            if (approvalExists) {
                throw new BusinessException("批准文号已存在");
            }
        }
    }

    private void applyForm(SysDrug drug, DrugForm form) {
        drug.setDrugCode(form.getDrugCode().trim());
        drug.setName(form.getName().trim());
        drug.setCommonName(form.getCommonName());

        SysDrugCategory category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new BusinessException(ResultCode.PARAM_ERROR, "所属分类不存在"));
        drug.setCategoryId(category.getId());
        drug.setCategory(category.getName());

        drug.setDosageForm(form.getDosageForm());
        drug.setSpec(form.getSpec());
        drug.setUnit(form.getUnit());
        drug.setManufacturer(form.getManufacturer());
        drug.setApprovalNo(StringUtils.hasText(form.getApprovalNo()) ? form.getApprovalNo().trim() : null);
        drug.setPrescriptionType(form.getPrescriptionType());
        drug.setPrice(form.getPrice());
        drug.setStatus(StringUtils.hasText(form.getStatus()) ? form.getStatus() : STATUS_ENABLED);
        drug.setRemark(form.getRemark());
    }

    private DrugVO toVO(SysDrug drug) {
        DrugVO vo = new DrugVO();
        vo.setId(drug.getId());
        vo.setDrugCode(drug.getDrugCode());
        vo.setName(drug.getName());
        vo.setCommonName(drug.getCommonName());
        vo.setCategoryId(drug.getCategoryId());
        vo.setCategory(drug.getCategory());
        vo.setDosageForm(drug.getDosageForm());
        vo.setSpec(drug.getSpec());
        vo.setUnit(drug.getUnit());
        vo.setManufacturer(drug.getManufacturer());
        vo.setApprovalNo(drug.getApprovalNo());
        vo.setPrescriptionType(drug.getPrescriptionType());
        vo.setPrice(drug.getPrice());
        vo.setStatus(drug.getStatus());
        vo.setRemark(drug.getRemark());
        vo.setCreateBy(drug.getCreateBy());
        vo.setCreateTime(drug.getCreateTime());
        vo.setUpdateBy(drug.getUpdateBy());
        vo.setUpdateTime(drug.getUpdateTime());

        return vo;
    }
}
