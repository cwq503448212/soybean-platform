package com.soybean.server.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.soybean.server.common.BusinessException;
import com.soybean.server.common.PageResult;
import com.soybean.server.common.ResultCode;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.ButtonTreeVO;
import com.soybean.server.dto.MenuButtonForm;
import com.soybean.server.dto.MenuButtonVO;
import com.soybean.server.dto.MenuForm;
import com.soybean.server.dto.MenuTreeVO;
import com.soybean.server.dto.MenuVO;
import com.soybean.server.dto.RoleButtonAuthForm;
import com.soybean.server.dto.RoleButtonAuthVO;
import com.soybean.server.dto.RoleHomeForm;
import com.soybean.server.dto.RoleMenuAuthForm;
import com.soybean.server.dto.RoleMenuAuthVO;
import com.soybean.server.dto.UserRouteVO;
import com.soybean.server.entity.SysMenu;
import com.soybean.server.entity.SysMenuButton;
import com.soybean.server.entity.SysRole;
import com.soybean.server.entity.SysRoleButton;
import com.soybean.server.entity.SysRoleMenu;
import com.soybean.server.entity.SysUser;
import com.soybean.server.repository.SysMenuButtonRepository;
import com.soybean.server.repository.SysMenuRepository;
import com.soybean.server.repository.SysRoleButtonRepository;
import com.soybean.server.repository.SysRoleMenuRepository;
import com.soybean.server.repository.SysRoleRepository;
import com.soybean.server.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 菜单管理与动态路由
 */
@Service
@RequiredArgsConstructor
public class MenuService {

    public static final String STATUS_ENABLED = "1";

    /** 超级管理员角色编码，拥有全部菜单 */
    public static final String SUPER_ROLE = "R_SUPER";

    public static final String DEFAULT_HOME = "home";

    private static final String MENU_TYPE_DIRECTORY = "1";

    private static final String MENU_TYPE_MENU = "2";

    private static final String ICON_TYPE_LOCAL = "2";

    private final SysMenuRepository menuRepository;

    private final SysMenuButtonRepository buttonRepository;

    private final SysRoleMenuRepository roleMenuRepository;

    private final SysRoleButtonRepository roleButtonRepository;

    private final SysRoleRepository roleRepository;

    private final SysUserRepository userRepository;

    private final ObjectMapper objectMapper;

    // ==================== 菜单查询 ====================

    @Transactional(readOnly = true)
    public PageResult<MenuVO> page(long current, long size) {
        List<SysMenu> menus = findAllMenus();

        int pageSize = (int) Math.min(Math.max(size, 1), 100);
        int pageCurrent = (int) Math.max(current, 1);
        int from = (int) Math.min((long) (pageCurrent - 1) * pageSize, menus.size());
        int to = (int) Math.min((long) from + pageSize, menus.size());

        List<MenuVO> records = menus.subList(from, to).stream().map(this::toVO).collect(Collectors.toList());

        return new PageResult<>(records, pageCurrent, pageSize, menus.size());
    }

    @Transactional(readOnly = true)
    public List<MenuTreeVO> tree() {
        List<SysMenu> menus = findAllMenus().stream()
                .filter(menu -> !Boolean.TRUE.equals(menu.getConstant()))
                .collect(Collectors.toList());

        Map<Long, MenuTreeVO> nodeMap = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            MenuTreeVO node = new MenuTreeVO();
            node.setId(menu.getId());
            node.setLabel(menu.getMenuName());
            node.setI18nKey(menu.getI18nKey());
            node.setPId(menu.getParentId() == null ? 0L : menu.getParentId());
            nodeMap.put(menu.getId(), node);
        }

        List<MenuTreeVO> roots = new ArrayList<>();
        for (SysMenu menu : menus) {
            MenuTreeVO node = nodeMap.get(menu.getId());
            MenuTreeVO parent = nodeMap.get(node.getPId());
            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }

        return roots;
    }

    /** 所有页面路由名称，供菜单表单的页面下拉使用 */
    @Transactional(readOnly = true)
    public List<String> allPages() {
        return findAllMenus().stream()
                .filter(menu -> STATUS_ENABLED.equals(menu.getStatus()))
                .filter(menu -> StringUtils.hasText(menu.getComponent()) && menu.getComponent().contains("view."))
                .map(SysMenu::getRouteName)
                .distinct()
                .collect(Collectors.toList());
    }

    // ==================== 菜单增删改 ====================

    @Transactional
    public void add(MenuForm form) {
        validate(form, null);

        SysMenu menu = new SysMenu();
        applyForm(menu, form);
        menu.setCreateBy(UserContext.getOperator());
        menu.setCreateTime(LocalDateTime.now());

        SysMenu saved = menuRepository.save(menu);
        saveButtons(saved.getId(), form.getButtons());
    }

    @Transactional
    public void update(Long id, MenuForm form) {
        SysMenu menu = menuRepository.findById(id).orElseThrow(() -> new BusinessException("菜单不存在"));

        validate(form, id);
        applyForm(menu, form);
        menu.setUpdateBy(UserContext.getOperator());
        menu.setUpdateTime(LocalDateTime.now());

        menuRepository.save(menu);
        saveButtons(id, form.getButtons());
    }

    @Transactional
    public void delete(Long id) {
        List<Long> menuIds = collectSubtree(id);

        deleteMenuRelations(menuIds);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择要删除的菜单");
        }

        Set<Long> menuIds = new LinkedHashSet<>();
        ids.forEach(id -> menuIds.addAll(collectSubtree(id)));

        deleteMenuRelations(new ArrayList<>(menuIds));
    }

    private List<Long> collectSubtree(Long id) {
        List<Long> ids = new ArrayList<>();
        collectChildren(id, ids);

        return ids;
    }

    private void collectChildren(Long id, List<Long> ids) {
        ids.add(id);
        menuRepository.findByParentId(id).forEach(child -> collectChildren(child.getId(), ids));
    }

    private void deleteMenuRelations(List<Long> menuIds) {
        roleMenuRepository.deleteByMenuIdIn(menuIds);

        List<Long> buttonIds = buttonRepository.findByMenuIdIn(menuIds).stream()
                .map(SysMenuButton::getId)
                .collect(Collectors.toList());

        if (!buttonIds.isEmpty()) {
            roleButtonRepository.deleteByButtonIdIn(buttonIds);
            buttonRepository.deleteByMenuIdIn(menuIds);
        }

        menuRepository.deleteAll(menuRepository.findAllById(menuIds));
    }

    private void saveButtons(Long menuId, List<MenuButtonForm> buttons) {
        List<SysMenuButton> exists = buttonRepository.findByMenuId(menuId);
        if (!exists.isEmpty()) {
            roleButtonRepository.deleteByButtonIdIn(exists.stream().map(SysMenuButton::getId).collect(Collectors.toList()));
            buttonRepository.deleteByMenuId(menuId);
        }

        if (buttons == null) {
            return;
        }

        for (MenuButtonForm button : buttons) {
            if (button == null || !StringUtils.hasText(button.getCode())) {
                continue;
            }

            SysMenuButton entity = new SysMenuButton();
            entity.setMenuId(menuId);
            entity.setCode(button.getCode().trim());
            entity.setDesc(button.getDesc());
            entity.setCreateBy(UserContext.getOperator());
            entity.setCreateTime(LocalDateTime.now());
            buttonRepository.save(entity);
        }
    }

    private void validate(MenuForm form, Long id) {
        if (form == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "菜单信息不能为空");
        }
        if (!StringUtils.hasText(form.getMenuName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "菜单名称不能为空");
        }
        if (!StringUtils.hasText(form.getRouteName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "路由名称不能为空");
        }

        String routeName = form.getRouteName().trim();
        boolean exists = id == null ? menuRepository.existsByRouteName(routeName)
                : menuRepository.existsByRouteNameAndIdNot(routeName, id);

        if (exists) {
            throw new BusinessException("路由名称已存在");
        }

        Long parentId = form.getParentId();
        if (parentId != null && parentId > 0 && !menuRepository.existsById(parentId)) {
            throw new BusinessException("父级菜单不存在");
        }
    }

    private void applyForm(SysMenu menu, MenuForm form) {
        menu.setParentId(form.getParentId() == null ? 0L : form.getParentId());
        menu.setMenuType(StringUtils.hasText(form.getMenuType()) ? form.getMenuType() : MENU_TYPE_MENU);
        menu.setMenuName(form.getMenuName().trim());
        menu.setRouteName(form.getRouteName().trim());
        menu.setRoutePath(StringUtils.hasText(form.getRoutePath()) ? form.getRoutePath().trim() : "");
        menu.setComponent(form.getComponent());
        menu.setIcon(form.getIcon());
        menu.setIconType(StringUtils.hasText(form.getIconType()) ? form.getIconType() : "1");
        menu.setI18nKey(form.getI18nKey());
        menu.setOrder(form.getOrder() == null ? 0 : form.getOrder());
        menu.setStatus(StringUtils.hasText(form.getStatus()) ? form.getStatus() : STATUS_ENABLED);
        menu.setConstant(Boolean.TRUE.equals(form.getConstant()));
        menu.setKeepAlive(Boolean.TRUE.equals(form.getKeepAlive()));
        menu.setHideInMenu(Boolean.TRUE.equals(form.getHideInMenu()));
        menu.setActiveMenu(form.getActiveMenu());
        menu.setMultiTab(Boolean.TRUE.equals(form.getMultiTab()));
        menu.setFixedIndexInTab(form.getFixedIndexInTab());
        menu.setHref(form.getHref());
        menu.setQueryJson(normalizeQuery(form.getQuery()));
    }

    private String normalizeQuery(Object query) {
        if (query == null) {
            return null;
        }
        if (query instanceof Collection && ((Collection<?>) query).isEmpty()) {
            return null;
        }
        if (query instanceof Map && ((Map<?, ?>) query).isEmpty()) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(query);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "路由 query 格式不正确");
        }
    }

    private MenuVO toVO(SysMenu menu) {
        MenuVO vo = new MenuVO();
        vo.setId(menu.getId());
        vo.setParentId(menu.getParentId());
        vo.setMenuType(menu.getMenuType());
        vo.setMenuName(menu.getMenuName());
        vo.setRouteName(menu.getRouteName());
        vo.setRoutePath(menu.getRoutePath());
        vo.setComponent(menu.getComponent());
        vo.setIcon(menu.getIcon());
        vo.setIconType(menu.getIconType());
        vo.setI18nKey(menu.getI18nKey());
        vo.setOrder(menu.getOrder());
        vo.setStatus(menu.getStatus());
        vo.setConstant(menu.getConstant());
        vo.setKeepAlive(menu.getKeepAlive());
        vo.setHideInMenu(menu.getHideInMenu());
        vo.setActiveMenu(menu.getActiveMenu());
        vo.setMultiTab(menu.getMultiTab());
        vo.setFixedIndexInTab(menu.getFixedIndexInTab());
        vo.setHref(menu.getHref());
        vo.setQuery(parseJson(menu.getQueryJson()));
        vo.setCreateBy(menu.getCreateBy());
        vo.setCreateTime(menu.getCreateTime());
        vo.setUpdateBy(menu.getUpdateBy());
        vo.setUpdateTime(menu.getUpdateTime());
        vo.setButtons(buttonRepository.findByMenuId(menu.getId()).stream().map(button -> {
            MenuButtonVO buttonVO = new MenuButtonVO();
            buttonVO.setCode(button.getCode());
            buttonVO.setDesc(button.getDesc());

            return buttonVO;
        }).collect(Collectors.toList()));

        return vo;
    }

    // ==================== 角色授权 ====================

    @Transactional(readOnly = true)
    public RoleMenuAuthVO roleMenuAuth(Long roleId) {
        RoleMenuAuthVO vo = new RoleMenuAuthVO();
        vo.setMenuIds(roleMenuRepository.findMenuIdsByRoleId(roleId));
        vo.setHome(roleRepository.findById(roleId).map(SysRole::getHomeRoute).orElse(DEFAULT_HOME));

        return vo;
    }

    @Transactional
    public void updateRoleMenuAuth(RoleMenuAuthForm form) {
        if (form == null || form.getRoleId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "角色不能为空");
        }

        SysRole role = roleRepository.findById(form.getRoleId())
                .orElseThrow(() -> new BusinessException("角色不存在"));

        roleMenuRepository.deleteByRoleId(role.getId());
        roleMenuRepository.flush();

        if (form.getMenuIds() != null) {
            new LinkedHashSet<>(form.getMenuIds()).forEach(menuId -> {
                if (menuId == null) {
                    return;
                }
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(role.getId());
                roleMenu.setMenuId(menuId);
                roleMenuRepository.save(roleMenu);
            });
        }

        if (StringUtils.hasText(form.getHome())) {
            updateHome(role, form.getHome());
        }
    }

    @Transactional
    public void updateRoleHome(RoleHomeForm form) {
        if (form == null || form.getRoleId() == null || !StringUtils.hasText(form.getHome())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "参数不完整");
        }

        SysRole role = roleRepository.findById(form.getRoleId())
                .orElseThrow(() -> new BusinessException("角色不存在"));

        updateHome(role, form.getHome());
    }

    private void updateHome(SysRole role, String home) {
        role.setHomeRoute(home.trim());
        role.setUpdateBy(UserContext.getOperator());
        role.setUpdateTime(LocalDateTime.now());
        roleRepository.save(role);
    }

    @Transactional(readOnly = true)
    public RoleButtonAuthVO roleButtonAuth(Long roleId) {
        RoleButtonAuthVO vo = new RoleButtonAuthVO();
        vo.setButtonIds(roleButtonRepository.findButtonIdsByRoleId(roleId));

        return vo;
    }

    @Transactional
    public void updateRoleButtonAuth(RoleButtonAuthForm form) {
        if (form == null || form.getRoleId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "角色不能为空");
        }
        if (!roleRepository.existsById(form.getRoleId())) {
            throw new BusinessException("角色不存在");
        }

        roleButtonRepository.deleteByRoleId(form.getRoleId());
        roleButtonRepository.flush();

        if (form.getButtonIds() == null) {
            return;
        }

        new LinkedHashSet<>(form.getButtonIds()).forEach(buttonId -> {
            if (buttonId == null) {
                return;
            }
            SysRoleButton roleButton = new SysRoleButton();
            roleButton.setRoleId(form.getRoleId());
            roleButton.setButtonId(buttonId);
            roleButtonRepository.save(roleButton);
        });
    }

    @Transactional(readOnly = true)
    public List<ButtonTreeVO> allButtons() {
        Map<Long, List<SysMenuButton>> group = buttonRepository.findAll().stream()
                .collect(Collectors.groupingBy(SysMenuButton::getMenuId));

        List<ButtonTreeVO> tree = new ArrayList<>();
        for (SysMenu menu : findAllMenus()) {
            List<SysMenuButton> buttons = group.get(menu.getId());
            if (buttons == null || buttons.isEmpty()) {
                continue;
            }

            ButtonTreeVO groupNode = new ButtonTreeVO();
            groupNode.setId(-menu.getId());
            groupNode.setLabel(menu.getMenuName());
            groupNode.setI18nKey(menu.getI18nKey());

            for (SysMenuButton button : buttons) {
                ButtonTreeVO leaf = new ButtonTreeVO();
                leaf.setId(button.getId());
                leaf.setLabel(button.getCode());
                leaf.setCode(button.getCode());
                groupNode.getChildren().add(leaf);
            }

            tree.add(groupNode);
        }

        return tree;
    }

    /** 当前用户拥有的按钮权限编码 */
    @Transactional(readOnly = true)
    public List<String> userButtonCodes(SysUser user) {
        Set<Long> roleIds = user.getRoles().stream().map(SysRole::getId).collect(Collectors.toSet());
        boolean superRole = user.getRoles().stream().anyMatch(role -> SUPER_ROLE.equals(role.getRoleCode()));

        List<SysMenuButton> buttons;
        if (superRole) {
            buttons = buttonRepository.findAll();
        } else {
            if (roleIds.isEmpty()) {
                return new ArrayList<>();
            }
            List<Long> buttonIds = roleButtonRepository.findButtonIdsByRoleIdIn(roleIds);
            if (buttonIds.isEmpty()) {
                return new ArrayList<>();
            }
            buttons = buttonRepository.findByIdIn(buttonIds);
        }

        return buttons.stream().map(SysMenuButton::getCode).distinct().sorted().collect(Collectors.toList());
    }

    // ==================== 动态路由 ====================

    /** 常量路由，无需登录授权（403/404/500/login/iframe-page） */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> constantRoutes() {
        List<SysMenu> menus = findAllMenus().stream()
                .filter(menu -> STATUS_ENABLED.equals(menu.getStatus()))
                .filter(menu -> Boolean.TRUE.equals(menu.getConstant()))
                .collect(Collectors.toList());

        return buildRouteTree(menus);
    }

    /** 当前用户被授权的菜单路由 */
    @Transactional(readOnly = true)
    public UserRouteVO userRoutes(Long userId) {
        SysUser user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOKEN_INVALID, "用户不存在或已被删除"));

        List<SysMenu> menus = findAllMenus();
        Set<Long> grantedIds = resolveGrantedMenuIds(user, menus);

        List<SysMenu> authMenus = menus.stream()
                .filter(menu -> STATUS_ENABLED.equals(menu.getStatus()))
                .filter(menu -> !Boolean.TRUE.equals(menu.getConstant()))
                .filter(menu -> grantedIds.contains(menu.getId()))
                .collect(Collectors.toList());

        return new UserRouteVO(buildRouteTree(authMenus), resolveHome(user));
    }

    @Transactional(readOnly = true)
    public boolean routeExists(String routeName) {
        if (!StringUtils.hasText(routeName)) {
            return false;
        }

        return menuRepository.findByRouteName(routeName)
                .map(menu -> STATUS_ENABLED.equals(menu.getStatus()))
                .orElse(false);
    }

    private Set<Long> resolveGrantedMenuIds(SysUser user, List<SysMenu> menus) {
        Set<Long> grantedIds = new HashSet<>();

        boolean superRole = user.getRoles().stream().anyMatch(role -> SUPER_ROLE.equals(role.getRoleCode()));
        if (superRole) {
            menus.forEach(menu -> grantedIds.add(menu.getId()));
            return grantedIds;
        }

        List<Long> roleIds = user.getRoles().stream().map(SysRole::getId).collect(Collectors.toList());
        if (!roleIds.isEmpty()) {
            grantedIds.addAll(roleMenuRepository.findMenuIdsByRoleIdIn(roleIds));
        }

        // 补全祖先菜单，避免只授权子菜单时路由树断裂
        Map<Long, Long> parentOf = new HashMap<>();
        menus.forEach(menu -> parentOf.put(menu.getId(), menu.getParentId() == null ? 0L : menu.getParentId()));

        Deque<Long> queue = new ArrayDeque<>(grantedIds);
        while (!queue.isEmpty()) {
            Long menuId = queue.poll();
            Long parentId = parentOf.get(menuId);
            if (parentId != null && parentId != 0L && grantedIds.add(parentId)) {
                queue.add(parentId);
            }
        }

        return grantedIds;
    }

    private String resolveHome(SysUser user) {
        return user.getRoles().stream()
                .sorted((a, b) -> Objects.compare(a.getId(), b.getId(), Long::compareTo))
                .map(SysRole::getHomeRoute)
                .filter(StringUtils::hasText)
                .findFirst()
                .orElse(DEFAULT_HOME);
    }

    private List<Map<String, Object>> buildRouteTree(List<SysMenu> menus) {
        Map<Long, Map<String, Object>> nodeMap = new LinkedHashMap<>();
        Map<Long, SysMenu> menuMap = new HashMap<>();

        for (SysMenu menu : menus) {
            nodeMap.put(menu.getId(), toRoute(menu));
            menuMap.put(menu.getId(), menu);
        }

        List<Map<String, Object>> roots = new ArrayList<>();

        for (SysMenu menu : menus) {
            Map<String, Object> node = nodeMap.get(menu.getId());
            SysMenu parent = menu.getParentId() == null ? null : menuMap.get(menu.getParentId());

            if (parent == null) {
                roots.add(node);
                continue;
            }

            Map<String, Object> parentNode = nodeMap.get(parent.getId());
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> children = (List<Map<String, Object>>) parentNode.computeIfAbsent(
                    "children", key -> new ArrayList<Map<String, Object>>());
            children.add(node);
        }

        return roots;
    }

    private Map<String, Object> toRoute(SysMenu menu) {
        Map<String, Object> route = new LinkedHashMap<>();
        route.put("name", menu.getRouteName());
        route.put("path", menu.getRoutePath());
        route.put("id", String.valueOf(menu.getId()));

        if (StringUtils.hasText(menu.getComponent())) {
            route.put("component", menu.getComponent());
        }

        Object props = parseJson(menu.getPropsJson());
        if (props != null) {
            route.put("props", props);
        }

        Object redirect = parseJson(menu.getRedirectJson());
        if (redirect != null) {
            route.put("redirect", redirect);
        }

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("title", menu.getMenuName());

        if (StringUtils.hasText(menu.getI18nKey())) {
            meta.put("i18nKey", menu.getI18nKey());
        }
        if (StringUtils.hasText(menu.getIcon())) {
            if (ICON_TYPE_LOCAL.equals(menu.getIconType())) {
                meta.put("localIcon", menu.getIcon());
            } else {
                meta.put("icon", menu.getIcon());
            }
        }
        meta.put("order", menu.getOrder() == null ? 0 : menu.getOrder());

        if (Boolean.TRUE.equals(menu.getKeepAlive())) {
            meta.put("keepAlive", true);
        }
        if (Boolean.TRUE.equals(menu.getConstant())) {
            meta.put("constant", true);
        }
        if (Boolean.TRUE.equals(menu.getHideInMenu())) {
            meta.put("hideInMenu", true);
        }
        if (StringUtils.hasText(menu.getActiveMenu())) {
            meta.put("activeMenu", menu.getActiveMenu());
        }
        if (Boolean.TRUE.equals(menu.getMultiTab())) {
            meta.put("multiTab", true);
        }
        if (menu.getFixedIndexInTab() != null) {
            meta.put("fixedIndexInTab", menu.getFixedIndexInTab());
        }
        if (StringUtils.hasText(menu.getHref())) {
            meta.put("href", menu.getHref());
        }

        Object query = parseJson(menu.getQueryJson());
        if (query != null) {
            meta.put("query", query);
        }

        route.put("meta", meta);

        return route;
    }

    private Object parseJson(String json) {
        if (!StringUtils.hasText(json)) {
            return null;
        }

        try {
            return objectMapper.readValue(json, Object.class);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    // ==================== 供数据初始化使用 ====================

    @Transactional(readOnly = true)
    public List<SysMenu> findAllMenus() {
        return menuRepository.findAll(Sort.by(Sort.Direction.ASC, "order").and(Sort.by(Sort.Direction.ASC, "id")));
    }
}
