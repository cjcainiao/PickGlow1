<template>
  <div id="userLoginPage">
    <div class="login-container">
      <div class="login-header">
        <h2 class="title">AI云图库</h2>
      </div>

      <a-form
        :model="formState"
        name="basic"
        autocomplete="off"
        @finish="handleSubmit"
        class="login-form"
      >
        <a-form-item name="userAccount" :rules="[{ required: true, message: '请输入邮箱/账号' }]">
          <a-input
            v-model:value="formState.userAccount"
            placeholder="邮箱/账号"
            class="login-input"
          >
            <template #prefix>
              <UserOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <a-form-item
          name="userPassword"
          :rules="[
            { required: true, message: '请输入密码' },
            { min: 8, message: '密码长度不能小于 8 位' },
          ]"
        >
          <a-input-password
            v-model:value="formState.userPassword"
            placeholder="密码"
            class="login-input"
          >
            <template #prefix>
              <LockOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input-password>
        </a-form-item>
        <a-form-item name="captchaCode" :rules="[{ required: true, message: '请输入验证码' }]">
          <a-input
            v-model:value="formState.captchaCode"
            placeholder="验证码"
            class="login-input captcha-input"
          >
            <template #prefix>
              <SafetyOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
            <template #suffix>
              <a-image
                :width="100"
                :src="captchaImage"
                :preview="false"
                @click="captcha"
                class="captcha-image"
              />
            </template>
          </a-input>
        </a-form-item>

        <div class="login-footer">
          <a-button type="primary" html-type="submit" class="login-btn" :loading="loading">
            登录
          </a-button>
          <div class="login-actions">
            <RouterLink to="/user/register">没有账号？立即注册</RouterLink>
            <a class="forget-link" @click="message.warning('请联系管理员重置密码')"> 忘记密码？ </a>
          </div>
        </div>
      </a-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useLoginUserStore } from '@/stores/useLoginUserStore.ts'
import { captchaUsingGet, userLoginUsingPost } from '@/api/yonghumokuai.ts'
import { message } from 'ant-design-vue'
import { UserOutlined, LockOutlined, SafetyOutlined } from '@ant-design/icons-vue'
const captchaImage = ref<string>()

const captcha = async () => {
  const res = await captchaUsingGet()
  if (res.data.code === 0 && res.data.data) {
    formState.captchaKey = res.data.data.captchaKey
    captchaImage.value = res.data.data.captchaImage
  } else {
    message.error('加载验证码失败，' + res.data.msg)
  }
}
onMounted(() => {
  captcha()
})
// 用于接收表单数据
const formState = reactive<API.UserLoginRequest>({
  userAccount: '',
  userPassword: '',
  captchaKey: '',
  captchaCode: '',
})

const router = useRouter()
const loginUserStore = useLoginUserStore()
const loading = ref(false)

/**
 * 提交表单
 * @param values 表单数据
 */
const handleSubmit = async () => {
  loading.value = true
  const res = await userLoginUsingPost(formState)
  // 登录成功, 把登录态保存到全局状态中
  if (res.data.code === 0 && res.data.data) {
    await loginUserStore.setLoginUser(res.data.data)
    message.success('登录成功')
    router.push({
      path: '/',
      replace: true,
    })
  } else {
    message.error('登录失败，' + res.data.msg)
  }
  loading.value = false
}
</script>

<style scoped>
#userLoginPage {
  display: flex;
  justify-content: center;
  align-items: center;
  position: fixed; /* 使用fixed定位确保不产生滚动 */
  top: 0;
  left: 0;
  right: 0;
  bottom: 0; /* 撑满整个视口 */
  background: url(../../assets/login.png) no-repeat;
  padding: 20px;
  box-sizing: border-box;
  overflow: hidden; /* 确保不会出现滚动条 */
}

.login-container {
  width: 100%;
  max-width: 420px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  padding: 40px;
  animation: fadeIn 0.5s ease;
}

.login-header {
  text-align: center;
  margin-bottom: 24px;
}

.title {
  font-size: 24px;
  font-weight: 600;
  color: #1890ff;
  margin-bottom: 8px;
}

.login-form {
  margin-top: 24px;
}

.login-input {
  height: 44px;
  border-radius: 6px;
}

.login-input :deep(.ant-input-prefix) {
  margin-right: 8px;
}

.captcha-input :deep(.ant-input-suffix) {
  display: flex;
  align-items: center;
}

.captcha-image {
  cursor: pointer;
  border-radius: 4px;
  border: 1px solid #eee;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 6px;
  margin-top: 8px;
}

.login-footer {
  margin-top: 24px;
}

.login-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
}

.register-link {
  color: #1890ff;
  font-size: 14px;
}

.forget-link {
  color: #666;
  font-size: 14px;
}

.forget-link:hover {
  color: #1890ff;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 480px) {
  .login-container {
    padding: 30px 20px;
  }
}
</style>
