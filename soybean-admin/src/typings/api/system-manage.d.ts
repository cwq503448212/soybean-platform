declare namespace Api {
  /**
   * namespace SystemManage
   *
   * backend api module: "systemManage"
   */
  namespace SystemManage {
    type CommonSearchParams = Pick<Common.PaginatingCommonParams, 'current' | 'size'>;

    /** role */
    type Role = Common.CommonRecord<{
      /** role name */
      roleName: string;
      /** role code */
      roleCode: string;
      /** role description */
      roleDesc: string;
    }>;

    /** role search params */
    type RoleSearchParams = CommonType.RecordNullable<
      Pick<Api.SystemManage.Role, 'roleName' | 'roleCode' | 'status'> & CommonSearchParams
    >;

    /** role list */
    type RoleList = Common.PaginatingQueryRecord<Role>;

    /** role form of add / edit */
    type RoleForm = Pick<Role, 'roleName' | 'roleCode' | 'roleDesc' | 'status'>;

    /** all role */
    type AllRole = Pick<Role, 'id' | 'roleName' | 'roleCode'>;

    /**
     * user gender
     *
     * - "1": "male"
     * - "2": "female"
     */
    type UserGender = '1' | '2';

    /** user */
    type User = Common.CommonRecord<{
      /** user name */
      userName: string;
      /** user gender */
      userGender: UserGender | null;
      /** user nick name */
      nickName: string;
      /** user phone */
      userPhone: string;
      /** user email */
      userEmail: string;
      /** user role code collection */
      userRoles: string[];
    }>;

    /** user search params */
    type UserSearchParams = CommonType.RecordNullable<
      Pick<Api.SystemManage.User, 'userName' | 'userGender' | 'nickName' | 'userPhone' | 'userEmail' | 'status'> &
        CommonSearchParams
    >;

    /** user list */
    type UserList = Common.PaginatingQueryRecord<User>;

    /** user form of add / edit */
    type UserForm = Pick<
      User,
      'userName' | 'userGender' | 'nickName' | 'userPhone' | 'userEmail' | 'userRoles' | 'status'
    > & {
      /** only used when adding, empty means the default password 123456 */
      password?: string;
    };

    /**
     * employee sex
     *
     * - "1": "male"
     * - "2": "female"
     */
    type EmployeeSex = '1' | '2';

    /** employee */
    type Employee = Common.CommonRecord<{
      /** employee code, unique */
      code: string;
      /** employee name */
      name: string;
      /** employee sex */
      sex: EmployeeSex | null;
      /** employee age */
      age: number | null;
      /** employee id card */
      idcard: string;
      /** employee phone */
      phone: string;
      /** employee email */
      email: string;
      /** department id */
      departmentId: number | null;
      /** employee department name */
      department: string;
      /** employee position */
      position: string;
      /** employee hire date, format: yyyy-MM-dd */
      hireDate: string | null;
      /** employee remark */
      remark: string;
    }>;

    /** employee search params */
    type EmployeeSearchParams = CommonType.RecordNullable<
      {
        /** keyword of employee code, name or phone */
        keyword: string;
        /** employee status */
        status: Api.Common.EnableStatus;
      } & CommonSearchParams
    >;

    /** employee list */
    type EmployeeList = Common.PaginatingQueryRecord<Employee>;

    /** employee form of add / edit */
    type EmployeeForm = Pick<
      Employee,
      | 'code'
      | 'name'
      | 'sex'
      | 'age'
      | 'idcard'
      | 'phone'
      | 'email'
      | 'departmentId'
      | 'position'
      | 'hireDate'
      | 'status'
      | 'remark'
    >;

    /** department tree node */
    type Department = Common.CommonRecord<{
      /** parent department id, 0 means root */
      parentId: number;
      /** department name */
      name: string;
      /** department code */
      code: string;
      /** department leader */
      leader: string;
      /** department phone */
      phone: string;
      /** department order */
      order: number;
      /** department remark */
      remark: string;
      /** children departments */
      children?: Department[] | null;
    }>;

    /** department form of add / edit */
    type DepartmentForm = Pick<
      Department,
      'parentId' | 'name' | 'code' | 'leader' | 'phone' | 'order' | 'status' | 'remark'
    >;

    /**
     * menu type
     *
     * - "1": directory
     * - "2": menu
     */
    type MenuType = '1' | '2';

    type MenuButton = {
      /**
       * button code
       *
       * it can be used to control the button permission
       */
      code: string;
      /** button description */
      desc: string;
    };

    /**
     * icon type
     *
     * - "1": iconify icon
     * - "2": local icon
     */
    type IconType = '1' | '2';

    type MenuPropsOfRoute = Pick<
      import('vue-router').RouteMeta,
      | 'i18nKey'
      | 'keepAlive'
      | 'constant'
      | 'order'
      | 'href'
      | 'hideInMenu'
      | 'activeMenu'
      | 'multiTab'
      | 'fixedIndexInTab'
      | 'query'
    >;

    type Menu = Common.CommonRecord<{
      /** parent menu id */
      parentId: number;
      /** menu type */
      menuType: MenuType;
      /** menu name */
      menuName: string;
      /** route name */
      routeName: string;
      /** route path */
      routePath: string;
      /** component */
      component?: string;
      /** iconify icon name or local icon name */
      icon: string;
      /** icon type */
      iconType: IconType;
      /** buttons */
      buttons?: MenuButton[] | null;
      /** children menu */
      children?: Menu[] | null;
    }> &
      MenuPropsOfRoute;

    /** menu list */
    type MenuList = Common.PaginatingQueryRecord<Menu>;

    type MenuTree = {
      id: number;
      label: string;
      pId: number;
      i18nKey?: string | null;
      children?: MenuTree[];
    };

    /** menu search params */
    type MenuSearchParams = CommonSearchParams;

    /** menu query item of route meta */
    type MenuQueryItem = {
      key: string;
      value: string;
    };

    /** menu form of add / edit, the component is composed of layout and page */
    type MenuForm = {
      parentId: number;
      menuType: MenuType;
      menuName: string;
      routeName: string;
      routePath: string;
      component?: string;
      icon?: string | null;
      iconType?: IconType;
      i18nKey?: string | null;
      order?: number;
      status?: Api.Common.EnableStatus;
      constant?: boolean;
      keepAlive?: boolean;
      hideInMenu?: boolean;
      activeMenu?: string | null;
      multiTab?: boolean;
      fixedIndexInTab?: number | null;
      href?: string | null;
      query?: MenuQueryItem[];
      buttons?: MenuButton[];
    };

    /** role menu auth info */
    type RoleMenuAuth = {
      /** authorized menu id collection */
      menuIds: number[];
      /** home route name of the role */
      home: string;
    };

    /** role menu auth form */
    type RoleMenuAuthForm = {
      roleId: number;
      menuIds: number[];
      home?: string;
    };

    /** role home form */
    type RoleHomeForm = {
      roleId: number;
      home: string;
    };

    /** button auth tree node, the id of the group node is negative */
    type ButtonTree = {
      id: number;
      label: string;
      i18nKey?: string | null;
      code?: string;
      children?: ButtonTree[];
    };

    /** role button auth info */
    type RoleButtonAuth = {
      /** authorized button id collection */
      buttonIds: number[];
    };

    /** role button auth form */
    type RoleButtonAuthForm = {
      roleId: number;
      buttonIds: number[];
    };
  }
}
