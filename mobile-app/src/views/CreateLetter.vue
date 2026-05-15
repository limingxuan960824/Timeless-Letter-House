<template>
  <div class="page nav-safe">
    <template v-if="!successPayload">
      <h1 class="h1">写时光信</h1>
      <van-cell-group :border="false" class="group">
        <van-field
          v-model="contentText"
          label="正文"
          type="textarea"
          rows="5"
          autosize
          maxlength="2000"
          show-word-limit
          placeholder="写下想说的话"
          label-width="3.2em"
        />
        <van-field name="recipient" label="寄给" label-width="3.2em">
          <template #input>
            <van-radio-group v-model="recipientType" direction="horizontal">
              <van-radio name="SELF">自己</van-radio>
              <van-radio name="OTHER">他人</van-radio>
            </van-radio-group>
          </template>
        </van-field>
        <van-field
          v-model="openAtLabel"
          is-link
          readonly
          label="收信"
          label-width="3.2em"
          placeholder="日期与时间"
          @click="openPicker"
        />
        <van-field
          v-model="wallpaperMottoInput"
          label="壁纸句"
          label-width="3.2em"
          maxlength="40"
          show-word-limit
          placeholder="可空，空则随机"
        />
      </van-cell-group>
      <div class="btn-row">
        <van-button type="primary" block :loading="saving" :round="false" @click="saveLetter">保存</van-button>
      </div>
      <p v-if="formError" class="err">{{ formError }}</p>
    </template>

    <template v-else>
      <h1 class="h1">已保存</h1>
      <p class="meta">{{ successPayload.sealCode }}</p>

      <div class="preview-wrap">
        <div class="preview-frame">
          <div class="preview-inner">
            <CountdownWallpaperCard
              :days-remaining="previewDays"
              :write-date-zh="writeDateZh"
              :motto="chosenMotto"
            />
          </div>
        </div>
      </div>

      <div class="btn-row">
        <van-button type="primary" block :loading="exporting" :round="false" @click="generateAndSaveWallpaper">
          生成壁纸（下载 PNG）
        </van-button>
        <van-button block plain type="default" :round="false" @click="goAnother">再写一封</van-button>
        <van-button block plain type="default" :round="false" @click="goHome">回信箱</van-button>
      </div>
    </template>

    <van-popup v-model:show="showOpenPicker" position="bottom" round destroy-on-close>
      <van-picker-group
        v-model:active-tab="pickTab"
        title="收信时间"
        :tabs="['日期', '时间']"
        next-step-text="下一步"
        @confirm="confirmOpenPicker"
        @cancel="showOpenPicker = false"
      >
        <van-date-picker v-model="openDateParts" :min-date="minOpenDate" :max-date="maxOpenDate" :show-toolbar="false" />
        <van-time-picker v-model="openTimeParts" :columns-type="['hour', 'minute']" :show-toolbar="false" />
      </van-picker-group>
    </van-popup>

    <div ref="exportHost" class="export-host" aria-hidden="true">
      <div class="export-inner">
        <CountdownWallpaperCard
          :days-remaining="exportDays"
          :write-date-zh="writeDateZh"
          :motto="chosenMotto"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { toBlob } from 'html-to-image'
import { showLoadingToast, showSuccessToast, showFailToast, closeToast } from 'vant'
import { createLetter as apiCreateLetter } from '../api/letterApi.js'
import CountdownWallpaperCard from '../components/CountdownWallpaperCard.vue'
import { pickRandomMotto } from '../utils/wallpaperMottos.js'
import { wallpaperCountdownDays, formatZhDate } from '../utils/wallpaperDates.js'

const router = useRouter()

const pad = (n) => String(n).padStart(2, '0')

function defaultOpenAt() {
  const d = new Date()
  d.setDate(d.getDate() + 30)
  d.setHours(9, 0, 0, 0)
  return d
}

const contentText = ref('')
const recipientType = ref('SELF')
const openAt = ref(defaultOpenAt())
const openDateParts = ref([])
const openTimeParts = ref([])
const wallpaperMottoInput = ref('')
const saving = ref(false)
const formError = ref('')
const showOpenPicker = ref(false)
const pickTab = ref(0)

const successPayload = ref(null)
const chosenMotto = ref('')
const exporting = ref(false)
const exportHost = ref(null)
const exportDays = ref(0)

const minOpenDate = new Date()
const maxOpenDate = new Date()
maxOpenDate.setFullYear(maxOpenDate.getFullYear() + 15)

function syncPartsFromOpenAt() {
  const d = openAt.value
  openDateParts.value = [String(d.getFullYear()), pad(d.getMonth() + 1), pad(d.getDate())]
  openTimeParts.value = [pad(d.getHours()), pad(d.getMinutes())]
}

watch(
  openAt,
  () => {
    syncPartsFromOpenAt()
  },
  { immediate: true },
)

const openAtLabel = computed(() => {
  const d = openAt.value
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
})

const previewDays = computed(() => {
  const p = successPayload.value
  if (!p) return 0
  const ms = p.letterOpenAtMs
  if (typeof ms === 'number' && Number.isFinite(ms)) {
    return wallpaperCountdownDays(ms)
  }
  if (p.sealTime) return wallpaperCountdownDays(p.sealTime)
  return 0
})

const writeDateZh = computed(() => {
  const p = successPayload.value
  if (!p) return '—'
  return formatZhDate(p.createdAt ?? p.created_at ?? p.createdAtMs)
})

function openPicker() {
  syncPartsFromOpenAt()
  pickTab.value = 0
  showOpenPicker.value = true
}

function confirmOpenPicker() {
  const y = +openDateParts.value[0]
  const m = +openDateParts.value[1]
  const day = +openDateParts.value[2]
  const hh = +openTimeParts.value[0]
  const mm = +openTimeParts.value[1]
  const next = new Date(y, m - 1, day, hh, mm, 0, 0)
  if (next.getTime() <= Date.now() + 60 * 1000) {
    showFailToast('收信时间须晚于此刻至少一分钟')
    return
  }
  openAt.value = next
  showOpenPicker.value = false
  pickTab.value = 0
}

function computeCustomDays(open) {
  const ms = open.getTime() - Date.now()
  return Math.max(1, Math.ceil(ms / 86400000))
}

async function saveLetter() {
  formError.value = ''
  if (!contentText.value.trim()) {
    formError.value = '请填写正文'
    return
  }
  if (openAt.value.getTime() <= Date.now() + 60 * 1000) {
    formError.value = '请重新选择收信时间'
    return
  }

  saving.value = true
  try {
    const iso = openAt.value.toISOString()
    const motto = wallpaperMottoInput.value.trim()
    const body = {
      contentText: contentText.value,
      images: [],
      sealTime: iso,
      sealType: 'CUSTOM',
      customDays: computeCustomDays(openAt.value),
      skinType: null,
      recipientType: recipientType.value,
      wallpaperMotto: motto.length ? motto : null,
    }
    const d = await apiCreateLetter(body)
    const letterOpenAtMs = openAt.value.getTime()
    successPayload.value = {
      sealCode: d.sealCode,
      letterId: d.letterId,
      letterOpenAtMs,
      createdAtMs: Date.now(),
      sealTime: d.sealTime ?? d.seal_time,
      createdAt: d.createdAt ?? d.created_at,
    }
    chosenMotto.value =
      d.wallpaperMotto && String(d.wallpaperMotto).trim() ? d.wallpaperMotto.trim() : pickRandomMotto()
  } catch (e) {
    formError.value = e.message || '提交失败'
  } finally {
    saving.value = false
  }
}

function goAnother() {
  successPayload.value = null
  contentText.value = ''
  recipientType.value = 'SELF'
  openAt.value = defaultOpenAt()
  wallpaperMottoInput.value = ''
  formError.value = ''
}

function goHome() {
  router.push('/')
}

async function generateAndSaveWallpaper() {
  if (!successPayload.value || !exportHost.value) return
  exporting.value = true
  showLoadingToast({ message: '生成中…', forbidClick: true, duration: 0 })

  const p = successPayload.value
  exportDays.value =
    typeof p.letterOpenAtMs === 'number' && Number.isFinite(p.letterOpenAtMs)
      ? wallpaperCountdownDays(p.letterOpenAtMs)
      : wallpaperCountdownDays(p.sealTime)
  await nextTick()

  const daysLabel = Number.isFinite(exportDays.value) ? exportDays.value : 0
  const fname = `时光信倒计时-${daysLabel}天.png`

  try {
    const el = exportHost.value
    const blob = await toBlob(el, {
      width: 1080,
      height: 1920,
      pixelRatio: 1,
      cacheBust: true,
      backgroundColor: '#f9f7f5',
      style: {
        transform: 'none',
      },
    })

    if (!blob) {
      throw new Error('导出失败')
    }

    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = fname
    a.click()
    URL.revokeObjectURL(url)

    showSuccessToast('已开始下载')
  } catch (e) {
    showFailToast(e.message || '生成失败')
  } finally {
    closeToast()
    exporting.value = false
  }
}
</script>

<style scoped>
.page {
  max-width: 520px;
  margin: 0 auto;
  padding: 8px 0 24px;
}

.h1 {
  margin: 0 0 16px;
  padding: 0 4px;
  font-size: 1.125rem;
  font-weight: 600;
  letter-spacing: 0.02em;
}

.group {
  background: transparent;
  --van-cell-border-radius: 0;
  --van-radius-md: 0;
  --van-radius-lg: 0;
}

.btn-row {
  padding: 16px 4px 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.err {
  color: #c45656;
  font-size: 13px;
  margin: 10px 4px 0;
}

.meta {
  margin: 0 4px 20px;
  font-size: 13px;
  color: rgba(26, 26, 26, 0.5);
}

html.theme-dark .meta {
  color: rgba(245, 243, 239, 0.5);
}

.preview-wrap {
  margin-bottom: 8px;
}

.preview-frame {
  width: 100%;
  max-width: 280px;
  aspect-ratio: 9 / 16;
  margin: 0 auto;
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 0;
  overflow: hidden;
  position: relative;
  background: #f5f3f0;
}

html.theme-dark .preview-frame {
  border-color: rgba(255, 255, 255, 0.1);
  background: #252525;
}

.preview-inner {
  position: absolute;
  left: 0;
  top: 0;
  width: 1080px;
  height: 1920px;
  transform: scale(calc(280 / 1080));
  transform-origin: top left;
}

.export-host {
  position: fixed;
  left: -12000px;
  top: 0;
  width: 1080px;
  height: 1920px;
  overflow: hidden;
  pointer-events: none;
  opacity: 1;
  z-index: 0;
}

.export-inner {
  width: 1080px;
  height: 1920px;
}

/* 暗色下标题与 Vant 白底协调 */
html.theme-dark .h1 {
  color: var(--ink);
}

/* 写信表单：直角，避免圆角与文字挤占 */
.group :deep(.van-field) {
  border-radius: 0;
}

.group :deep(.van-cell-group--inset) {
  margin: 0;
  border-radius: 0;
}

.group :deep(.van-cell) {
  border-radius: 0;
  padding-top: 12px;
  padding-bottom: 12px;
  overflow: visible;
}

.group :deep(.van-field__body--textarea) {
  align-items: stretch;
}

.group :deep(.van-field__control--textarea),
.group :deep(.van-field__body),
.group :deep(.van-field__control) {
  border-radius: 0;
}

.group :deep(.van-field__control--textarea) {
  min-height: 120px;
  padding: 12px 10px 14px;
  line-height: 1.55;
  box-sizing: border-box;
}

.group :deep(.van-field__control) {
  line-height: 1.5;
}

.btn-row :deep(.van-button) {
  border-radius: 0;
}
</style>
