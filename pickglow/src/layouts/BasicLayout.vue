<template>
  <div id="basicLayout">
    <a-layout style="min-height: 100vh">
      <a-layout-header class="header"><GlobalHeader /></a-layout-header>
      <a-layout>
        <GlobalSider />
        <a-layout-content class="content">
          <router-view />
        </a-layout-content>
      </a-layout>
      <!-- 底部 -->
      <a-layout-footer class="footer" :style="{ left: contentMarginLeft + 'px' }">
        <div class="footer-content">
          <div class="footer-links">
            <a href="https://beian.miit.gov.cn/" target="_blank" class="footer-link">
              <span class="icon"><CopyrightOutlined /></span>
              豫ICP备XXXXXX
            </a>
            <span class="footer-divider">•</span>
            <span class="footer-text">
              <span class="icon"><CalendarOutlined /></span>
              {{ year }}
            </span>
            <span class="footer-divider">•</span>
            <a
              href="https://github.com/cjcainiao"
              target="_blank"
              class="footer-link"
            >
              <span class="icon"><UserOutlined /></span>
              cicainiao
            </a>
          </div>
          <div class="footer-social">
            <a-tooltip placement="top">
              <template #title>个人主页</template>
              <a
                href="https://github.com/cjcainiao"
                class="social-icon"
                target="_blank"
              >
                <HomeOutlined />
              </a>
            </a-tooltip>
          </div>
        </div>
      </a-layout-footer>
    </a-layout>
  </div>
</template>

<script setup lang="ts">
import GlobalHeader from '@/components/GlobalHeader.vue'
import GlobalSider from '@/components/GlobalSider.vue'
import Icon, {
  RocketOutlined,
  DownOutlined,
  GithubOutlined,
  CopyrightOutlined,
  CalendarOutlined,
  UserOutlined,
  HomeOutlined,
} from '@ant-design/icons-vue'
import { ref, onMounted, watch } from 'vue'
import { useLoginUserStore } from '@/stores/useLoginUserStore'
import { Components } from 'ant-design-vue/es/date-picker/generatePicker'

const year = ref(new Date().getFullYear());

// 登录用户信息
const loginUserStore = useLoginUserStore()
// 默认左侧菜单宽度
const contentMarginLeft = ref(0)
// 获取左侧菜单的宽度
const siderRef = ref<HTMLElement | null>(null)

// 处理左侧菜单折叠/展开事件
const handleCollapse = (collapsed: boolean) => {
  if (collapsed) {
    contentMarginLeft.value = 80 // 折叠时的宽度（根据实际情况调整）
  } else {
    contentMarginLeft.value = 150 // 展开时的宽度
  }
}
// 监听窗口大小变化
onMounted(() => {
  if (siderRef.value) {
    contentMarginLeft.value = siderRef.value.$el.offsetWidth // 初始化宽度
  }
  window.addEventListener('resize', () => {
    if (siderRef.value) {
      contentMarginLeft.value = siderRef.value.$el.offsetWidth
    }
  })
})
// 监听登录状态, 实现左侧菜单的动态变化
watch(
  () => loginUserStore.loginUser.id,
  (newVal) => {
    if (!newVal) {
      contentMarginLeft.value = 0 // 退出登录后边距归零
    } else {
      // 登录后重新获取侧边栏宽度
      if (siderRef.value) {
        contentMarginLeft.value = siderRef.value.$el.offsetWidth
      }
    }
  },
)
</script>

<style scoped>
#basicLayout .header {
  padding-inline: 20px;
  background: white;
  color: unset;
  margin-bottom: 1px;
}

#basicLayout .sider {
  background: white;
  border-right: 0.5px solid #eee;
  padding-top: 20px;
}

#basicLayout :deep(.ant-menu-root) {
  border-bottom: none !important;
  border-inline-end: none !important;
}

#basicLayout .content {
  padding: 28px;
  background: #ffffff;
  margin-bottom: 28px;
}

/* 底部样式 - 精致现代风格 */
.footer {
  background: rgba(255, 255, 255, 0.9); /* 半透明背景 */
  backdrop-filter: blur(5px); /* 毛玻璃效果 */
  color: #666;
  border-top: 1px solid rgba(0, 0, 0, 0.05);
  padding: 12px 24px;
  position: fixed;
  bottom: 0;
  right: 0;
  left: 0;
  z-index: 999;
  transition: all 0.3s ease;
  box-shadow: 0 -1px 6px rgba(0, 0, 0, 0.03);
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
}

.footer-links {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.footer-link,
.footer-text {
  display: inline-flex;
  align-items: center;
  font-size: 12px;
  color: #666;
  transition: all 0.3s;
}

.footer-link:hover {
  color: #1890ff;
  transform: translateY(-1px);
}

.icon {
  margin-right: 4px;
  font-size: 11px;
  opacity: 0.7;
}

.footer-divider {
  color: #d9d9d9;
  font-size: 10px;
  opacity: 0.5;
}

.footer-social {
  display: flex;
  gap: 12px;
}

.social-icon {
  color: #666;
  font-size: 14px;
  transition: all 0.3s;
  padding: 4px;
  border-radius: 4px;
}

.social-icon:hover {
  color: #1890ff;
  background: rgba(24, 144, 255, 0.1);
  transform: translateY(-2px);
}

/* 登录/注册页特定样式 */
.login-page .footer,
.register-page .footer {
  background: transparent;
  border-top: none;
  box-shadow: none;
}

.login-page .footer-link,
.login-page .footer-text,
.register-page .footer-link,
.register-page .footer-text {
  color: rgba(255, 255, 255, 0.8);
}

.login-page .footer-link:hover,
.register-page .footer-link:hover {
  color: #fff;
}

.login-page .social-icon,
.register-page .social-icon {
  color: rgba(255, 255, 255, 0.8);
}

.login-page .social-icon:hover,
.register-page .social-icon:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.1);
}

@media (max-width: 768px) {
  .footer-content {
    flex-direction: column;
    gap: 8px;
  }

  .footer-links {
    justify-content: center;
  }

  .footer-social {
    margin-top: 8px;
  }
}
.icon-img {
  width: 20px;
  height: 20px;
  vertical-align: middle;
}
</style>
