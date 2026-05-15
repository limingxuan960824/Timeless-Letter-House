import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Home from '../views/Home.vue'
import CreateLetter from '../views/CreateLetter.vue'
import GardenPage from '../views/GardenPage.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: Home, meta: { auth: true } },
    { path: '/garden', component: GardenPage, meta: { auth: true } },
    { path: '/login', component: Login },
    { path: '/register', component: Register },
    { path: '/create', component: CreateLetter, meta: { auth: true } },
  ],
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('tl_token')
  if (to.meta.auth && !token) next('/login')
  else next()
})

export default router
