<template>
  <div class="glass-card nav-safe">
    <h2>登录</h2>
    <input v-model="phone" placeholder="手机号" />
    <input v-model="password" type="password" placeholder="密码" />
    <button class="primary" type="button" @click="submit">登录</button>
    <p class="muted"><router-link to="/register">注册</router-link></p>
    <p v-if="msg" class="muted">{{ msg }}</p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login as apiLogin } from '../api/userApi.js'

const router = useRouter()
const phone = ref('')
const password = ref('')
const msg = ref('')

async function submit() {
  msg.value = ''
  try {
    const data = await apiLogin(phone.value, password.value)
    if (data?.token) {
      localStorage.setItem('tl_token', data.token)
      router.replace('/')
    } else {
      msg.value = '登录失败'
    }
  } catch (e) {
    msg.value = e.response?.data?.message || e.message || '失败'
  }
}
</script>
