import { defineStore } from "pinia"
import request from "../utils/request"

function getStorageValue(key) {
  return localStorage.getItem(key) || ""
}

export const useAuthStore = defineStore("auth", {
  state: () => ({
    role: getStorageValue("authRole"),
    loginId: getStorageValue("loginId")
  }),
  getters: {
    isLogin: (state) => Boolean(state.role && state.loginId),
    isAdmin: (state) => state.role === "admin",
    isUser: (state) => state.role === "user"
  },
  actions: {
    setLogin(role, loginId) {
      this.role = role
      this.loginId = String(loginId || "")

      localStorage.setItem("authRole", this.role)
      localStorage.setItem("loginId", this.loginId)

      if (role === "admin") {
        localStorage.setItem("adminLogin", "true")
        localStorage.removeItem("userLogin")
      } else {
        localStorage.setItem("userLogin", "true")
        localStorage.removeItem("adminLogin")
      }
    },
    clearLogin() {
      this.role = ""
      this.loginId = ""

      localStorage.removeItem("authRole")
      localStorage.removeItem("loginId")
      localStorage.removeItem("adminLogin")
      localStorage.removeItem("userLogin")
      localStorage.removeItem("adminInfo")
    },
    async logout() {
      try {
        await request.post("/logout")
      } catch (error) {
        // 前端退出以清理本地状态为主，后端会话清理失败时不阻断跳转。
      } finally {
        this.clearLogin()
      }
    }
  }
})
