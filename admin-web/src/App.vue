<template>
  <el-container style="height: 100vh">
    <el-header style="display: flex; align-items: center; gap: 12px; flex-wrap: wrap">
      <strong>时光存信馆 · 运营</strong>
      <el-input v-model="adminToken" placeholder="X-Admin-Token" style="max-width: 360px" clearable />
      <el-button type="primary" @click="loadAll">刷新</el-button>
    </el-header>
    <el-main>
      <el-tabs v-model="tab">
        <el-tab-pane label="加密资料库" name="vault">
          <p class="hint">仅展示加密状态、封存号与壁纸元数据，不展示正文。</p>
          <el-table :data="vault" size="small">
            <el-table-column prop="letterId" label="信件" width="90" />
            <el-table-column prop="sealCode" label="封存号" min-width="140" />
            <el-table-column prop="recipientType" label="收件" width="80" />
            <el-table-column prop="wallpaperMotto" label="壁纸文案" min-width="120" show-overflow-tooltip />
            <el-table-column prop="sealTime" label="收信时间" min-width="160" />
            <el-table-column prop="createdAt" label="写信时间" min-width="160" />
            <el-table-column prop="hint" label="说明" min-width="160" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="到期提醒" name="exp">
          <el-table :data="expiring" size="small">
            <el-table-column prop="sealCode" label="封存号" />
            <el-table-column prop="phone" label="手机" />
            <el-table-column prop="sealTime" label="解封时间" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const adminToken = ref('timeletter-admin-dev-token')
const tab = ref('vault')
const vault = ref([])
const expiring = ref([])

function client() {
  return axios.create({
    baseURL: '',
    headers: { 'X-Admin-Token': adminToken.value || '' },
  })
}

async function loadAll() {
  const h = client()
  try {
    const [c, d] = await Promise.all([
      h.get('/api/admin/letters-vault'),
      h.get('/api/admin/expiring-panel'),
    ])
    vault.value = c.data.data || []
    expiring.value = d.data.data || []
  } catch (e) {
    ElMessage.error(e.response?.data?.message || e.message)
  }
}
</script>

<style scoped>
.hint {
  color: #909399;
  font-size: 13px;
  margin: 0 0 12px;
}
</style>
