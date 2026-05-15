import http from '../api.js'
import { unwrapApi } from './unwrap.js'

export function login(phone, password) {
  return http.post('/api/user/login', { phone, password }).then(unwrapApi)
}

export function register(phone, password) {
  return http.post('/api/user/register', { phone, password }).then(unwrapApi)
}
