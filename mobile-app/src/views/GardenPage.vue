<template>
  <div class="nav-safe">
    <p class="muted">时光花园 · 每一封信是一颗种子</p>
    <div class="grid">
      <button
        v-for="p in plants"
        :key="p.id"
        type="button"
        class="tile glass-card"
        @click="openDetail(p.letterId)"
      >
        <div class="emoji">{{ icon(p.plantType) }}</div>
        <div class="small">{{ p.sealCode || '—' }}</div>
        <div class="muted tiny">成长 {{ p.growthValue }} 日</div>
      </button>
    </div>
    <p v-if="!plants.length" class="muted">暂无植物，去写一封信吧</p>

    <div v-if="detail" class="modal" @click.self="detail = null">
      <div class="glass-card modal-inner">
        <h3>植物档案</h3>
        <p class="muted">封存号 {{ detail.sealCode }}</p>
        <p>形态：{{ detail.levelLabel }}（{{ detail.plantType }}）</p>
        <p>已封存约 {{ detail.sealedDays }} 日</p>
        <p class="muted">{{ detail.hint }}</p>
        <button type="button" class="primary" @click="detail = null">关闭</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { fetchMyPlants, fetchPlantDetail } from '../api/gardenApi.js'

const plants = ref([])
const detail = ref(null)

function icon(t) {
  if (t === 'tree') return '🌳'
  if (t === 'flower') return '🌸'
  if (t === 'sprout') return '🌱'
  return '🫘'
}

async function load() {
  try {
    plants.value = (await fetchMyPlants()) || []
  } catch {
    plants.value = []
  }
}

async function openDetail(letterId) {
  try {
    detail.value = await fetchPlantDetail(letterId)
  } catch {
    detail.value = null
  }
}

onMounted(load)
</script>

<style scoped>
.grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}
.tile {
  text-align: center;
  cursor: pointer;
  padding: 18px 8px;
}
.emoji {
  font-size: 40px;
  line-height: 1.2;
}
.small {
  font-size: 12px;
  margin-top: 6px;
  word-break: break-all;
}
.tiny {
  font-size: 11px;
}
.modal {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1500;
  padding: 20px;
}
.modal-inner {
  max-width: 360px;
  width: 100%;
}
</style>
