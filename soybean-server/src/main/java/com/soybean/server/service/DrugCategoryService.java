package com.soybean.server.service;

import com.soybean.server.common.BusinessException;
import com.soybean.server.common.ResultCode;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.DrugCategoryForm;
import com.soybean.server.dto.DrugCategoryVO;
import com.soybean.server.entity.SysDrugCategory;
import com.soybean.server.repository.SysDrugCategoryRepository;
import com.soybean.server.repository.SysDrugRepository;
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
 * 药品分类管理
 */
@Service
@RequiredArgsConstructor
public class DrugCategoryService {

    private static final String STATUS_ENABLED = "1";

    private final SysDrugCategoryRepository categoryRepository;

    private final SysDrugRepository drugRepository;

    @Transactional(readOnly = true)
    public List<DrugCategoryVO> tree() {
        List<SysDrugCategory> categories = categoryRepository.findAllByOrderByOrderAscIdAsc();

        Map<Long, DrugCategoryVO> nodeMap = new LinkedHashMap<>();
        for (SysDrugCategory category : categories) {
            nodeMap.put(category.getId(), toVO(category));
        }

        List<DrugCategoryVO> roots = new ArrayList<>();
        for (SysDrugCategory category : categories) {
            DrugCategoryVO node = nodeMap.get(category.getId());
            DrugCategoryVO parent = nodeMap.get(category.getParentId());

            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }

        return roots;
    }

    @Transactional
    public void add(DrugCategoryForm form) {
        validate(form, null);

        SysDrugCategory category = new SysDrugCategory();
        applyForm(category, form);
        category.setCreateBy(UserContext.getOperator());
        category.setCreateTime(LocalDateTime.now());

        categoryRepository.save(category);
    }

    @Transactional
    public void update(Long id, DrugCategoryForm form) {
        SysDrugCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("药品分类不存在"));

        validate(form, id);
        applyForm(category, form);
        category.setUpdateBy(UserContext.getOperator());
        category.setUpdateTime(LocalDateTime.now());

        categoryRepository.save(category);
    }

    @Transactional
    public void delete(Long id) {
        removeOne(id);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择要删除的药品分类");
        }

        for (Long id : ids) {
            removeOne(id);
        }
    }

    private void removeOne(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new BusinessException("药品分类不存在");
        }
        if (categoryRepository.existsByParentId(id)) {
            throw new BusinessException("该分类下存在子分类，请先删除子分类");
        }
        if (drugRepository.existsByCategoryId(id)) {
            throw new BusinessException("该分类下存在药品，无法删除");
        }

        categoryRepository.deleteById(id);
    }

    private void validate(DrugCategoryForm form, Long id) {
        if (form == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "药品分类信息不能为空");
        }
        if (!StringUtils.hasText(form.getName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "分类名称不能为空");
        }

        String name = form.getName().trim();
        Long parentId = form.getParentId() == null ? 0L : form.getParentId();

        if (parentId != 0L) {
            if (!categoryRepository.existsById(parentId)) {
                throw new BusinessException("上级分类不存在");
            }
            if (Objects.equals(parentId, id)) {
                throw new BusinessException("上级分类不能选择自身");
            }
            if (isDescendant(parentId, id)) {
                throw new BusinessException("上级分类不能选择自己的下级分类");
            }
        }

        boolean exists = id == null ? categoryRepository.existsByNameAndParentId(name, parentId)
                : categoryRepository.existsByNameAndParentIdAndIdNot(name, parentId, id);

        if (exists) {
            throw new BusinessException("同级下已存在同名分类");
        }

        String code = StringUtils.hasText(form.getCode()) ? form.getCode().trim() : null;
        if (code != null) {
            boolean codeExists = id == null ? categoryRepository.existsByCode(code)
                    : categoryRepository.existsByCodeAndIdNot(code, id);
            if (codeExists) {
                throw new BusinessException("分类编码已存在");
            }
        }
    }

    /** 判断 candidateParentId 是否为 id 的下级分类 */
    private boolean isDescendant(Long candidateParentId, Long id) {
        if (id == null) {
            return false;
        }

        Map<Long, Long> parentOf = new HashMap<>();
        categoryRepository.findAll().forEach(category -> parentOf.put(category.getId(), category.getParentId()));

        Long current = candidateParentId;
        while (current != null && current != 0L) {
            if (Objects.equals(current, id)) {
                return true;
            }
            current = parentOf.get(current);
        }

        return false;
    }

    private void applyForm(SysDrugCategory category, DrugCategoryForm form) {
        category.setParentId(form.getParentId() == null ? 0L : form.getParentId());
        category.setName(form.getName().trim());
        category.setCode(StringUtils.hasText(form.getCode()) ? form.getCode().trim() : null);
        category.setOrder(form.getOrder() == null ? 0 : form.getOrder());
        category.setStatus(StringUtils.hasText(form.getStatus()) ? form.getStatus() : STATUS_ENABLED);
        category.setRemark(form.getRemark());
    }

    private DrugCategoryVO toVO(SysDrugCategory category) {
        DrugCategoryVO vo = new DrugCategoryVO();
        vo.setId(category.getId());
        vo.setParentId(category.getParentId());
        vo.setName(category.getName());
        vo.setCode(category.getCode());
        vo.setOrder(category.getOrder());
        vo.setStatus(category.getStatus());
        vo.setRemark(category.getRemark());
        vo.setCreateBy(category.getCreateBy());
        vo.setCreateTime(category.getCreateTime());
        vo.setUpdateBy(category.getUpdateBy());
        vo.setUpdateTime(category.getUpdateTime());

        return vo;
    }
}
