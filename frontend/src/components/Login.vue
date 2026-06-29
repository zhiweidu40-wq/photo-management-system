<script>
import { ElMessage } from "element-plus"
import { useAuthStore } from "../stores/auth"
import request, { getErrorMessage } from "../utils/request"

export default {
  name: "Login",
  setup() {
    return {
      authStore: useAuthStore()
    }
  },
  data() {
    return {
      loading: false,
      loginType: "admin",
      adminDialogVisible: false,
      registerLoading: false,
      form: {
        id: "",
        password: ""
      },
      registerForm: {
        id: "",
        username: "",
        password: "",
        email: ""
      },
      rules: {
        id: [{ required: true, message: "请输入账号", trigger: "blur" }],
        password: [{ required: true, message: "请输入密码", trigger: "blur" }]
      },
      registerRules: {
        id: [{ required: true, message: "请输入管理员账号", trigger: "blur" }],
        username: [{ required: true, message: "请输入管理员名称", trigger: "blur" }],
        password: [{ required: true, message: "请输入密码", trigger: "blur" }],
        email: [{ required: true, message: "请输入邮箱", trigger: "blur" }]
      }
    }
  },
  computed: {
    loginTitle() {
      return this.loginType === "admin" ? "管理员登录" : "用户登录"
    },
    accountLabel() {
      return this.loginType === "admin" ? "管理员账号" : "用户账号"
    },
    accountPlaceholder() {
      return this.loginType === "admin" ? "请输入管理员账号" : "请输入用户账号"
    }
  },
  methods: {
    handleTypeChange() {
      this.$refs.formRef?.clearValidate()
    },
    resetRegisterForm() {
      this.registerForm = {
        id: "",
        username: "",
        password: "",
        email: ""
      }
      this.$nextTick(() => {
        this.$refs.registerFormRef?.clearValidate()
      })
    },
    async handleLogin() {
      const valid = await this.$refs.formRef.validate().catch(() => false)

      if (!valid) {
        return
      }

      this.loading = true

      try {
        const loginUrl = this.loginType === "admin" ? "/api/adminLogin" : "/user/login"
        const { data } = await request.post(loginUrl, {
          id: Number(this.form.id),
          password: Number(this.form.password)
        })

        if (!data.success) {
          ElMessage.error(data.message || "账号或密码错误")
          return
        }

        this.authStore.setLogin(this.loginType, this.form.id)
        ElMessage.success(data.message || "登录成功")
        this.$router.push(this.loginType === "admin" ? "/admin" : "/user")
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "账号或密码错误"))
      } finally {
        this.loading = false
      }
    },
    async handleRegisterAdmin() {
      const valid = await this.$refs.registerFormRef.validate().catch(() => false)

      if (!valid) {
        return
      }

      this.registerLoading = true

      try {
        const { data } = await request.post("/api/insert", {
          id: Number(this.registerForm.id),
          username: this.registerForm.username,
          password: Number(this.registerForm.password),
          email: this.registerForm.email
        })

        if (!data.success) {
          ElMessage.error(data.message || "管理员注册失败")
          return
        }

        ElMessage.success(data.message || "管理员注册成功")
        this.form.id = this.registerForm.id
        this.loginType = "admin"
        this.adminDialogVisible = false
        this.resetRegisterForm()
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "管理员注册失败"))
      } finally {
        this.registerLoading = false
      }
    }
  }
}
</script>

<template>
  <main class="login-page">
    <section class="login-card">
      <div class="login-brand">
        <div class="brand-icon">P</div>
        <div>
          <h1>照片管理系统</h1>
          <p>{{ loginTitle }}</p>
        </div>
      </div>

      <el-radio-group v-model="loginType" class="login-type" @change="handleTypeChange">
        <el-radio-button label="admin">管理员</el-radio-button>
        <el-radio-button label="user">用户</el-radio-button>
      </el-radio-group>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item :label="accountLabel" prop="id">
          <el-input v-model.trim="form.id" :placeholder="accountPlaceholder" size="large" clearable />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model.trim="form.password"
            placeholder="请输入密码"
            size="large"
            type="password"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-button class="login-button" type="primary" size="large" :loading="loading" @click="handleLogin">
          登录
        </el-button>
      </el-form>

      <div class="admin-actions">
        <el-button type="primary" link @click="adminDialogVisible = true">管理员注册</el-button>
      </div>
    </section>

    <el-dialog
      v-model="adminDialogVisible"
      title="管理员注册"
      width="460px"
      destroy-on-close
      @closed="resetRegisterForm"
    >
      <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-position="top">
        <el-form-item label="管理员账号" prop="id">
          <el-input v-model.trim="registerForm.id" placeholder="请输入管理员账号" clearable />
        </el-form-item>
        <el-form-item label="管理员名称" prop="username">
          <el-input v-model.trim="registerForm.username" placeholder="请输入管理员名称" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model.trim="registerForm.password" placeholder="请输入密码" type="password" show-password />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model.trim="registerForm.email" placeholder="请输入邮箱" clearable />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="adminDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="registerLoading" @click="handleRegisterAdmin">注册</el-button>
      </template>
    </el-dialog>
  </main>
</template>

<style scoped>
.login-page {
  width: 100vw;
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background:
    linear-gradient(135deg, rgba(16, 24, 40, 0.92), rgba(37, 99, 235, 0.72)),
    radial-gradient(circle at 20% 20%, rgba(255, 255, 255, 0.2), transparent 32%),
    #111827;
  box-sizing: border-box;
}

.login-card {
  width: min(420px, 100%);
  padding: 34px;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 80px rgba(15, 23, 42, 0.34);
  box-sizing: border-box;
}

.login-brand {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 30px;
}

.login-type {
  width: 100%;
  margin-bottom: 22px;
}

.login-type :deep(.el-radio-button) {
  width: 50%;
}

.login-type :deep(.el-radio-button__inner) {
  width: 100%;
}

.brand-icon {
  width: 50px;
  height: 50px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  color: #fff;
  font-size: 22px;
  font-weight: 800;
  background: #2563eb;
}

h1 {
  margin: 0;
  color: #111827;
  font-size: 24px;
}

p {
  margin: 5px 0 0;
  color: #6b7280;
}

.login-button {
  width: 100%;
  margin-top: 8px;
}

.admin-actions {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
