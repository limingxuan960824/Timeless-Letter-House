<template>
  <div class="home">
    <p class="lead">我的信件</p>
    <div v-for="l in letters" :key="l.id" class="card">
      <div class="row-top">
        <span class="code">{{ l.sealCode }}</span>
        <span class="stat">{{ l.displayStatus }}</span>
      </div>
      <div class="sub">收信 {{ fmt(l.sealTime) }}</div>
      <div v-if="l.status === 'SEALED' && l.displayStatus === '可解封'" class="actions">
        <van-button size="small" plain type="primary" :round="false" @click="unsealLetter(l.id, false)">拆开</van-button>
      </div>
      <div v-else-if="l.status === 'SEALED' && l.displayStatus === '上锁'" class="stack">
        <p class="early-hint">
          约定之期未至，信笺仍在时光里沉睡。若你已收到温柔的提醒，仍愿与它更早重逢——请轻触五瓣，一一唤醒；五瓣齐明后，轻触「拆开」。
        </p>
        <div class="flower-wrap">
          <div class="flower" aria-label="提前拆开确认花">
            <button
              v-for="i in 5"
              :key="`${l.id}-p-${i}`"
              type="button"
              class="petal"
              :class="{ lit: isPetalLit(l.id, i - 1) }"
              :style="{ '--rot': `${(i - 1) * 72}deg` }"
              :disabled="earlyUnsealBusy[l.id]"
              @click="togglePetal(l.id, i - 1)"
            />
            <div class="flower-core" :class="{ bloom: petalsComplete(l.id) }">封</div>
          </div>
          <p class="flower-tip">{{ petalTip(l.id) }}</p>
        </div>
        <van-button
          size="small"
          plain
          type="primary"
          :round="false"
          :loading="earlyUnsealBusy[l.id]"
          :disabled="!petalsComplete(l.id)"
          @click="earlyUnseal(l.id)"
        >
          拆开
        </van-button>
      </div>
      <div v-else-if="l.status === 'UNSEALED'" class="actions">
        <van-button size="small" plain type="primary" :round="false" @click="toggleRead(l)">
          {{ readOpen[l.id] ? '收起' : '阅读' }}
        </van-button>
        <van-button size="small" plain type="warning" :round="false" @click="openResealPicker(l)">再次封存</van-button>
      </div>
      <div v-if="readOpen[l.id] && plainById[l.id]" class="plain">{{ plainById[l.id] }}</div>
      <div v-if="l.status === 'SEALED'" class="renew">
        <input v-model.number="renewDays[l.id]" type="number" min="1" class="renew-inp" />
        <van-button size="small" plain :round="false" @click="renew(l.id)">续封</van-button>
      </div>
      <div class="del-row">
        <van-button size="small" plain type="danger" :round="false" @click="confirmDestroy(l.id)">删除</van-button>
      </div>
    </div>
    <p v-if="!letters.length" class="empty">暂无</p>
    <van-popup v-model:show="resealShow" position="bottom" round destroy-on-close>
      <van-picker-group
        v-model:active-tab="resealPickTab"
        title="再次封存 · 收信时间"
        :tabs="['日期', '时间']"
        next-step-text="下一步"
        @confirm="confirmResealPicker"
        @cancel="resealShow = false"
      >
        <van-date-picker
          v-model="resealDateParts"
          :min-date="resealMinDate"
          :max-date="resealMaxDate"
          :show-toolbar="false"
        />
        <van-time-picker v-model="resealTimeParts" :columns-type="['hour', 'minute']" :show-toolbar="false" />
      </van-picker-group>
    </van-popup>

    <van-button type="primary" block class="fab" :round="false" @click="$router.push('/create')">写信</van-button>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { showConfirmDialog, showFailToast, showSuccessToast } from 'vant'
import {
  fetchMyLetters,
  unseal,
  destroyLetter,
  renewLetter,
  resealLetter,
} from '../api/letterApi.js'

const letters = ref([])
const renewDays = reactive({})
/** 每封信 5 位二进制：花瓣是否点亮（可再点熄灭纠正） */
const earlyPetalMask = reactive({})
/** 防止五瓣齐明时重复触发拆开 */
const earlyUnsealBusy = reactive({})
const readOpen = reactive({})
const plainById = reactive({})

const resealShow = ref(false)
const resealPickTab = ref(0)
const resealLetterId = ref(null)
const resealOpenAt = ref(new Date())
const resealDateParts = ref([])
const resealTimeParts = ref([])
const resealMinDate = new Date()
const resealMaxDate = new Date()
resealMaxDate.setFullYear(resealMaxDate.getFullYear() + 15)

const PETAL_ALL = 0b11111

function pad(n) {
  return String(n).padStart(2, '0')
}

function defaultResealOpenAt() {
  const d = new Date()
  d.setDate(d.getDate() + 7)
  d.setHours(9, 0, 0, 0)
  return d
}

function syncResealPartsFromOpenAt() {
  const d = resealOpenAt.value
  resealDateParts.value = [String(d.getFullYear()), pad(d.getMonth() + 1), pad(d.getDate())]
  resealTimeParts.value = [pad(d.getHours()), pad(d.getMinutes())]
}

function openResealPicker(l) {
  resealLetterId.value = l.id
  resealOpenAt.value = defaultResealOpenAt()
  syncResealPartsFromOpenAt()
  resealPickTab.value = 0
  resealShow.value = true
}

async function confirmResealPicker() {
  const y = +resealDateParts.value[0]
  const m = +resealDateParts.value[1]
  const day = +resealDateParts.value[2]
  const hh = +resealTimeParts.value[0]
  const mm = +resealTimeParts.value[1]
  const next = new Date(y, m - 1, day, hh, mm, 0, 0)
  if (next.getTime() <= Date.now() + 60 * 1000) {
    showFailToast('收信时间须晚于此刻至少一分钟')
    return
  }
  const id = resealLetterId.value
  if (id == null) return
  try {
    await resealLetter(id, next.toISOString())
    showSuccessToast('已再次封存')
    resealShow.value = false
    delete plainById[id]
    delete readOpen[id]
    await load()
  } catch (e) {
    showFailToast(e.message || '封存失败')
  }
}

function fmt(t) {
  if (!t) return ''
  return new Date(t).toLocaleString()
}

function isPetalLit(letterId, index) {
  return Boolean((earlyPetalMask[letterId] || 0) & (1 << index))
}

function togglePetal(letterId, index) {
  if (earlyUnsealBusy[letterId]) return
  const cur = earlyPetalMask[letterId] || 0
  earlyPetalMask[letterId] = cur ^ (1 << index)
}

async function earlyUnseal(letterId) {
  if (!petalsComplete(letterId)) return
  earlyUnsealBusy[letterId] = true
  try {
    await unsealLetter(letterId, true)
  } finally {
    earlyUnsealBusy[letterId] = false
  }
}

function petalsComplete(letterId) {
  return (earlyPetalMask[letterId] || 0) === PETAL_ALL
}

function petalLitCount(letterId) {
  const m = earlyPetalMask[letterId] || 0
  let n = 0
  for (let i = 0; i < 5; i++) if (m & (1 << i)) n++
  return n
}

function petalTip(letterId) {
  if (earlyUnsealBusy[letterId]) return '正在拆开…'
  if (petalsComplete(letterId)) return '五瓣已齐，可轻触「拆开」'
  const n = petalLitCount(letterId)
  return n === 0 ? '轻触花瓣，唤醒五瓣' : `已唤醒 ${n} / 5 瓣`
}

async function load() {
  try {
    letters.value = (await fetchMyLetters()) || []
    for (const l of letters.value) {
      if (renewDays[l.id] == null) renewDays[l.id] = 30
    }
  } catch (e) {
    showFailToast(e.message || '加载失败')
  }
}

async function renew(id) {
  const days = renewDays[id] || 30
  try {
    await renewLetter(id, days)
    await load()
  } catch (e) {
    showFailToast(e.message || '续封失败')
  }
}

async function unsealLetter(id, early) {
  if (early && !petalsComplete(id)) {
    showFailToast('请先唤醒五瓣花')
    return
  }
  try {
    const data = await unseal(id, early)
    if (data?.contentText != null) {
      plainById[id] = data.contentText
      readOpen[id] = true
      earlyPetalMask[id] = 0
      await load()
      return true
    }
    showFailToast('拆开失败')
    return false
  } catch (e) {
    showFailToast(e.response?.data?.message || e.message || '拆开失败')
    return false
  }
}

async function toggleRead(l) {
  const id = l.id
  readOpen[id] = !readOpen[id]
  if (readOpen[id] && !plainById[id]) {
    const ok = await unsealLetter(id, false)
    if (!ok) readOpen[id] = false
  }
}

async function confirmDestroy(id) {
  try {
    await showConfirmDialog({
      title: '删除信件',
      message: '删除后无法恢复，确定删除？',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      confirmButtonColor: '#ee0a24',
    })
  } catch {
    return
  }
  try {
    await destroyLetter(id)
    showSuccessToast('已删除')
    delete plainById[id]
    delete readOpen[id]
    delete earlyPetalMask[id]
    delete earlyUnsealBusy[id]
    await load()
  } catch (e) {
    showFailToast(e.response?.data?.message || e.message || '删除失败')
  }
}

onMounted(load)
</script>

<style scoped>
.home {
  max-width: 520px;
  margin: 0 auto;
}

.lead {
  margin: 0 0 12px;
  font-size: 13px;
  color: rgba(26, 26, 26, 0.45);
}

html.theme-dark .lead {
  color: rgba(245, 243, 239, 0.45);
}

.card {
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 8px;
  padding: 14px 14px 10px;
  margin-bottom: 12px;
  background: rgba(255, 255, 255, 0.35);
}

html.theme-dark .card {
  border-color: rgba(255, 255, 255, 0.1);
  background: rgba(0, 0, 0, 0.2);
}

.row-top {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  gap: 8px;
}

.code {
  font-weight: 600;
  font-size: 15px;
}

.stat {
  font-size: 13px;
  color: rgba(26, 26, 26, 0.5);
}

html.theme-dark .stat {
  color: rgba(245, 243, 239, 0.5);
}

.sub {
  margin-top: 6px;
  font-size: 12px;
  color: rgba(26, 26, 26, 0.45);
}

html.theme-dark .sub {
  color: rgba(245, 243, 239, 0.45);
}

.actions {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.stack {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
  gap: 10px;
}

.early-hint {
  margin: 0;
  font-size: 13px;
  line-height: 1.65;
  color: rgba(26, 26, 26, 0.62);
  letter-spacing: 0.02em;
}

html.theme-dark .early-hint {
  color: rgba(245, 243, 239, 0.62);
}

.flower-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10px 0 4px;
}

.flower {
  position: relative;
  width: 120px;
  height: 120px;
  margin: 0 auto;
}

.petal {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 26px;
  height: 34px;
  margin-left: -13px;
  margin-top: -40px;
  border: 1px solid rgba(0, 0, 0, 0.12);
  padding: 0;
  cursor: pointer;
  transform: rotate(var(--rot)) translateY(0);
  transform-origin: 50% 100%;
  background: rgba(200, 200, 200, 0.35);
  border-radius: 50% 50% 50% 50% / 55% 55% 45% 45%;
  transition:
    background 0.28s ease,
    box-shadow 0.28s ease,
    border-color 0.28s ease;
}

html.theme-dark .petal {
  border-color: rgba(255, 255, 255, 0.15);
  background: rgba(80, 80, 80, 0.45);
}

.petal:disabled {
  opacity: 0.55;
  cursor: wait;
}

.petal.lit {
  background: linear-gradient(165deg, #f3e4b2, #c9a24a);
  border-color: rgba(201, 162, 74, 0.55);
  box-shadow: 0 0 14px rgba(201, 162, 74, 0.35);
}

.flower-core {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 40px;
  height: 40px;
  margin: -20px 0 0 -20px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  font-weight: 600;
  color: rgba(26, 26, 26, 0.45);
  background: rgba(255, 255, 255, 0.85);
  border: 1px solid rgba(0, 0, 0, 0.1);
  pointer-events: none;
  transition:
    box-shadow 0.35s ease,
    color 0.35s ease,
    background 0.35s ease;
}

html.theme-dark .flower-core {
  background: rgba(40, 40, 40, 0.9);
  color: rgba(245, 243, 239, 0.55);
  border-color: rgba(255, 255, 255, 0.12);
}

.flower-core.bloom {
  color: #6b4f2a;
  background: radial-gradient(circle at 30% 30%, #fff8e8, #e8d4a8);
  box-shadow: 0 0 18px rgba(201, 162, 74, 0.55);
}

html.theme-dark .flower-core.bloom {
  color: #f5e6c8;
  background: radial-gradient(circle at 30% 30%, #5a4a30, #3d3528);
  box-shadow: 0 0 20px rgba(201, 162, 74, 0.35);
}

.flower-tip {
  margin: 10px 0 0;
  font-size: 12px;
  color: rgba(26, 26, 26, 0.5);
  text-align: center;
}

html.theme-dark .flower-tip {
  color: rgba(245, 243, 239, 0.5);
}

.plain {
  margin-top: 10px;
  white-space: pre-wrap;
  font-size: 14px;
  line-height: 1.55;
}

.renew {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.renew-inp {
  width: 64px;
  padding: 6px 8px;
  border: 1px solid rgba(0, 0, 0, 0.12);
  border-radius: 6px;
  font-size: 14px;
  background: transparent;
  color: var(--ink);
}

html.theme-dark .renew-inp {
  border-color: rgba(255, 255, 255, 0.15);
}

.del-row {
  margin-top: 10px;
  padding-top: 8px;
  border-top: 1px solid rgba(0, 0, 0, 0.06);
}

html.theme-dark .del-row {
  border-top-color: rgba(255, 255, 255, 0.08);
}

.empty {
  font-size: 13px;
  color: rgba(26, 26, 26, 0.45);
  margin: 16px 0;
}

.fab {
  margin-top: 8px;
}
</style>
