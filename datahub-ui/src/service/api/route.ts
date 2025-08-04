import { request } from '../request';

/** get constant routes */
export function fetchGetConstantRoutes() {
  return request<Api.Route.MenuRoute[]>({ url: '/route/getConstantRoutes' });
}

/** get user routes */
export function fetchGetUserRoutes() {
  return request<Api.Route.UserRoute>({ url: '/route/getUserRoutes' });
}

/**
 * whether the route is exist
 *
 * @param routeName route name
 */
export function fetchIsRouteExist(routeName: string) {
  return request<boolean>({ url: '/route/isRouteExist', params: { routeName } });
}

/**
 * 获取用户路由权限列表
 * 
 * 根据用户ID获取其有权访问的路由列表
 * 用于动态生成菜单和权限控制
 */
export function fetchUserRoutePermissions() {
  return request<Api.Route.UserRoutePermissionResponse>({ url: '/access/user_route/list' });
}
