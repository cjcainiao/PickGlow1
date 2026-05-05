<template>
  <a-modal
    class="image-out-painting"
    v-model:visible="visible"
    title="AI 扩图"
    :footer="false"
    @cancel="closeModal"
    :style="{ width: '800px', maxWidth: '90vw', minHeight: '800px' }"
  >
    <a-row gutter="16">
      <a-col span="12">
        <h4>原始图片</h4>
        <img :src="picture?.url" :alt="picture?.name" style="max-width: 100%" />
      </a-col>
      <a-col span="12">
        <h4>扩图结果</h4>
        <img
          v-if="resultImageUrl"
          :src="resultImageUrl"
          :alt="picture?.name"
          style="max-width: 100%"
        />
      </a-col>
    </a-row>
    <div style="margin-bottom: 16px" />
    <a-flex justify="center" gap="16">
      <a-button type="primary" ghost :loading="!!taskId" @click="createTask">生成图片</a-button>
      <a-button v-if="resultImageUrl" type="primary" :loading="uploadLoading" @click="handleUpload">
        应用结果
      </a-button>
    </a-flex>
    <p style="font-size: 12px; color: #999; text-align: center; margin-top: 8px">
      图片要求： 不低于512×512 像素且不超过 4096×4096 像素 <br />
      扩图任务由于不可抗力因素存在一定的失败几率
    </p>
  </a-modal>
  <a-modal v-model:visible="upgradeVisible" :footer="null" :closable="false" centered>
    <p style="text-align: center; font-size: 16px">扩图功能正在维护中~</p>
  </a-modal>
</template>

<script lang="ts" setup>
import { computed, ref } from 'vue'
import { message } from 'ant-design-vue'
import {
  uploadPictureByUrlUsingPost,
  createPictureOutPaintingTaskUsingPost,
  getOutPaintingTaskUsingGet,
} from '@/api/tupianmokuai'
interface Props {
  picture?: API.PictureVO
  spaceId?: number
  onSuccess?: (newPicture: API.PictureVO) => void
}

const props = defineProps<Props>()
// 获取图片裁切器的引用
const cropperRef = ref()
// 是否正在上传
const uploadLoading = ref(false)
const upgradeVisible = ref(false) // 升级提示弹窗
// 是否可见
const visible = ref(false)
// 打开弹窗
const openModal = () => {
  visible.value = true
}
// 暴露函数给父组件
defineExpose({
  openModal,
})
const resultImageUrl = ref<string>('')

// 任务 id
const taskId = ref<string>()
// 关闭弹窗
const closeModal = () => {
  visible.value = false
}

/* ---------- 新增：升级提示 ---------- */
const showUpgradeMessage = () => {
  upgradeVisible.value = true
}
/**
 * 上传图片
 * @param file
 */
const handleUpload = async () => {
  uploadLoading.value = true
  try {
    const params: API.PictureUploadRequest = {
      fileUrl: resultImageUrl.value,
      spaceId: props.spaceId,
    }
    if (props.picture) {
      params.id = props.picture.id
    }
    const res = await uploadPictureByUrlUsingPost(params)
    if (res.data.code === 0 && res.data.data) {
      message.success('图片上传成功')
      // 将上传成功的图片信息传递给父组件
      props.onSuccess?.(res.data.data)
      closeModal()
    } else {
      message.error('图片上传失败，' + res.data.msg)
    }
  } catch (error) {
    console.error('图片上传失败', error)
    message.error('图片上传失败，' + (error as Error).message)
  }
  uploadLoading.value = false
}
// 轮询定时器
let pollingTimer: NodeJS.Timeout = null
/**
 * 创建任务
 */
const createTask = async () => {
  if (!props.picture?.id) {
    return
  }
  const res = await createPictureOutPaintingTaskUsingPost({
    pictureId: props.picture.id,
    // 根据需要设置扩图参数
    parameters: {
      xScale: 2,
      yScale: 2,
    },
  })
  if (res.data.code === 0 && res.data.data) {
    message.success('创建任务成功，请耐心等待，不要退出界面')
    taskId.value = res.data.data.output.taskId
    // 开启轮询
    startPolling()
  } else {
    message.error('图片任务失败，' + res.data.msg)
  }
}
// 开始轮询
const startPolling = () => {
  if (!taskId.value) {
    return
  }
  pollingTimer = setInterval(async () => {
    try {
      const res = await getOutPaintingTaskUsingGet({
        taskId: taskId.value,
      })
      if (res.data.code === 0 && res.data.data) {
        const taskResult = res.data.data.output
        if (taskResult.taskStatus === 'SUCCEEDED') {
          message.success('扩图任务执行成功')
          resultImageUrl.value = taskResult.outputImageUrl
          // 清理轮询
          clearPolling()
        } else if (taskResult.taskStatus === 'FAILED') {
          message.error('扩图任务执行失败')
          // 清理轮询
          clearPolling()
        }
      }
    } catch (error) {
      console.error('扩图任务轮询失败', error)
      message.error('扩图任务轮询失败，' + (error as Error).message)
      // 清理轮询
      clearPolling()
    }
  }, 3000) // 每 3 秒轮询一次
}
// 清理轮询
const clearPolling = () => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
    pollingTimer = null
    taskId.value = null
  }
}
</script>

<style>
.image-out-painting {
  text-align: center;
}
</style>
