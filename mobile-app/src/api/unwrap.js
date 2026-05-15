/**
 * 解包后端统一结构 { code, message, data }；code !== 0 时抛错（与 axios 网络错误区分）。
 * @param {import('axios').AxiosResponse<{ code: number; message?: string; data?: unknown }>} res
 */
export function unwrapApi(res) {
  const body = res.data
  if (body == null || typeof body !== 'object') {
    const err = new Error('响应格式异常')
    err.response = res
    throw err
  }
  if (body.code !== 0) {
    const err = new Error(body.message || '请求失败')
    err.code = body.code
    err.body = body
    err.response = res
    throw err
  }
  return body.data
}
