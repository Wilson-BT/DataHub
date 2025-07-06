<template>
  <div class="personal-center-container no-background-container auto-height-container">
    <el-row :gutter="20">
      <el-col :lg="20" :md="12" :sm="24" :xl="16" :xs="24">
        <vab-card class="auto-height-card">
          <el-tabs v-model="activeName">
            <el-tab-pane label="基本信息" name="first">
              <el-col :lg="12" :md="16" :sm="24" :xl="12" :xs="24">
                <el-form label-position="top" :model="form" @submit.prevent>
                  <el-form-item label="用户编码">
                    <el-input v-model="form.userCode" clearable :disabled="true" />
                  </el-form-item>
                  <el-form-item label="姓名">
                    <el-input v-model="form.userName" clearable />
                  </el-form-item>
                  <el-form-item label="密码">
                    <el-input v-model="form.password" clearable type="password" />
                  </el-form-item>
                  <el-form-item label="邮箱">
                    <el-input v-model="form.email" clearable />
                  </el-form-item>
                  <el-form-item label="手机号">
                    <el-input v-model="form.phone" clearable />
                  </el-form-item>
                  <el-form-item label="角色">
                    <el-input v-model="form.roleName" clearable :disabled="true" />
                  </el-form-item>
                  <el-form-item>
                    <el-button native-type="submit" type="primary" @click="onSubmit">保存</el-button>
                  </el-form-item>
                </el-form>
              </el-col>
            </el-tab-pane>
          </el-tabs>
        </vab-card>
      </el-col>
    </el-row>
  </div>
</template>

<script lang="ts" setup>
import { useUserStore } from '/@/store/modules/user'
import { doEdit, userDetail } from '/@/api/userManagement'

defineOptions({
  name: 'PersonalCenter',
})

const userStore = useUserStore()
const { avatar } = storeToRefs(userStore)

const _description = decodeURI(
  '\u5bcc\u5728\u672f\u6570\uff0c\u4e0d\u5728\u52b3\u8eab\uff1b\u5229\u5728\u52bf\u5c45\uff0c\u4e0d\u5728\u529b\u8015\u3002'
)
onBeforeMount(() => {
  getUserInfo()
})
const activeName = ref<string>('first')

const form = reactive<any>({
  userCode: '',
  userName: '',
  password: '',
  email: '',
  phone: '',
  roleName: '',
})
const onSubmit = () => {
  save()
}

const save = async () => {
  const { msg }: any = await doEdit(form)
  await $baseMessage(msg, 'success', 'hey')
  await getUserInfo()
}

const getUserInfo = async () => {
  const { data }: any = await userDetail()
  Object.assign(form, data)
}
</script>

<style lang="scss" scoped>
.personal-center-container {
  .user-info {
    padding: var(--el-padding);
    text-align: center;

    :deep() {
      .el-avatar {
        img {
          padding: var(--el-padding);
          cursor: pointer;
        }
      }
    }

    &-full-name {
      margin-top: 15px;
      font-size: 24px;
      font-weight: 500;
      color: var(--el-color-grey);
    }

    &-description {
      margin-top: 8px;
    }

    &-follow {
      margin-top: 15px;
    }

    &-list {
      margin-top: 18px;
      line-height: 30px;
      text-align: left;
      list-style: none;

      h5 {
        margin: -20px 0 5px;
      }
    }
  }

  .item {
    display: flex;

    i {
      font-size: 40px;
    }

    &-content {
      box-sizing: border-box;
      flex: 1;
      margin-left: var(--el-margin);

      &-second {
        margin-top: 8px;
      }
    }
  }
}
</style>
