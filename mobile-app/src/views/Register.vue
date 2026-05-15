<template>
  <div class="glass-card nav-safe">
    <h2>注册</h2>
    <input v-model="phone" placeholder="手机号" />
    <input v-model="password" type="password" placeholder="密码（至少 6 位）" />
    <p class="muted">正式上架时可在 App 壳内做防截屏等加固。</p>
    <button class="primary" type="button" @click="submit">注册</button>
    <p class="muted"><router-link to="/login">已有账号去登录</router-link></p>
    <p v-if="msg" class="muted">{{ msg }}</p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { register as apiRegister } from '../api/userApi.js'

const router = useRouter()
const phone = ref('')
const password = ref('')
const msg = ref('')

async function submit() {
  msg.value = ''
  try {
    await apiRegister(phone.value, password.value)
    msg.value = '注册成功，请登录'
    router.push('/login')
  } catch (e) {
    msg.value = e.response?.data?.message || e.message || JSON.stringify(e.body || {})
  }
}
</script>
