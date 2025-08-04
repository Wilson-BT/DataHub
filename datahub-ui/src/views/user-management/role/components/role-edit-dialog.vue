<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑角色' : '添加角色'"
    width="650px"
    destroy-on-close
    :close-on-click-modal="false"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="80px"
      size="default"
    >
      <el-form-item label="角色名称" prop="roleName">
        <el-input v-model.trim="form.roleName" placeholder="请输入角色名称" />
      </el-form-item>
      
      <el-form-item label="角色类型" prop="roleType">
        <el-select 
          v-model="form.roleType" 
          placeholder="请选择角色类型" 
          style="width: 100%"
          :disabled="isEdit"
          @change="handleRoleTypeChange"
        >
          <el-option label="普通角色" value="GENERAL" />
          <el-option label="管理员角色" value="ADMIN" />
        </el-select>
      </el-form-item>
      
        <!-- <el-tab-pane label="路由权限" name="menu"> -->
          <el-tabs v-model="activeTab">
            <el-tab-pane label="路由权限" name="menu">
              <el-form-item>
                <div class="menu-tree-wrapper">
                  <div v-if="isAdminRole" class="admin-role-notice">
                    <el-alert
                      title="管理员角色默认拥有所有路由权限，无需手动选择"
                      type="info"
                      :closable="false"
                      show-icon
                    />
                  </div>
                  <el-tree
                    ref="treeRef"
                    :data="routeMenuTree"
                    :props="defaultProps"
                    show-checkbox
                    node-key="name"
                    :default-checked-keys="checkedRouteKeys"
                    :default-expanded-keys="expandedRouteKeys"
                    :disabled="isAdminRole"
                  />
                </div>
              </el-form-item>
            </el-tab-pane>
          </el-tabs>
        <!-- </el-tab-pane> -->

      <el-form-item label="备注" prop="remark">
        <el-input
          v-model.trim="form.remark"
          type="textarea"
          :rows="3"
          placeholder="请输入角色描述"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="loading">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { addRole, updateRole, getMenuTreeByRoleId, getRoutePermissionsByRoleId, saveRoleRoutePermissions } from '@/service/api/role';
import { createStaticRoutes } from '@/router/routes';
import { useAuthStore } from '@/store/modules/auth';
import { useRouteStore } from '@/store/modules/route';
import { $t } from '@/locales';

defineOptions({
  name: 'RoleEditDialog'
});

// 定义表单数据类型
interface RoleForm {
  id?: number;
  roleName: string;
  remark: string;
  menuIds?: number[];
  routePermissions?: string[];
  roleType: string;
}

// 定义组件属性
const props = defineProps<{
  onSuccess?: () => void;
}>();

// 定义组件事件
const emit = defineEmits(['success']);

// 获取认证和路由相关的store
const authStore = useAuthStore();
const routeStore = useRouteStore();

// 响应式数据
const dialogVisible = ref(false);
const isEdit = ref(false);
const loading = ref(false);
const formRef = ref<FormInstance>();
const treeRef = ref();
const routeMenuTree = ref<any[]>([]);
const checkedKeys = ref<number[]>([]);
const expandedKeys = ref<number[]>([]);
const checkedRouteKeys = ref<string[]>([]);
const expandedRouteKeys = ref<string[]>([]);
const activeTab = ref('menu');
const apiRoutePermissions = ref<string[]>([]);

// 在script部分添加计算属性，判断是否为管理员角色
const isAdminRole = computed(() => {
  return form.roleType === 'ADMIN';
});

// 获取所有认证路由
const allAuthRoutes = computed(() => {
  const { authRoutes: allAuthRoutes } = createStaticRoutes();
  return allAuthRoutes;
});

// 树形控件配置 - 用于API返回的菜单树
const defaultProps = {
  children: 'children',
  label: 'title'
};

// 表单数据
const form = reactive<RoleForm>({
  roleName: '',
  remark: '',
  routePermissions: [],
  roleType: 'NORMAL' // 默认为普通角色
});

// 表单验证规则
const rules = reactive<FormRules>({
  roleName: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  roleType: [
    { required: true, message: '请选择角色类型', trigger: 'change' }
  ],
  remark: [
    { required: true, message: '请输入角色描述', trigger: 'blur' }
  ]
});

// 将认证路由转换为树形菜单结构
const convertAuthRoutesToMenuTree = () => {
  const routes = allAuthRoutes.value;
  const result: any[] = [];
  // 构建一级路由
  for (const route of routes) {
    const node = buildTree(route);
    if (node) {
      result.push(node);
    }
  }

  // 根据order属性对一级路由进行排序
  result.sort((a, b) => a.order - b.order);

  return result;
};
// 递归构建树形结构
const buildTree = (route: any, parentPath = '') => {
    const { name, meta = {}, children = [] } = route;
    const { title, i18nKey, hideInMenu, order = 0 } = meta;

    // 如果设置了hideInMenu，则不显示在菜单中
    if (hideInMenu) return null;

    // 创建当前节点
    const node: any = {
      name,
      title: i18nKey ? $t(i18nKey) : title || name,
      order: order || 0, // 确保有order属性用于排序
      children: []
    };

    // 处理子路由，并根据order排序
    if (children && children.length > 0) {
      const sortedChildren = [...children].sort((a, b) => {
        const orderA = a.meta?.order || 0;
        const orderB = b.meta?.order || 0;
        return orderA - orderB;
      });

      for (const child of sortedChildren) {
        const childNode = buildTree(child, `${parentPath}/${name}`);
        if (childNode) {
          node.children.push(childNode);
        }
      }
    }

    // 如果没有子节点，删除children属性
    if (node.children.length === 0) {
      delete node.children;
    }

    return node;
  };

// 从API返回的数据中提取路由名称
const extractRouteNames = (data: any): string[] => {
  const names: string[] = [];

  const traverse = (items: any[]) => {
    for (const item of items) {
      if (item.childElements && item.childElements.length > 0) {
        traverse(item.childElements);
      } else {
        names.push(item.elementEnName);
      }
    }
  };

  if (Array.isArray(data)) {
    traverse(data);
  }

  return names;
};

// 获取所有路由名称（递归）
const getAllRouteNames = (nodes: any[]): string[] => {
  let names: string[] = [];

  nodes.forEach(node => {
    names.push(node.name);

    if (node.children && node.children.length > 0) {
      names = [...names, ...getAllRouteNames(node.children)];
    }
  });

  return names;
};

// 获取角色的路由权限
const fetchRoutePermissions = async (roleId?: number, isAdminRole?:boolean) => {
  try {
    // 如果当前用户是超级管理员，直接全选
    if (isAdminRole) {
      checkedRouteKeys.value = getAllRouteNames(routeMenuTree.value);
      expandedRouteKeys.value = [...checkedRouteKeys.value];
      return;
    }

    const roleIdToUse = isEdit.value && roleId ? roleId : 0;
    const { data, error } = await getRoutePermissionsByRoleId(roleIdToUse);

    if (data) {
      // 保存API返回的路由权限
      apiRoutePermissions.value = extractRouteNames(data);
      // 否则只选中API返回的路由
      checkedRouteKeys.value = apiRoutePermissions.value;
      // 默认只展示已经选中的叶子节点

      // 展开所有节点
      expandedRouteKeys.value = [...checkedRouteKeys.value];

      console.log('API返回的路由权限:', apiRoutePermissions.value);
      console.log('选中的路由键:', checkedRouteKeys.value);
    }
  } catch (error) {
    console.error('获取路由权限失败:', error);
  }
};

// 重置表单
const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields();
  }
  Object.assign(form, {
    roleName: '',
    remark: '',
    routePermissions: [],
    roleType: 'GENERAL' // 重置为普通角色
  });
  checkedKeys.value = [];
  expandedKeys.value = [];
  checkedRouteKeys.value = [];
  expandedRouteKeys.value = [];
  apiRoutePermissions.value = [];
  activeTab.value = 'menu';
};

// 获取选中的路由权限
const getCheckedRoutePermissions = () => {
  if (!treeRef.value) return [];

  // 获取选中的路由名称
  const checkedRouteNames = treeRef.value.getCheckedKeys();
  const halfCheckedRouteNames = treeRef.value.getHalfCheckedKeys();

  // 将选中和半选中的路由转换为权限列表
  return [...checkedRouteNames, ...halfCheckedRouteNames];
};

// 添加角色类型变更处理函数
const handleRoleTypeChange = (value: string) => {
  if (value === 'ADMIN') {
    // 如果选择了管理员角色，则全选所有路由
    checkedRouteKeys.value = getAllRouteNames(routeMenuTree.value);
    expandedRouteKeys.value = [...checkedRouteKeys.value];
  } else {
    // 如果选择了普通角色，则清空选中的路由
    checkedRouteKeys.value = [];
    expandedRouteKeys.value = [];
  }
};

// 打开弹窗
const open = async (row?: any) => {
  dialogVisible.value = true;
  resetForm();

  // 生成路由菜单树
  routeMenuTree.value = convertAuthRoutesToMenuTree();

  if (row) {
    isEdit.value = true;
    // 编辑模式，填充表单
    Object.assign(form, {
      id: row.id,
      roleName: row.roleName,
      remark: row.remark,
      roleType: row.roleType || 'GENERAL' // 如果没有roleType，默认为NORMAL
    });

    // 判断是否为管理员角色
    const isAdminRole = row.roleType === 'ADMIN';

    if (isAdminRole) {
      // 如果是管理员角色，直接全选所有路由权限，不需要请求API
      checkedRouteKeys.value = getAllRouteNames(routeMenuTree.value);
      expandedRouteKeys.value = [...checkedRouteKeys.value];
    } else {
      // 非管理员角色，获取该角色对应的路由权限
      await fetchRoutePermissions(row.id, isAdminRole);
      console.log('checkedRouteKeys', checkedRouteKeys.value);
    }
  } else {
    isEdit.value = false;
    // 添加模式，获取所有路由权限
    await fetchRoutePermissions();
  }
};

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (!valid) return;
    loading.value = true;
    try {
      // 获取选中的路由权限
      let routePermissions;
      
      // 如果是管理员角色，则使用所有路由权限
      if (isAdminRole.value) {
        routePermissions = getAllRouteNames(routeMenuTree.value);
      } else {
        routePermissions = getCheckedRoutePermissions();
      }
      
      // 构建提交的数据
      const submitData = {
        ...form,
        moduleNameArray: routePermissions
      };
      console.log('提交数据:', submitData);
      const api = isEdit.value ? updateRole : addRole;
      const { data, error } = await api(submitData);
      if (!error) {
        window.$message?.success(isEdit.value ? '更新成功' : '添加成功');
        dialogVisible.value = false;
        if (props.onSuccess) {
          props.onSuccess();
        }
        emit('success');
      }
    } catch (error) {
      window.$message?.error(isEdit.value ? '更新失败' : '添加失败');
    } finally {
      loading.value = false;
    }
  });
};

// 暴露方法给父组件
defineExpose({
  open
});
</script>

<style scoped>
.el-dialog :deep(.el-dialog__body) {
  padding-top: 10px;
  padding-bottom: 0;
}

.menu-tree-wrapper,
.route-tree-wrapper {
  width: 100%;
  min-width: 360px;
  box-sizing: border-box;
  max-height: 300px;
  overflow: auto;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 10px 8px;
  background: #fff;
}
</style>
