<template>
  <div class="app">
    <van-config-provider :theme="dark ? 'dark' : 'light'">
      <header class="bar">
        <span class="app-title">时光存信馆</span>
        <div class="bar-actions">
          <button type="button" class="icon-btn" title="夜间模式" @click="toggleTheme">
            {{ dark ? '☀' : '☾' }}
          </button>
          <button v-if="token" type="button" class="link" @click="logout">退出</button>
        </div>
      </header>

      <main class="main nav-safe">
        <router-view />
      </main>

      <nav v-if="token && showNav" class="bottom">
        <router-link to="/" class="tab" active-class="tab-active">信箱</router-link>
        <router-link to="/garden" class="tab" active-class="tab-active">花园</router-link>
        <router-link to="/create" class="tab" active-class="tab-active">写信</router-link>
      </nav>
    </van-config-provider>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const router = useRouter()
const route = useRoute()
const token = computed(() => localStorage.getItem('tl_token'))
const showNav = computed(() => !['/login', '/register'].includes(route.path))

const dark = ref(localStorage.getItem('tl_theme') === 'dark')

onMounted(() => {
  applyTheme()
})

watch(dark, () => {
  localStorage.setItem('tl_theme', dark.value ? 'dark' : 'light')
  applyTheme()
})

function applyTheme() {
  document.documentElement.classList.toggle('theme-dark', dark.value)
}

function toggleTheme() {
  dark.value = !dark.value
}

function logout() {
  localStorage.removeItem('tl_token')
  router.replace('/login')
}
</script>

<style scoped>
.app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--rice);
}

.bar {
  margin: 0;
  padding: 14px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

html.theme-dark .bar {
  border-bottom-color: rgba(255, 255, 255, 0.08);
}

.bar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.icon-btn {
  border: 1px solid rgba(0, 0, 0, 0.08);
  background: transparent;
  color: var(--ink);
  width: 36px;
  height: 36px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
}

html.theme-dark .icon-btn {
  border-color: rgba(255, 255, 255, 0.12);
}

.link {
  background: none;
  border: none;
  color: var(--caramel);
  cursor: pointer;
  font-size: 14px;
  padding: 0;
}

.main {
  flex: 1;
  padding: 16px 16px 12px;
}

.bottom {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  justify-content: space-around;
  padding: 10px 12px calc(10px + env(safe-area-inset-bottom));
  border-top: 1px solid rgba(0, 0, 0, 0.06);
  background: var(--rice);
  z-index: 100;
}

html.theme-dark .bottom {
  border-top-color: rgba(255, 255, 255, 0.08);
}

.tab {
  flex: 1;
  text-align: center;
  padding: 8px;
  text-decoration: none;
  color: rgba(26, 26, 26, 0.45);
  font-size: 14px;
}

html.theme-dark .tab {
  color: rgba(245, 243, 239, 0.45);
}

.tab-active {
  color: var(--caramel);
  font-weight: 500;
}
</style>
