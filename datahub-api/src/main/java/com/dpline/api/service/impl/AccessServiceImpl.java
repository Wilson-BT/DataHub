package com.dpline.api.service.impl;

import com.dpline.api.config.Result;
import com.dpline.api.enums.StatusEnum;
import com.dpline.api.interceptor.ContextUtils;
import com.dpline.api.service.AccessService;
import com.dpline.common.utils.Asserts;
import com.dpline.dao.Dto.AccessRouterTree;
import com.dpline.dao.Dto.RoleAccess;
import com.dpline.dao.entity.Module;
import com.dpline.dao.entity.User;
import com.dpline.dao.mapper.ModuleMapper;
import com.dpline.dao.mapper.RoleMapper;
import com.dpline.dao.mapper.RoleModuleRelationsMapper;
import com.dpline.dao.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

@Service
public class AccessServiceImpl implements AccessService {

    @Autowired
    UserMapper userMapper;

    @Autowired
    ModuleMapper moduleAccessMapper;

    @Autowired
    RoleMapper roleMapper;

    @Autowired
    RoleModuleRelationsMapper roleModuleRelationsMapper;

    @Override
    public Result<Object> getAccessList() {
        Optional<User> user = ContextUtils.getUser();
        if(!user.isPresent()){
            return Result.error(StatusEnum.USER_NOT_AUTHORIZED);
        }
        // 根据userId，找到角色，并根据角色，找到所有的模块
        List<Module> modules = moduleAccessMapper.selectAllAccessModule(user.get().getId());
        // 将模块列表，组装成树形结构
        LinkedList<AccessRouterTree> rootTreeList = new LinkedList<>();
        HashMap<Long, List<AccessRouterTree>> moduleHashMap = new HashMap<>();
        // 首先查找到根节点
        modules.forEach(module -> {
            AccessRouterTree routerTree = new AccessRouterTree();
            routerTree.setElementId(module.getId());
            routerTree.setLeafType(1);
            routerTree.setChildElements(new LinkedList<>());
            routerTree.setElementCnPath(module.getChineseName());
            routerTree.setElementEnName(module.getEnglishName());
            if(Asserts.isNull(module.getParentId())){
                rootTreeList.add(routerTree);
            } else {
                List<AccessRouterTree> moduleList;
                // 形成一个map, id 为 parentId
                if (moduleHashMap.containsKey(module.getParentId())){
                    moduleList = moduleHashMap.get(module.getParentId());
                    moduleList.add(routerTree);
                } else {
                    moduleList = new ArrayList<>();
                    moduleList.add(routerTree);
                    moduleHashMap.put(module.getParentId(), moduleList);
                }
            }
        });
        for (AccessRouterTree rootTree : rootTreeList){
            buildTree(rootTree, moduleHashMap);
        }
//        add404RouterPattern(rootTreeList);
        return Result.success(rootTreeList);
    }

    @Override
    public Result<Object> grantModuleAccess(RoleAccess roleAccess) {
        // TODO
        return null;
    }

    @Override
    public Result<Object> getAccessListByRoleId(Long roleId) {
        Optional<User> user = ContextUtils.getUser();
        if(!user.isPresent() || user.get().getRoleId() != 1){
            return Result.error(StatusEnum.USER_NOT_AUTHORIZED);
        }
        // 根据userId，找到角色，并根据角色，找到所有的模块
        List<Module> modules = moduleAccessMapper.selectAllAccessModuleByRoleId(roleId);
// 将模块列表，组装成树形结构
        LinkedList<AccessRouterTree> rootTreeList = new LinkedList<>();
        HashMap<Long, List<AccessRouterTree>> moduleHashMap = new HashMap<>();
        // 首先查找到根节点
        modules.forEach(module -> {
            AccessRouterTree routerTree = new AccessRouterTree();
            routerTree.setElementId(module.getId());
            routerTree.setLeafType(1);
            routerTree.setChildElements(new LinkedList<>());
            routerTree.setElementCnPath(module.getChineseName());
            routerTree.setElementEnName(module.getEnglishName());
            if(Asserts.isNull(module.getParentId())){
                rootTreeList.add(routerTree);
            } else {
                List<AccessRouterTree> moduleList;
                // 形成一个map, id 为 parentId
                if (moduleHashMap.containsKey(module.getParentId())){
                    moduleList = moduleHashMap.get(module.getParentId());
                    moduleList.add(routerTree);
                } else {
                    moduleList = new ArrayList<>();
                    moduleList.add(routerTree);
                    moduleHashMap.put(module.getParentId(), moduleList);
                }
            }
        });
        for (AccessRouterTree rootTree : rootTreeList){
            buildTree(rootTree, moduleHashMap);
        }
//        add404RouterPattern(rootTreeList);
        return Result.success(rootTreeList);
    }

    private void add404RouterPattern(LinkedList<AccessRouterTree> rootTreeList) {
        AccessRouterTree accessRouterTree = new AccessRouterTree();
        accessRouterTree.setElementId(404L);
        accessRouterTree.setElementEnName("NotFound");
        accessRouterTree.setElementCnPath("页面找不到了");
        accessRouterTree.setLeafType(0);
        rootTreeList.add(accessRouterTree);
    }

    /**
     *
     * build access tree
     * @param moduleHashMap
     */
    private void buildTree(AccessRouterTree rootTree, HashMap<Long, List<AccessRouterTree>> moduleHashMap) {
        // 叶子节点为0，非叶子节点为1,下面没有了子菜单
        if (!moduleHashMap.containsKey(rootTree.getElementId())){
            rootTree.setLeafType(0);
            return;
        }
        rootTree.setChildElements(moduleHashMap.get(rootTree.getElementId()));
        for (AccessRouterTree childTree : rootTree.getChildElements()){
            // 然后继续递归那个list
            buildTree(childTree, moduleHashMap);
        }
    }

}
