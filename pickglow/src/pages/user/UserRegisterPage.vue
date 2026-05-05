<template>
  <div id="userRegisterPage">
    <div class="register-container">
      <div class="register-header">
        <h2 class="title">AI云图库 - 用户注册</h2>
      </div>
      <a-form
        class="register-form"
        label-align="left"
        :model="formState"
        name="basic"
        autocomplete="off"
        @finish="handleSubmit"
      >
        <a-form-item
          name="userEmail"
          :rules="[
            { required: true, message: '请输入邮箱地址' },
            { type: 'email', message: '请输入有效的邮箱地址' },
          ]"
        >
          <a-input
            v-model:value="formState.userEmail"
            placeholder="邮箱地址"
            class="register-input"
          >
            <template #prefix>
              <MailOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>
        <a-form-item name="codeValue" :rules="[{ required: true, message: '请输入验证码' }]">
          <a-input-group compact class="code-input-group">
            <a-input
              v-model:value="formState.codeValue"
              placeholder="验证码"
              class="register-input code-input"
            >
              <template #prefix>
                <SafetyOutlined style="color: rgba(0, 0, 0, 0.25)" />
              </template>
            </a-input>
            <a-button
              type="primary"
              :disabled="countdown > 0"
              class="code-btn"
              :load="sending"
              @click="handleSendCode"
            >
              {{ countdown > 0 ? `${countdown}秒后重试` : '获取验证码' }}
            </a-button>
          </a-input-group>
        </a-form-item>
        <div class="register-footer">
          <a-button type="primary" html-type="submit" class="register-btn" :loading="registering">
            注册
          </a-button>
          <div class="register-actions">
            <router-link to="/user/login" class="login-link">已有账号？去登录</router-link>
          </div>
        </div>
      </a-form>
    </div>
  </div>
</template>
<script lang="ts" setup>
import { reactive, ref, onUnmounted } from 'vue'
import { sendEmailCodeUsingPost, userRegisterUsingPost } from '@/api/yonghumokuai.ts'
import { useLoginUserStore } from '@/stores/useLoginUserStore.ts'
import { message } from 'ant-design-vue'
import { MailOutlined, SafetyOutlined } from '@ant-design/icons-vue'
import router from '@/router' // 用于接受表单输入的值
const sending = ref(false)
const countdown = ref(0)
let timer: number | null = null
// 用于接受表单输入的值
const formState = reactive<API.UserRegisterRequest>({
  userEmail: '',
  codeKey: '',
  codeValue: '',
})

const loginUserStore = useLoginUserStore()
const registering = ref(false)
/**
 * 提交表单
 * @param values 表单数据
 */
const handleSubmit = async () => {
  registering.value = true
  const res = await userRegisterUsingPost(formState)
  // 注册成功, 跳转到登录页面
  if (res.data.code === 0 && res.data.data) {
    message.success('注册成功')
    router.push({
      path: '/user/login',
      replace: true,
    })
  } else {
    message.error('注册失败，' + res.data.msg)
  }
  registering.value = false
}

const handleSendCode = async () => {
  if (!formState.userEmail) {
    message.error('请输入邮箱地址')
    return
  }
  if (countdown.value > 0) return
  sending.value = true
  try {
    const res = await sendEmailCodeUsingPost({
      userEmail: formState.userEmail,
    })
    if (res.data.code === 0 && res.data.data) {
      message.success('验证码发送成功')
      formState.codeKey = res.data.data
      startCountdown()
    } else {
      message.error('验证码发送失败，' + res.data.msg)
    }
  } finally {
    sending.value = false
  }
}
const startCountdown = () => {
  countdown.value = 60
  timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer!)
      timer = null
    }
  }, 1000)
}
onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
#userRegisterPage {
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

.register-container {
  width: 100%;
  max-width: 420px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  padding: 40px;
  animation: fadeIn 0.5s ease;
}

.register-header {
  text-align: center;
  margin-bottom: 24px;
}

.title {
  font-size: 24px;
  font-weight: 600;
  color: #1890ff;
  margin-bottom: 8px;
}

.register-form {
  margin-top: 24px;
}

.register-input {
  height: 44px;
  border-radius: 6px;
}

.register-input :deep(.ant-input-prefix) {
  margin-right: 8px;
}

.code-input-group {
  display: flex;
}

.code-input {
  flex: 1;
  min-width: 0;
}

.code-btn {
  height: 44px;
  margin-left: 8px;
  border-radius: 6px;
}

.register-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 6px;
  margin-top: 8px;
}

.register-footer {
  margin-top: 24px;
}

.register-actions {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

.login-link {
  color: #1890ff;
  font-size: 14px;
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
  .register-container {
    padding: 30px 20px;
  }

  .code-input-group {
    flex-direction: column;
  }

  .code-btn {
    margin-left: 0;
    margin-top: 8px;
    width: 100%;
  }
}
</style>
