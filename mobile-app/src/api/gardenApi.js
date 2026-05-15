import http from '../api.js'
import { unwrapApi } from './unwrap.js'

export function fetchMyPlants() {
  return http.get('/api/garden/my-plants').then(unwrapApi)
}

export function fetchPlantDetail(letterId) {
  return http.get('/api/garden/plant-detail', { params: { letterId } }).then(unwrapApi)
}
