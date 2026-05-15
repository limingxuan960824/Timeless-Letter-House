<script setup>
import { computed } from 'vue'
import { daySubline } from '../utils/wallpaperDates'

const props = defineProps({
  daysRemaining: { type: Number, required: true },
  writeDateZh: { type: String, required: true },
  motto: { type: String, required: true },
})

const safeDays = computed(() => {
  const n = Math.round(Number(props.daysRemaining))
  return Number.isFinite(n) ? Math.max(0, n) : 0
})

const sub = computed(() => daySubline(safeDays.value))
</script>

<template>
  <div class="tl-wall">
    <p class="tl-wall__write">{{ writeDateZh }} 写</p>
    <div class="tl-wall__mid">
      <div class="tl-wall__num">{{ safeDays }}</div>
      <p class="tl-wall__sub">{{ sub }}</p>
    </div>
    <p class="tl-wall__motto">{{ motto }}</p>
  </div>
</template>

<style scoped>
.tl-wall {
  box-sizing: border-box;
  width: 100%;
  height: 100%;
  padding: 72px 56px 88px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  align-items: stretch;
  background: linear-gradient(168deg, #f9f7f5 0%, #e8e4dd 100%);
  color: #2c2c2c;
  font-family:
    system-ui,
    -apple-system,
    'PingFang SC',
    'Hiragino Sans GB',
    'Microsoft YaHei',
    sans-serif;
}

.tl-wall__write {
  margin: 0;
  font-size: 22px;
  font-weight: 400;
  color: rgba(44, 44, 44, 0.45);
  letter-spacing: 0.04em;
}

.tl-wall__mid {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.tl-wall__num {
  font-size: 128px;
  line-height: 1.05;
  font-weight: 800;
  letter-spacing: -0.02em;
  color: #2c2c2c;
}

.tl-wall__sub {
  margin: 16px 0 0;
  font-size: 28px;
  font-weight: 400;
  color: rgba(44, 44, 44, 0.42);
}

.tl-wall__motto {
  margin: 0;
  text-align: center;
  font-size: 26px;
  line-height: 1.45;
  font-weight: 400;
  color: rgba(44, 44, 44, 0.55);
  letter-spacing: 0.06em;
}
</style>
