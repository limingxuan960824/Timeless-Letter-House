import http from '../api.js'
import { unwrapApi } from './unwrap.js'

export function fetchMyLetters() {
  return http.get('/api/letter/my-letters').then(unwrapApi)
}

export function fetchExpiringSoon() {
  return http.get('/api/letter/expiring-soon').then(unwrapApi)
}

/** @param {Record<string, unknown>} body */
export function createLetter(body) {
  return http.post('/api/letter/create', body).then(unwrapApi)
}

export function unseal(letterId, early) {
  const body = early ? { letterId, early: true } : { letterId }
  return http.post('/api/letter/unseal', body).then(unwrapApi)
}

export function destroyLetter(letterId) {
  return http.post('/api/letter/destroy', { letterId }).then(unwrapApi)
}

export function renewLetter(letterId, additionalDays) {
  return http.post('/api/letter/renew', { letterId, additionalDays }).then(unwrapApi)
}

/** @param {string} sealTime ISO-8601 */
export function resealLetter(letterId, sealTime) {
  return http.post('/api/letter/reseal', { letterId, sealTime }).then(unwrapApi)
}
