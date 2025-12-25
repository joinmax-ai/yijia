import request from '../utils/request';

// ================= Types =================
export interface SysConfig {
    id: number;
    configName: string;
    configKey: string;
    configValue: string;
    configType: number;
    remark?: string;
    createTime?: string;
}

export interface SysUser {
    id: number;
    username: string;
    nickname: string;
    email?: string;
    phone?: string;
    avatar?: string;
    status: number;
    createTime?: string;
}

export interface SysRole {
    id: number;
    roleName: string;
    roleKey: string;
    sort: number;
    status: number;
    remark?: string;
    createTime?: string;
}

export interface SysMenu {
    id: number;
    parentId: number;
    menuName: string;
    menuType: string; // M, C, F
    path?: string;
    component?: string;
    perms?: string;
    icon?: string;
    sort: number;
    status: number;
    children?: SysMenu[];
}

export interface SysDictType {
    id: number;
    dictName: string;
    dictType: string;
    status: number;
    remark?: string;
}

export interface SysDictData {
    id: number;
    dictType: string;
    dictLabel: string;
    dictValue: string;
    sort: number;
    status: number;
    isDefault?: number;
    remark?: string;
}

export interface SysNotice {
    id: number;
    noticeTitle: string;
    noticeType: number;
    noticeContent: string;
    status: number;
    createTime?: string;
}

// ================= API Endpoints =================
// ================= API Endpoints =================
const CONFIG_API = '/api/admin/config';
const USER_API = '/api/admin/user';
const ROLE_API = '/api/admin/role';
const MENU_API = '/api/admin/menu';
const DICT_TYPE_API = '/api/admin/dict/type';
const DICT_DATA_API = '/api/admin/dict/data';
const NOTICE_API = '/api/admin/notice';

// ================= Config =================
export const getConfigList = async (params?: Record<string, any>) => {
    const response = await request.get(`${CONFIG_API}/list`, { params });
    return response as any;
};

export const addConfig = async (data: Partial<SysConfig>) => {
    const response = await request.post(CONFIG_API, data);
    return response as any;
};

export const updateConfig = async (data: Partial<SysConfig>) => {
    const response = await request.put(CONFIG_API, data);
    return response as any;
};

export const deleteConfig = async (id: number) => {
    const response = await request.delete(`${CONFIG_API}/${id}`);
    return response as any;
};

// 根据配置Key获取配置值
export const getConfigByKey = async (configKey: string) => {
    const response = await request.get(`${CONFIG_API}/key/${configKey}`);
    return response as any;
};

// 根据配置Key更新配置值
export const updateConfigByKey = async (configKey: string, configValue: string) => {
    const response = await request.put(`${CONFIG_API}/key/${configKey}`, { configValue });
    return response as any;
};

// ================= User =================
export const getUserList = async (params?: Record<string, any>) => {
    const response = await request.get(`${USER_API}/list`, { params });
    return response as any;
};

export const addUser = async (data: Partial<SysUser>) => {
    const response = await request.post(USER_API, data);
    return response as any;
};

export const updateUser = async (data: Partial<SysUser>) => {
    const response = await request.put(USER_API, data);
    return response as any;
};

export const deleteUser = async (id: number) => {
    const response = await request.delete(`${USER_API}/${id}`);
    return response as any;
};

export const assignRoles = async (userId: number, roleIds: number[]) => {
    const response = await request.post(`${USER_API}/${userId}/roles`, roleIds);
    return response as any;
};

export const getUserRoleIds = async (userId: number) => {
    const response = await request.get(`${USER_API}/${userId}/roles`);
    return response as any;
};

export const resetUserPassword = async (userId: number, password: string) => {
    const response = await request.put(`${USER_API}/${userId}/password`, password, {
        headers: {
            'Content-Type': 'application/json' // Ensure it's sent as a string body, or check request util
        }
    }); 
    return response as any;
};

// ================= Role =================
export const getRoleList = async (params?: Record<string, any>) => {
    const response = await request.get(`${ROLE_API}/list`, { params });
    return response as any;
};

export const getAllRoles = async () => {
    const response = await request.get(`${ROLE_API}/all`);
    return response as any;
};

export const addRole = async (data: Partial<SysRole>) => {
    const response = await request.post(ROLE_API, data);
    return response as any;
};

export const updateRole = async (data: Partial<SysRole>) => {
    const response = await request.put(ROLE_API, data);
    return response as any;
};

export const deleteRole = async (id: number) => {
    const response = await request.delete(`${ROLE_API}/${id}`);
    return response as any;
};

export const assignMenus = async (roleId: number, menuIds: number[]) => {
    const response = await request.post(`${ROLE_API}/${roleId}/menus`, menuIds);
    return response as any;
};

export const getRoleMenuIds = async (roleId: number) => {
    const response = await request.get(`${ROLE_API}/${roleId}/menus`);
    return response as any;
};

// ================= Menu =================
export const getMenuTree = async () => {
    const response = await request.get(`${MENU_API}/tree`);
    return response as any;
};

export const addMenu = async (data: Partial<SysMenu>) => {
    const response = await request.post(MENU_API, data);
    return response as any;
};

export const updateMenu = async (data: Partial<SysMenu>) => {
    const response = await request.put(MENU_API, data);
    return response as any;
};

export const deleteMenu = async (id: number) => {
    const response = await request.delete(`${MENU_API}/${id}`);
    return response as any;
};

// ================= Dict =================
export const getDictTypeList = async (params?: Record<string, any>) => {
    const response = await request.get(`${DICT_TYPE_API}/list`, { params });
    return response as any;
};

export const addDictType = async (data: Partial<SysDictType>) => {
    const response = await request.post(DICT_TYPE_API, data);
    return response as any;
};

export const updateDictType = async (data: Partial<SysDictType>) => {
    const response = await request.put(DICT_TYPE_API, data);
    return response as any;
};

export const deleteDictType = async (id: number) => {
    const response = await request.delete(`${DICT_TYPE_API}/${id}`);
    return response as any;
};

export const getDictDataList = async (params: { dictType: string }) => {
    const response = await request.get(`${DICT_DATA_API}/list`, { params });
    return response as any;
};

export const addDictData = async (data: Partial<SysDictData>) => {
    const response = await request.post(DICT_DATA_API, data);
    return response as any;
};

export const updateDictData = async (data: Partial<SysDictData>) => {
    const response = await request.put(DICT_DATA_API, data);
    return response as any;
};

export const deleteDictData = async (id: number) => {
    const response = await request.delete(`${DICT_DATA_API}/${id}`);
    return response as any;
};

// ================= Notice =================
export const getNoticeList = async (params?: Record<string, any>) => {
    const response = await request.get(`${NOTICE_API}/list`, { params });
    return response as any;
};

export const addNotice = async (data: Partial<SysNotice>) => {
    const response = await request.post(NOTICE_API, data);
    return response as any;
};

export const updateNotice = async (data: Partial<SysNotice>) => {
    const response = await request.put(NOTICE_API, data);
    return response as any;
};

export const deleteNotice = async (id: number) => {
    const response = await request.delete(`${NOTICE_API}/${id}`);
    return response as any;
};
