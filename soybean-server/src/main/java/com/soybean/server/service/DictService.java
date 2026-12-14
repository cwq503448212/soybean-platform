package com.soybean.server.service;

import com.soybean.server.common.BusinessException;
import com.soybean.server.common.ResultCode;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.DictForm;
import com.soybean.server.dto.DictVO;
import com.soybean.server.entity.SysDict;
import com.soybean.server.repository.SysDictRepository;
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
 * 字典管理
 */
@Service
@RequiredArgsConstructor
public class DictService {

    private static final String STATUS_ENABLED = "1";

    private final SysDictRepository dictRepository;

    @Transactional(readOnly = true)
    public List<DictVO> tree() {
        List<SysDict> dicts = dictRepository.findAllByOrderByOrderAscIdAsc();

        Map<Long, DictVO> nodeMap = new LinkedHashMap<>();
        for (SysDict dict : dicts) {
            nodeMap.put(dict.getId(), toVO(dict));
        }

        List<DictVO> roots = new ArrayList<>();
        for (SysDict dict : dicts) {
            DictVO node = nodeMap.get(dict.getId());
            DictVO parent = nodeMap.get(dict.getParentId());

            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }

        return roots;
    }

    @Transactional
    public void add(DictForm form) {
        validate(form, null);

        SysDict dict = new SysDict();
        applyForm(dict, form);
        dict.setCreateBy(UserContext.getOperator());
        dict.setCreateTime(LocalDateTime.now());

        dictRepository.save(dict);
    }

    @Transactional
    public void update(Long id, DictForm form) {
        SysDict dict = dictRepository.findById(id).orElseThrow(() -> new BusinessException("字典不存在"));

        validate(form, id);
        applyForm(dict, form);
        dict.setUpdateBy(UserContext.getOperator());
        dict.setUpdateTime(LocalDateTime.now());

        dictRepository.save(dict);
    }

    @Transactional
    public void delete(Long id) {
        removeOne(id);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择要删除的字典");
        }

        for (Long id : ids) {
            removeOne(id);
        }
    }

    private void removeOne(Long id) {
        if (!dictRepository.existsById(id)) {
            throw new BusinessException("字典不存在");
        }
        if (dictRepository.existsByParentId(id)) {
            throw new BusinessException("该字典下存在子字典，请先删除子字典");
        }

        dictRepository.deleteById(id);
    }

    private void validate(DictForm form, Long id) {
        if (form == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "字典信息不能为空");
        }
        if (!StringUtils.hasText(form.getName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "字典名称不能为空");
        }

        String name = form.getName().trim();
        Long parentId = form.getParentId() == null ? 0L : form.getParentId();

        if (parentId != 0L) {
            if (!dictRepository.existsById(parentId)) {
                throw new BusinessException("上级字典不存在");
            }
            if (Objects.equals(parentId, id)) {
                throw new BusinessException("上级字典不能选择自身");
            }
            if (isDescendant(parentId, id)) {
                throw new BusinessException("上级字典不能选择自己的下级字典");
            }
        }

        boolean exists = id == null ? dictRepository.existsByNameAndParentId(name, parentId)
                : dictRepository.existsByNameAndParentIdAndIdNot(name, parentId, id);

        if (exists) {
            throw new BusinessException("同级下已存在同名字典");
        }

        String code = StringUtils.hasText(form.getCode()) ? form.getCode().trim() : null;
        if (code != null) {
            boolean codeExists = id == null ? dictRepository.existsByCode(code)
                    : dictRepository.existsByCodeAndIdNot(code, id);
            if (codeExists) {
                throw new BusinessException("字典编码已存在");
            }
        }
    }

    /** 判断 candidateParentId 是否为 id 的下级字典 */
    private boolean isDescendant(Long candidateParentId, Long id) {
        if (id == null) {
            return false;
        }

        Map<Long, Long> parentOf = new HashMap<>();
        dictRepository.findAll().forEach(dict -> parentOf.put(dict.getId(), dict.getParentId()));

        Long current = candidateParentId;
        while (current != null && current != 0L) {
            if (Objects.equals(current, id)) {
                return true;
            }
            current = parentOf.get(current);
        }

        return false;
    }

    private void applyForm(SysDict dict, DictForm form) {
        dict.setParentId(form.getParentId() == null ? 0L : form.getParentId());
        dict.setName(form.getName().trim());
        dict.setCode(StringUtils.hasText(form.getCode()) ? form.getCode().trim() : null);
        dict.setValue(form.getValue());
        dict.setOrder(form.getOrder() == null ? 0 : form.getOrder());
        dict.setStatus(StringUtils.hasText(form.getStatus()) ? form.getStatus() : STATUS_ENABLED);
        dict.setRemark(form.getRemark());
    }

    private DictVO toVO(SysDict dict) {
        DictVO vo = new DictVO();
        vo.setId(dict.getId());
        vo.setParentId(dict.getParentId());
        vo.setName(dict.getName());
        vo.setCode(dict.getCode());
        vo.setValue(dict.getValue());
        vo.setOrder(dict.getOrder());
        vo.setStatus(dict.getStatus());
        vo.setRemark(dict.getRemark());
        vo.setCreateBy(dict.getCreateBy());
        vo.setCreateTime(dict.getCreateTime());
        vo.setUpdateBy(dict.getUpdateBy());
        vo.setUpdateTime(dict.getUpdateTime());

        return vo;
    }
}
