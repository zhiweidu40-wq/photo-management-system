import { createRouter, createWebHistory } from "vue-router"
import Login from "../components/Login.vue"
import Admin from "../components/admin.vue"
import UserHome from "../components/UserHome.vue"
import { useAuthStore } from "../stores/auth"

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: "/",
      redirect: "/login"
    },
    {
      path: "/login",
      component: Login
    },
    {
      path: "/admin",
      component: Admin,
      meta: {
        requiresAuth: true,
        role: "admin"
      }
    },
    {
      path: "/user",
      component: UserHome,
      meta: {
        requiresAuth: true,
        role: "user"
      }
    }
  ]
})

router.beforeEach((to) => {
  const authStore = useAuthStore()
  const role = authStore.role
  const isLogin = authStore.isLogin

  if (to.meta.requiresAuth && !isLogin) {
    return "/login"
  }

  if (to.meta.requiresAuth && to.meta.role && to.meta.role !== role) {
    return role === "admin" ? "/admin" : "/user"
  }

  if (to.path === "/login" && isLogin) {
    return role === "admin" ? "/admin" : "/user"
  }
})

export default router
