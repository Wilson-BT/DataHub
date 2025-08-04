import { request } from '../request'
import {CONTENT_TYPE} from "@/constants/http";

/**
 * 获取角色列表
 * @param params 查询参数
 */
export function getRoleList(params?: any) {
  return request({
    url: '/role/list',
    method: 'get',
    params,
  })
}

/**
 * 获取角色名称列表
 * @param params 查询参数
 */
export function getRoleNameList(params?: any) {
  return request({
    url: '/role/name/list',
    method: 'get',
    params,
  })
}

// /**
//  * 获取菜单树
//  * @param params 查询参数
//  */
// export function getMenuTree(params?: any) {
//   return request({
//     url: '/access/user_route/list',
//     method: 'get',
//     params,
//   })
// }

/**
 * 根据角色ID获取菜单树
 * @param roleId 角色ID
 */
export function getMenuTreeByRoleId(roleId: number) {
  return request({
    url: '/access/role_route/list',
    method: 'get',
    params: { roleId },
  })
}

/**
 * 根据角色ID获取路由权限
 * @param roleId 角色ID
 */
export function getRoutePermissionsByRoleId(roleId: number) {
  return request<Api.Route.RoleRoutePermissionResponse>({
    url: '/access/role_route/list',
    method: 'get',
    params: { roleId },
  })
}

/**
 * 保存角色路由权限
 * @param data 权限数据
 */
export function saveRoleRoutePermissions(data: {
  roleId: number;
  permissions: Array<{
    routeName: string;
    hasPermission: boolean;
  }>;
}) {
  return request({
    url: '/access/role_route/save',
    method: 'post',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data,
  })
}

/**
 * 更新角色
 * @param data 角色信息
 */
export function updateRole(data: any) {
  return request({
    url: '/role/update',
    method: 'post',
    headers: {
      'Content-Type': CONTENT_TYPE.JSON_UTF8,
    },
    data,
  })
}

/**
 * 添加角色
 * @param data 角色信息
 */
export function addRole(data: any) {
  return request({
    url: '/role/add',
    method: 'post',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data,
  })
}

/**
 * 删除角色
 * @param data 角色ID
 */
export function deleteRole(data: any) {
  return request({
    url: '/role/delete',
    method: 'post',
    data,
  })
}
