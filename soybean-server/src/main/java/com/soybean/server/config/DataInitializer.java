package com.soybean.server.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.soybean.server.common.PasswordUtil;
import com.soybean.server.common.UserContext;
import com.soybean.server.dto.MenuButtonForm;
import com.soybean.server.entity.SysAccessDevice;
import com.soybean.server.entity.SysDepartment;
import com.soybean.server.entity.SysDict;
import com.soybean.server.entity.SysDrugCategory;
import com.soybean.server.entity.SysMenu;
import com.soybean.server.entity.SysMenuButton;
import com.soybean.server.entity.SysRole;
import com.soybean.server.entity.SysRoleButton;
import com.soybean.server.entity.SysRoleMenu;
import com.soybean.server.entity.SysUser;
import com.soybean.server.repository.SysDepartmentRepository;
import com.soybean.server.repository.SysDictRepository;
import com.soybean.server.repository.SysDrugCategoryRepository;
import com.soybean.server.repository.SysAccessDeviceRepository;
import com.soybean.server.repository.SysMenuButtonRepository;
import com.soybean.server.repository.SysMenuRepository;
import com.soybean.server.repository.SysRoleButtonRepository;
import com.soybean.server.repository.SysRoleMenuRepository;
import com.soybean.server.repository.SysRoleRepository;
import com.soybean.server.repository.SysUserRepository;
import com.soybean.server.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 启动时初始化角色、演示账号、菜单与角色授权（幂等，已存在则跳过）
 *
 * <p>账号密码均为 123456，与前端登录页的超级管理员/管理员/普通用户按钮对应</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final String DEFAULT_PASSWORD = "123456";

    private static final String SUPER_ROLE_CODE = "R_SUPER";

    private static final String ADMIN_ROLE_CODE = "R_ADMIN";

    private static final String MENU_SEED_FILE = "menu-seed.json";

    private final SysRoleRepository roleRepository;

    private final SysUserRepository userRepository;

    private final SysMenuRepository menuRepository;

    private final SysMenuButtonRepository buttonRepository;

    private final SysRoleMenuRepository roleMenuRepository;

    private final SysRoleButtonRepository roleButtonRepository;

    private final SysDepartmentRepository departmentRepository;

    private final SysAccessDeviceRepository accessDeviceRepository;

    private final SysDictRepository dictRepository;

    private final SysDrugCategoryRepository drugCategoryRepository;

    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void run(String... args) {
        SysRole superRole = ensureRole("超级管理员", "R_SUPER", "拥有系统全部权限");
        SysRole adminRole = ensureRole("管理员", "R_ADMIN", "拥有业务管理权限");
        SysRole userRole = ensureRole("普通用户", "R_USER", "拥有基础查看权限");

        ensureUser("Soybean", "Soybean", superRole);
        ensureUser("Super", "超级管理员", superRole);
        ensureUser("Admin", "管理员", adminRole);
        ensureUser("User", "普通用户", userRole);

        seedDepartments();
        seedAccessDevices();
        seedDicts();
        seedDrugCategories();

        List<MenuSeed> seeds = loadMenuSeeds();
        if (seeds.isEmpty()) {
            return;
        }

        List<MenuSeed> createdSeeds = seedMenus(seeds);
        seedAuthorizations(seeds, superRole, adminRole, userRole, createdSeeds);
    }

    private SysRole ensureRole(String roleName, String roleCode, String roleDesc) {
        return roleRepository.findByRoleCode(roleCode).orElseGet(() -> {
            SysRole role = new SysRole();
            role.setRoleName(roleName);
            role.setRoleCode(roleCode);
            role.setRoleDesc(roleDesc);
            role.setStatus(RoleService.STATUS_ENABLED);
            role.setCreateBy(UserContext.SYSTEM_OPERATOR);
            role.setCreateTime(LocalDateTime.now());

            log.info("init role: {} ({})", roleName, roleCode);

            return roleRepository.save(role);
        });
    }

    private void ensureUser(String userName, String nickName, SysRole role) {
        if (userRepository.existsByUserName(userName)) {
            return;
        }

        SysUser user = new SysUser();
        user.setUserName(userName);
        user.setPassword(PasswordUtil.encode(DEFAULT_PASSWORD));
        user.setNickName(nickName);
        user.setUserGender("1");
        user.setUserEmail(userName.toLowerCase() + "@soybean.com");
        user.setStatus(RoleService.STATUS_ENABLED);
        user.setCreateBy(UserContext.SYSTEM_OPERATOR);
        user.setCreateTime(LocalDateTime.now());
        user.setRoles(Collections.singleton(role));

        log.info("init user: {} / {}", userName, DEFAULT_PASSWORD);

        userRepository.save(user);
    }

    /**
     * 初始化部门树（仅在部门表为空时执行）
     */
    private void seedDepartments() {
        if (departmentRepository.count() > 0) {
            return;
        }

        SysDepartment root = createDepartment("总公司", 0L, "HQ", 0);
        createDepartment("技术部", root.getId(), "TECH", 1);
        createDepartment("人事部", root.getId(), "HR", 2);
        createDepartment("财务部", root.getId(), "FIN", 3);
        createDepartment("市场部", root.getId(), "MKT", 4);
    }

    private SysDepartment createDepartment(String name, Long parentId, String code, int order) {
        SysDepartment department = new SysDepartment();
        department.setName(name);
        department.setParentId(parentId);
        department.setCode(code);
        department.setOrder(order);
        department.setStatus(RoleService.STATUS_ENABLED);
        department.setCreateBy(UserContext.SYSTEM_OPERATOR);
        department.setCreateTime(LocalDateTime.now());

        log.info("init department: {} ({})", name, code);

        return departmentRepository.save(department);
    }

    /**
     * 初始化演示门禁设备（仅在门禁表为空时执行）
     */
    private void seedAccessDevices() {
        if (accessDeviceRepository.count() > 0) {
            return;
        }

        createAccessDevice("东门门禁", "园区东门");
        createAccessDevice("西门门禁", "园区西门");
    }

    private void createAccessDevice(String name, String location) {
        SysAccessDevice device = new SysAccessDevice();
        device.setDeviceId(UUID.randomUUID().toString());
        device.setName(name);
        device.setLocation(location);
        device.setStatus(RoleService.STATUS_ENABLED);
        device.setCreateBy(UserContext.SYSTEM_OPERATOR);
        device.setCreateTime(LocalDateTime.now());

        log.info("init access device: {} ({})", name, device.getDeviceId());

        accessDeviceRepository.save(device);
    }

    /**
     * 初始化示例字典树（仅在字典表为空时执行）
     */
    private void seedDicts() {
        if (dictRepository.count() > 0) {
            return;
        }

        SysDict gender = createDict("性别", 0L, "gender", null, 0);
        createDict("男", gender.getId(), null, "1", 0);
        createDict("女", gender.getId(), null, "2", 1);

        SysDict status = createDict("状态", 0L, "status", null, 1);
        createDict("启用", status.getId(), null, "1", 0);
        createDict("禁用", status.getId(), null, "2", 1);
    }

    private SysDict createDict(String name, Long parentId, String code, String value, int order) {
        SysDict dict = new SysDict();
        dict.setParentId(parentId);
        dict.setName(name);
        dict.setCode(code);
        dict.setValue(value);
        dict.setOrder(order);
        dict.setStatus(RoleService.STATUS_ENABLED);
        dict.setCreateBy(UserContext.SYSTEM_OPERATOR);
        dict.setCreateTime(LocalDateTime.now());

        log.info("init dict: {} ({})", name, code);

        return dictRepository.save(dict);
    }

    /**
     * 初始化药品分类（仅在药品分类表为空时执行）
     */
    private void seedDrugCategories() {
        if (drugCategoryRepository.count() > 0) {
            return;
        }

        createDrugCategory("抗生素", "ATB", 0);
        createDrugCategory("解热镇痛", "ANALGESIC", 1);
        createDrugCategory("感冒用药", "COLD", 2);
        createDrugCategory("消化系统", "DIGESTIVE", 3);
        createDrugCategory("心血管", "CARDIO", 4);
        createDrugCategory("外用消毒", "EXTERNAL", 5);
        createDrugCategory("急救药品", "EMERGENCY", 6);
    }

    private SysDrugCategory createDrugCategory(String name, String code, int order) {
        SysDrugCategory category = new SysDrugCategory();
        category.setParentId(0L);
        category.setName(name);
        category.setCode(code);
        category.setOrder(order);
        category.setStatus(RoleService.STATUS_ENABLED);
        category.setCreateBy(UserContext.SYSTEM_OPERATOR);
        category.setCreateTime(LocalDateTime.now());

        log.info("init drug category: {} ({})", name, code);

        return drugCategoryRepository.save(category);
    }

    private List<MenuSeed> loadMenuSeeds() {
        ClassPathResource resource = new ClassPathResource(MENU_SEED_FILE);

        if (!resource.exists()) {
            log.warn("菜单种子文件 {} 不存在，跳过菜单初始化", MENU_SEED_FILE);

            return Collections.emptyList();
        }

        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, new TypeReference<List<MenuSeed>>() {
            });
        } catch (IOException e) {
            log.error("读取菜单种子文件失败", e);

            return Collections.emptyList();
        }
    }

    /**
     * 导入菜单种子，已存在的按路由名称跳过
     *
     * @return 本次新插入的菜单种子
     */
    private List<MenuSeed> seedMenus(List<MenuSeed> seeds) {
        Map<String, Long> idByRoute = new HashMap<>();
        List<MenuSeed> createdSeeds = new ArrayList<>();

        for (MenuSeed seed : seeds) {
            SysMenu menu = menuRepository.findByRouteName(seed.getRouteName()).orElse(null);

            if (menu == null) {
                menu = new SysMenu();
                menu.setMenuType(seed.getMenuType());
                menu.setMenuName(seed.getMenuName());
                menu.setRouteName(seed.getRouteName());
                menu.setRoutePath(seed.getRoutePath());
                menu.setComponent(seed.getComponent());
                menu.setRedirectJson(seed.getRedirectJson());
                menu.setPropsJson(seed.getPropsJson());
                menu.setIcon(seed.getIcon());
                menu.setIconType(seed.getIconType());
                menu.setI18nKey(seed.getI18nKey());
                menu.setOrder(seed.getOrder());
                menu.setStatus(seed.getStatus());
                menu.setConstant(seed.getConstant());
                menu.setKeepAlive(seed.getKeepAlive());
                menu.setHideInMenu(seed.getHideInMenu());
                menu.setActiveMenu(seed.getActiveMenu());
                menu.setMultiTab(seed.getMultiTab());
                menu.setFixedIndexInTab(seed.getFixedIndexInTab());
                menu.setHref(seed.getHref());
                menu.setQueryJson(seed.getQueryJson());
                menu.setParentId(0L);
                menu.setCreateBy(UserContext.SYSTEM_OPERATOR);
                menu.setCreateTime(LocalDateTime.now());

                menu = menuRepository.save(menu);

                createdSeeds.add(seed);

                log.info("init menu: {} ({})", seed.getRouteName(), seed.getMenuName());
            }

            idByRoute.put(seed.getRouteName(), menu.getId());

            seedButtons(menu.getId(), seed.getButtons());
        }

        // 第一遍插入完成后再修正父子关系，避免父菜单 id 不存在
        for (MenuSeed seed : seeds) {
            Long menuId = idByRoute.get(seed.getRouteName());
            if (menuId == null) {
                continue;
            }

            Long parentId = seed.getParentRouteName() == null
                    ? 0L
                    : idByRoute.getOrDefault(seed.getParentRouteName(), 0L);

            SysMenu menu = menuRepository.findById(menuId).orElse(null);
            if (menu == null || Objects.equals(menu.getParentId(), parentId)) {
                continue;
            }

            menu.setParentId(parentId);
            menu.setUpdateBy(UserContext.SYSTEM_OPERATOR);
            menu.setUpdateTime(LocalDateTime.now());
            menuRepository.save(menu);
        }

        return createdSeeds;
    }

    private void seedButtons(Long menuId, List<MenuButtonForm> buttons) {
        if (buttons == null || buttons.isEmpty() || !buttonRepository.findByMenuId(menuId).isEmpty()) {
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
            entity.setCreateBy(UserContext.SYSTEM_OPERATOR);
            entity.setCreateTime(LocalDateTime.now());
            buttonRepository.save(entity);
        }
    }

    /**
     * 初始化角色授权（仅在授权表为空时执行）
     *
     * <ul>
     *   <li>R_SUPER：全部菜单与按钮</li>
     *   <li>R_ADMIN：meta.roles 含 R_ADMIN 的菜单及其祖先</li>
     *   <li>R_USER：未限定角色的公共页面</li>
     * </ul>
     */
    private void seedAuthorizations(List<MenuSeed> seeds, SysRole superRole, SysRole adminRole, SysRole userRole,
                                    List<MenuSeed> createdSeeds) {
        List<SysMenu> menus = menuRepository.findAll();
        Map<Long, String> routeNameByMenuId = new HashMap<>();

        for (SysMenu menu : menus) {
            routeNameByMenuId.put(menu.getId(), menu.getRouteName());
        }

        Map<String, List<String>> seedRoles = new HashMap<>();
        seeds.forEach(seed -> seedRoles.put(seed.getRouteName(),
                seed.getRoles() == null ? Collections.emptyList() : seed.getRoles()));

        if (roleMenuRepository.count() == 0) {
            Set<Long> allMenuIds = new LinkedHashSet<>(routeNameByMenuId.keySet());
            grantMenus(superRole.getId(), allMenuIds);

            Set<Long> adminMenuIds = menus.stream()
                    .filter(menu -> Boolean.TRUE.equals(menu.getConstant())
                            || seedRoles.getOrDefault(menu.getRouteName(), Collections.emptyList()).contains(ADMIN_ROLE_CODE))
                    .map(SysMenu::getId)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            grantMenus(adminRole.getId(), withAncestors(adminMenuIds, menus));

            Set<Long> userMenuIds = menus.stream()
                    .filter(menu -> Boolean.TRUE.equals(menu.getConstant())
                            || seedRoles.getOrDefault(menu.getRouteName(), Collections.emptyList()).isEmpty())
                    .map(SysMenu::getId)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            grantMenus(userRole.getId(), withAncestors(userMenuIds, menus));
        } else if (!createdSeeds.isEmpty()) {
            // 历史库增量导入的新菜单，按种子声明的角色补授权
            grantNewMenus(createdSeeds);
        }

        if (roleButtonRepository.count() == 0) {
            grantButtons(superRole.getId(), buttonRepository.findAll().stream()
                    .map(SysMenuButton::getId).collect(Collectors.toList()));
            grantButtons(adminRole.getId(), grantedButtonIds(adminRole.getId()));
            grantButtons(userRole.getId(), grantedButtonIds(userRole.getId()));
        }

        ensureHome(superRole, "home");
        ensureHome(adminRole, "manage_user");
        ensureHome(userRole, "home");
    }

    /**
     * 增量授权：新增菜单按其种子声明的角色授权，并同步授权该菜单下的按钮
     */
    private void grantNewMenus(List<MenuSeed> createdSeeds) {
        Map<String, SysRole> roleByCode = roleRepository.findAll().stream()
                .collect(Collectors.toMap(SysRole::getRoleCode, role -> role, (a, b) -> a));

        for (MenuSeed seed : createdSeeds) {
            SysMenu menu = menuRepository.findByRouteName(seed.getRouteName()).orElse(null);
            if (menu == null) {
                continue;
            }

            List<Long> menuButtonIds = buttonRepository.findByMenuId(menu.getId()).stream()
                    .map(SysMenuButton::getId)
                    .collect(Collectors.toList());

            // 超级管理员始终拥有新增菜单与按钮，避免增量导入后权限缺失
            SysRole superRole = roleByCode.get(SUPER_ROLE_CODE);
            if (superRole != null) {
                grantMenuIfAbsent(superRole.getId(), menu.getId());
                grantButtonsIfAbsent(superRole.getId(), menuButtonIds);
            }

            if (seed.getRoles() == null || seed.getRoles().isEmpty()) {
                continue;
            }

            for (String roleCode : seed.getRoles()) {
                SysRole role = roleByCode.get(roleCode);
                if (role == null) {
                    continue;
                }

                grantMenuIfAbsent(role.getId(), menu.getId());
                grantButtonsIfAbsent(role.getId(), menuButtonIds);
            }
        }
    }

    private void grantMenuIfAbsent(Long roleId, Long menuId) {
        if (roleMenuRepository.findMenuIdsByRoleId(roleId).contains(menuId)) {
            return;
        }

        grantMenus(roleId, Collections.singleton(menuId));
    }

    private void grantButtonsIfAbsent(Long roleId, List<Long> buttonIds) {
        if (buttonIds.isEmpty()) {
            return;
        }

        Set<Long> granted = new LinkedHashSet<>(roleButtonRepository.findButtonIdsByRoleId(roleId));
        List<Long> newButtonIds = buttonIds.stream()
                .filter(granted::add)
                .collect(Collectors.toList());

        grantButtons(roleId, newButtonIds);
    }

    private Set<Long> withAncestors(Set<Long> menuIds, List<SysMenu> menus) {
        Map<Long, Long> parentOf = menus.stream()
                .collect(Collectors.toMap(SysMenu::getId, menu -> menu.getParentId() == null ? 0L : menu.getParentId()));

        Set<Long> result = new LinkedHashSet<>(menuIds);
        List<Long> pending = new ArrayList<>(menuIds);

        while (!pending.isEmpty()) {
            Long menuId = pending.remove(0);
            Long parentId = parentOf.get(menuId);
            if (parentId != null && parentId != 0L && result.add(parentId)) {
                pending.add(parentId);
            }
        }

        return result;
    }

    private void grantMenus(Long roleId, Set<Long> menuIds) {
        for (Long menuId : menuIds) {
            SysRoleMenu roleMenu = new SysRoleMenu();
            roleMenu.setRoleId(roleId);
            roleMenu.setMenuId(menuId);
            roleMenuRepository.save(roleMenu);
        }
    }

    private List<Long> grantedButtonIds(Long roleId) {
        List<Long> menuIds = roleMenuRepository.findMenuIdsByRoleId(roleId);
        if (menuIds.isEmpty()) {
            return Collections.emptyList();
        }

        return buttonRepository.findByMenuIdIn(menuIds).stream()
                .map(SysMenuButton::getId)
                .distinct()
                .collect(Collectors.toList());
    }

    private void grantButtons(Long roleId, List<Long> buttonIds) {
        for (Long buttonId : new HashSet<>(buttonIds)) {
            SysRoleButton roleButton = new SysRoleButton();
            roleButton.setRoleId(roleId);
            roleButton.setButtonId(buttonId);
            roleButtonRepository.save(roleButton);
        }
    }

    private void ensureHome(SysRole role, String home) {
        if (StringUtils.hasText(role.getHomeRoute())) {
            return;
        }

        role.setHomeRoute(home);
        roleRepository.save(role);
    }
}
