// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** 文件下载 POST /api/file/download/test */
export async function downloadTestUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.downloadTestUsingPOSTParams,
  options?: { [key: string]: any }
) {
  return request<any>('/api/file/download/test', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 文件上传 POST /api/file/upload/test */
export async function uploadFileTestUsingPost(
  body: {},
  file?: File,
  options?: { [key: string]: any }
) {
  const formData = new FormData()

  if (file) {
    formData.append('file', file)
  }

  Object.keys(body).forEach((ele) => {
    const item = (body as any)[ele]

    if (item !== undefined && item !== null) {
      if (typeof item === 'object' && !(item instanceof File)) {
        if (item instanceof Array) {
          item.forEach((f) => formData.append(ele, f || ''))
        } else {
          formData.append(ele, JSON.stringify(item))
        }
      } else {
        formData.append(ele, item)
      }
    }
  })

  return request<API.ResultString_>('/api/file/upload/test', {
    method: 'POST',
    data: formData,
    requestType: 'form',
    ...(options || {}),
  })
}
