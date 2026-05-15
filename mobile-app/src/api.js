import axios from 'axios'

const http = axios.create({ baseURL: '', timeout: 20000 })

http.interceptors.request.use((config) => {
  const t = localStorage.getItem('tl_token')
  if (t) config.headers.Authorization = `Bearer ${t}`
  return config
})

export default http
