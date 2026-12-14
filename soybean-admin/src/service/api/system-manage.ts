import { request } from '../request';

/** get role list */
export function fetchGetRoleList(params?: Api.SystemManage.RoleSearchParams) {
  return request<Api.SystemManage.RoleList>({
    url: '/systemManage/getRoleList',
    method: 'get',
    params
  });
}

/**
 * get all roles
 *
 * these roles are all enabled
 */
export function fetchGetAllRoles() {
  return request<Api.SystemManage.AllRole[]>({
    url: '/systemManage/getAllRoles',
    method: 'get'
  });
}

/** get user list */
export function fetchGetUserList(params?: Api.SystemManage.UserSearchParams) {
  return request<Api.SystemManage.UserList>({
    url: '/systemManage/getUserList',
    method: 'get',
    params
  });
}

/** add user */
export function fetchAddUser(data: Api.SystemManage.UserForm) {
  return request({
    url: '/systemManage/addUser',
    method: 'post',
    data
  });
}

/**
 * update user
 *
 * @param id user id
 * @param data user form
 */
export function fetchUpdateUser(id: number, data: Api.SystemManage.UserForm) {
  return request({
    url: `/systemManage/updateUser/${id}`,
    method: 'put',
    data
  });
}

/**
 * delete user
 *
 * @param id user id
 */
export function fetchDeleteUser(id: number) {
  return request({
    url: `/systemManage/deleteUser/${id}`,
    method: 'delete'
  });
}

/**
 * batch delete user
 *
 * @param ids user ids
 */
export function fetchBatchDeleteUser(ids: number[]) {
  return request({
    url: '/systemManage/batchDeleteUser',
    method: 'post',
    data: ids
  });
}

/** get employee list */
export function fetchGetEmployeeList(params?: Api.SystemManage.EmployeeSearchParams) {
  return request<Api.SystemManage.EmployeeList>({
    url: '/systemManage/getEmployeeList',
    method: 'get',
    params
  });
}

/** add employee */
export function fetchAddEmployee(data: Api.SystemManage.EmployeeForm) {
  return request({
    url: '/systemManage/addEmployee',
    method: 'post',
    data
  });
}

/**
 * update employee
 *
 * @param id employee id
 * @param data employee form
 */
export function fetchUpdateEmployee(id: number, data: Api.SystemManage.EmployeeForm) {
  return request({
    url: `/systemManage/updateEmployee/${id}`,
    method: 'put',
    data
  });
}

/**
 * delete employee
 *
 * @param id employee id
 */
export function fetchDeleteEmployee(id: number) {
  return request({
    url: `/systemManage/deleteEmployee/${id}`,
    method: 'delete'
  });
}

/**
 * batch delete employee
 *
 * @param ids employee ids
 */
export function fetchBatchDeleteEmployee(ids: number[]) {
  return request({
    url: '/systemManage/batchDeleteEmployee',
    method: 'post',
    data: ids
  });
}

/** get department tree */
export function fetchGetDepartmentTree() {
  return request<Api.SystemManage.Department[]>({
    url: '/systemManage/getDepartmentTree',
    method: 'get'
  });
}

/** add department */
export function fetchAddDepartment(data: Api.SystemManage.DepartmentForm) {
  return request({
    url: '/systemManage/addDepartment',
    method: 'post',
    data
  });
}

/**
 * update department
 *
 * @param id department id
 * @param data department form
 */
export function fetchUpdateDepartment(id: number, data: Api.SystemManage.DepartmentForm) {
  return request({
    url: `/systemManage/updateDepartment/${id}`,
    method: 'put',
    data
  });
}

/**
 * delete department
 *
 * @param id department id
 */
export function fetchDeleteDepartment(id: number) {
  return request({
    url: `/systemManage/deleteDepartment/${id}`,
    method: 'delete'
  });
}

/**
 * batch delete department
 *
 * @param ids department ids
 */
export function fetchBatchDeleteDepartment(ids: number[]) {
  return request({
    url: '/systemManage/batchDeleteDepartment',
    method: 'post',
    data: ids
  });
}

/** add role */
export function fetchAddRole(data: Api.SystemManage.RoleForm) {  return request({
    url: '/systemManage/addRole',
    method: 'post',
    data
  });
}

/**
 * update role
 *
 * @param id role id
 * @param data role form
 */
export function fetchUpdateRole(id: number, data: Api.SystemManage.RoleForm) {
  return request({
    url: `/systemManage/updateRole/${id}`,
    method: 'put',
    data
  });
}

/**
 * delete role
 *
 * @param id role id
 */
export function fetchDeleteRole(id: number) {
  return request({
    url: `/systemManage/deleteRole/${id}`,
    method: 'delete'
  });
}

/**
 * batch delete role
 *
 * @param ids role ids
 */
export function fetchBatchDeleteRole(ids: number[]) {
  return request({
    url: '/systemManage/batchDeleteRole',
    method: 'post',
    data: ids
  });
}

/** get menu list */
export function fetchGetMenuList(params?: Api.SystemManage.MenuSearchParams) {
  return request<Api.SystemManage.MenuList>({
    url: '/systemManage/getMenuList/v2',
    method: 'get',
    params
  });
}

/** add menu */
export function fetchAddMenu(data: Api.SystemManage.MenuForm) {
  return request({
    url: '/systemManage/addMenu',
    method: 'post',
    data
  });
}

/**
 * update menu
 *
 * @param id menu id
 * @param data menu form
 */
export function fetchUpdateMenu(id: number, data: Api.SystemManage.MenuForm) {
  return request({
    url: `/systemManage/updateMenu/${id}`,
    method: 'put',
    data
  });
}

/**
 * delete menu
 *
 * @param id menu id
 */
export function fetchDeleteMenu(id: number) {
  return request({
    url: `/systemManage/deleteMenu/${id}`,
    method: 'delete'
  });
}

/**
 * batch delete menu
 *
 * @param ids menu ids
 */
export function fetchBatchDeleteMenu(ids: number[]) {
  return request({
    url: '/systemManage/batchDeleteMenu',
    method: 'post',
    data: ids
  });
}

/**
 * get role menu auth
 *
 * @param roleId role id
 */
export function fetchGetRoleMenuAuth(roleId: number) {
  return request<Api.SystemManage.RoleMenuAuth>({
    url: '/systemManage/getRoleMenuAuth',
    method: 'get',
    params: { roleId }
  });
}

/** update role menu auth */
export function fetchUpdateRoleMenuAuth(data: Api.SystemManage.RoleMenuAuthForm) {
  return request({
    url: '/systemManage/updateRoleMenuAuth',
    method: 'post',
    data
  });
}

/** update role home route */
export function fetchUpdateRoleHome(data: Api.SystemManage.RoleHomeForm) {
  return request({
    url: '/systemManage/updateRoleHome',
    method: 'post',
    data
  });
}

/** get all buttons grouped by menu */
export function fetchGetAllButtons() {
  return request<Api.SystemManage.ButtonTree[]>({
    url: '/systemManage/getAllButtons',
    method: 'get'
  });
}

/**
 * get role button auth
 *
 * @param roleId role id
 */
export function fetchGetRoleButtonAuth(roleId: number) {
  return request<Api.SystemManage.RoleButtonAuth>({
    url: '/systemManage/getRoleButtonAuth',
    method: 'get',
    params: { roleId }
  });
}

/** update role button auth */
export function fetchUpdateRoleButtonAuth(data: Api.SystemManage.RoleButtonAuthForm) {
  return request({
    url: '/systemManage/updateRoleButtonAuth',
    method: 'post',
    data
  });
}

/** get all pages */
export function fetchGetAllPages() {
  return request<string[]>({
    url: '/systemManage/getAllPages',
    method: 'get'
  });
}

/** get menu tree */
export function fetchGetMenuTree() {
  return request<Api.SystemManage.MenuTree[]>({
    url: '/systemManage/getMenuTree',
    method: 'get'
  });
}
