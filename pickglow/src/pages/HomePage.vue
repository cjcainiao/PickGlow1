<template>
  <div id="homePage">
    <div :class="['sticky-header', { sticky: isSticky }]">
      <!-- 搜索框 -->
      <div class="search-bar">
        <a-input-search
          v-model:value="searchParams.searchText"
          placeholder="从海量图片中搜索"
          enter-button="搜索"
          size="large"
          @search="doSearch"
          class="logo-search"
        />
      </div>
      <!-- 分类和标签筛选 -->
      <div class="category-bar">
        <a-tabs v-model:active-key="selectedTag" @change="doSearch">
          <a-tab-pane key="all" tab="全部" />
          <a-tab-pane v-for="tag in tagList" :tab="tag" :key="tag" />
        </a-tabs>
      </div>
    </div>
    <!-- 图片列表 -->
    <PictureList :dataList="dataList" :loading="loading" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, onUnmounted } from 'vue'
import { message } from 'ant-design-vue'
import { listPictureTagCategoryUsingGet, listPictureVoByPageUsingPost } from '@/api/tupianmokuai'
import { useRouter } from 'vue-router'
import PictureList from '@/components/PictureList.vue'
/**
 * 加载变量状态
 */
const homeLoading = ref(true)
/**
 * 加载完成状态
 */
const loadingFinish = ref(false)
/**
 * 控制底线显示
 */
const showBottomLine = ref(false)

// 新增吸顶状态
const isSticky = ref(false)

// 滚动监听
const checkSticky = () => {
  isSticky.value = window.scrollY > 100
}
/**
 * 初始化页面
 */
onMounted(() => {
  window.addEventListener('scroll', checkSticky)
  fetchData()
  // 延迟执行初始图片加载，确保DOM已准备好
  setTimeout(() => {
    fetchData()
  }, 100)
  window.addEventListener('scroll', handleScrollDebounced)
})

/**
 * 卸载页面
 */
onUnmounted(() => {
  window.removeEventListener('scroll', checkSticky)
  window.removeEventListener('scroll', handleScrollDebounced)
})
// 定义数据
const dataList = ref<API.PictureVO[]>([])
const total = ref(0)
const loading = ref(true)
const loadingLock = ref(false)

// 搜索条件
const searchParams = reactive<API.PictureQueryRequest>({
  current: 1,
  pageSize: 1000,
})
// 获取数据
const fetchData = async () => {
  loading.value = true
  // 转换搜索参数
  const params = {
    ...searchParams,
    tags: [] as string[],
  }
  if (selectedTag.value !== 'all') {
    params.tags = [selectedTag.value]
  }
  // [true, false, false] => ['java']
  selectedTagList.value.forEach((useTag, index) => {
    if (useTag) {
      params.tags.push(tagList.value[index])
    }
  })

  const res = await listPictureVoByPageUsingPost(params)
  if (res.data.code === 0 && res.data.data) {
    dataList.value = res.data.data.records ?? []
    total.value = res.data.data.total ?? 0
    if (res.data.data?.records?.length < searchParams.pageSize) {
      loadingFinish.value = true // 没有更多数据了
      window.removeEventListener('scroll', handleScroll) // 移除滚动监听
      // 延迟 1 秒后显示底线
      setTimeout(() => {
        showBottomLine.value = true
      }, 1000)
    } else {
      // 检查页面高度是否小于屏幕高度
      checkPageHeight()
    }
  } else {
    message.error('获取数据失败77，' + res.data.msg)
  }
  loading.value = false
  homeLoading.value = false
  loadingLock.value = false
}
/**
 * 检查页面高度是否小于屏幕高度
 */
const checkPageHeight = () => {
  // 延迟检查，确保DOM更新完成
  setTimeout(() => {
    const scrollHeight = Math.max(document.documentElement.scrollHeight, document.body.scrollHeight)
    const clientHeight =
      window.innerHeight ||
      Math.min(document.documentElement.clientHeight, document.body.clientHeight)

    if (scrollHeight <= clientHeight && !loadingFinish.value) {
      searchParams.pageSize++
      fetchData()
    }
  }, 300)
}
// 页面加载时获取数据, 请求一次
onMounted(() => {
  fetchData()
})
/**
 * 滚动加载
 */
const handleScroll = () => {
  if (loadingFinish.value || homeLoading.value) return
  const scrollHeight = Math.max(document.documentElement.scrollHeight, document.body.scrollHeight)
  const scrollTop =
    window.pageYOffset || document.documentElement.scrollTop || document.body.scrollTop
  const clientHeight =
    window.innerHeight ||
    Math.min(document.documentElement.clientHeight, document.body.clientHeight)

  // 增加更严格的判断条件
  if (scrollHeight - (clientHeight + scrollTop) < 500) {
    searchParams.picSize++
    fetchData()
  }
}
// 分页参数
const onPageChange = (page: number, pageSize: number) => {
  searchParams.current = page
  searchParams.pageSize = pageSize
  fetchData()
}
/**
 * 防抖函数
 */
const debounce = (fn, delay) => {
  let timeout
  return function (...args) {
    clearTimeout(timeout)
    timeout = setTimeout(() => {
      fn.apply(this, args)
    }, delay)
  }
}
// 在setup外部定义防抖函数
const handleScrollDebounced = debounce(handleScroll, 200)
// 搜索
const doSearch = () => {
  loading.value = true
  // 重置搜索条件
  searchParams.current = 1
  searchParams.pageSize = 1000
  dataList.value = []
  fetchData().finally(() => {
    loading.value = false
  })
}

// 标签和分类列表
const categoryList = ref<string[]>([])
const selectedTag = ref<string>('all')
const tagList = ref<string[]>([])
const selectedTagList = ref<boolean[]>([])

/**
 * 获取标签和分类选项
 * @param values
 */
const getTagCategoryOptions = async () => {
  const res = await listPictureTagCategoryUsingGet()
  if (res.data.code === 0 && res.data.data) {
    tagList.value = res.data.data.tagList ?? []
    categoryList.value = res.data.data.categoryList ?? []
  } else {
    message.error('获取标签分类列表失败，' + res.data.msg)
  }
}

onMounted(() => {
  getTagCategoryOptions()
})
</script>

<style scoped>
@font-face {
  font-family: 'CustomFont';
  src: url('../assets/zzz.ttf') format('truetype');
  font-weight: normal;
  font-style: normal;
}

#homePage {
  margin-bottom: 16px;
}

#homePage .search-bar {
  max-width: 480px;
  margin: 0 auto 16px;
}

#homePage .tag-bar {
  margin-bottom: 16px;
  font-size: 20px;
}
.logo-search :deep(.ant-input-group-addon .ant-btn) {
  border-radius: 0 24px 24px 0 !important;
  height: 39px;
  width: 90px;
  background-color: #4096ff;
  color: white;
  border-color: #4096ff;
}
#homePage .tag-bar .ant-tag {
  font-size: 18px;
  font-family: 'CustomFont';
}
#homePage .category-bar {
  font-size: 44px !important;
  font-weight: 500;
}
/* 分类标签样式 */
:deep(.ant-tabs) {
  max-width: 800px;
  margin: 0 auto;
}

:deep(.ant-tabs-nav) {
  margin: 0;
}

:deep(.ant-tabs-tab) {
  padding: 12px 16px;
  font-size: 15px;
  color: #666;
  transition: all 0.2s;
}

:deep(.ant-tabs-tab:hover) {
  color: #4096ff;
}

:deep(.ant-tabs-tab-active) {
  color: #4096ff;
  font-weight: 500;
}

:deep(.ant-tabs-ink-bar) {
  background: #4096ff;
  height: 3px;
}
/* 吸顶容器 */
.sticky-header {
  background: white;
  transition: all 0.3s ease;
  padding: 0 20px;
}

/* 吸顶状态 */
.sticky-header.sticky {
  position: fixed;
  top: 30px;
  left: 0;
  right: 0;
  z-index: 1000;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(5px);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  max-width: 100% !important;
}
</style>
