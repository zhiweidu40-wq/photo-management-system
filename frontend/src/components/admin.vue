<script>
import { ElMessage, ElMessageBox } from "element-plus"
import { useAuthStore } from "../stores/auth"
import request, { getErrorMessage } from "../utils/request"

export default {
  name: "Admin",
  setup() {
    return {
      authStore: useAuthStore()
    }
  },
  data() {
    return {
      activeMenu: "dashboard",
      adminLoading: false,
      adminSaving: false,
      deleteAdminLoading: false,
      userLoading: false,
      userSaving: false,
      reviewLoading: false,
      reviewSaving: false,
      userDialogVisible: false,
      rejectDialogVisible: false,
      rejectReason: "",
      rejectTarget: null,
      deleteAdminId: "",
      adminInfo: {
        id: "",
        username: "",
        email: ""
      },
      adminForm: {
        username: "",
        email: ""
      },
      users: [],
      pendingPhotos: [],
      userForm: {
        id: "",
        username: "",
        password: "",
        email: ""
      },
      adminRules: {
        username: [{ required: true, message: "请输入管理员名称", trigger: "blur" }],
        email: [{ required: true, message: "请输入邮箱", trigger: "blur" }]
      },
      userRules: {
        id: [{ required: true, message: "请输入用户账号", trigger: "blur" }],
        username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
        password: [{ required: true, message: "请输入密码", trigger: "blur" }],
        email: [{ required: true, message: "请输入邮箱", trigger: "blur" }]
      }
    }
  },
  created() {
    this.fetchAdminInfo()
  },
  methods: {
    handleMenuSelect(index) {
      this.activeMenu = index

      if (index === "users") {
        this.fetchUsers()
      }

      if (index === "photos") {
        this.fetchPendingPhotos()
      }
    },
    fillAdminForm() {
      this.adminForm = {
        username: this.adminInfo.username,
        email: this.adminInfo.email
      }
      this.$nextTick(() => {
        this.$refs.adminFormRef?.clearValidate()
      })
    },
    resetUserForm() {
      this.userForm = {
        id: "",
        username: "",
        password: "",
        email: ""
      }
      this.$nextTick(() => {
        this.$refs.userFormRef?.clearValidate()
      })
    },
    getPhotoUrl(photo) {
      return photo?.photoUrl || ""
    },
    formatFileSize(size) {
      if (!size) {
        return "-"
      }

      if (size < 1024 * 1024) {
        return `${(size / 1024).toFixed(1)} KB`
      }

      return `${(size / 1024 / 1024).toFixed(1)} MB`
    },
    async fetchAdminInfo() {
      this.adminLoading = true

      try {
        const { data } = await request.get("/api/toAdminMain")

        if (data.success === false) {
          ElMessage.error(data.message || "管理员信息查询失败")
          await this.handleLogout()
          return
        }

        this.adminInfo = {
          id: data.id || "",
          username: data.username || "",
          email: data.email || ""
        }

        localStorage.setItem("adminInfo", JSON.stringify(this.adminInfo))
        this.fillAdminForm()
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "管理员信息查询失败"))
        await this.handleLogout()
      } finally {
        this.adminLoading = false
      }
    },
    async handleUpdateAdmin() {
      const valid = await this.$refs.adminFormRef.validate().catch(() => false)

      if (!valid) {
        return
      }

      this.adminSaving = true

      try {
        const { data } = await request.put("/api/updateById", {
          username: this.adminForm.username,
          email: this.adminForm.email
        })

        if (!data.success) {
          ElMessage.error(data.message || "管理员信息修改失败")
          return
        }

        ElMessage.success(data.message || "管理员信息修改成功")
        await this.fetchAdminInfo()
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "管理员信息修改失败"))
      } finally {
        this.adminSaving = false
      }
    },
    async fetchPendingPhotos() {
      this.reviewLoading = true

      try {
        const { data } = await request.get("/photo/admin/pending")

        if (!data.success) {
          ElMessage.error(data.message || "待审核照片查询失败")
          return
        }

        this.pendingPhotos = Array.isArray(data.photos) ? data.photos : []
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "待审核照片查询失败"))
      } finally {
        this.reviewLoading = false
      }
    },
    async handleApprovePhoto(row) {
      try {
        await ElMessageBox.confirm(`确定通过照片 ${row.photoName || row.id} 吗？`, "通过审核", {
          confirmButtonText: "通过",
          cancelButtonText: "取消",
          type: "success"
        })
      } catch (error) {
        return
      }

      this.reviewSaving = true

      try {
        const { data } = await request.put("/photo/admin/approve", null, {
          params: {
            id: row.id
          }
        })

        if (!data.success) {
          ElMessage.error(data.message || "审核失败")
          return
        }

        ElMessage.success(data.message || "审核通过")
        await this.fetchPendingPhotos()
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "审核失败"))
      } finally {
        this.reviewSaving = false
      }
    },
    openRejectDialog(row) {
      this.rejectTarget = row
      this.rejectReason = ""
      this.rejectDialogVisible = true
    },
    async handleRejectPhoto() {
      if (!this.rejectTarget) {
        return
      }

      this.reviewSaving = true

      try {
        const { data } = await request.put("/photo/admin/reject", null, {
          params: {
            id: this.rejectTarget.id,
            rejectReason: this.rejectReason
          }
        })

        if (!data.success) {
          ElMessage.error(data.message || "审核失败")
          return
        }

        ElMessage.success(data.message || "已拒绝")
        this.rejectDialogVisible = false
        this.rejectTarget = null
        this.rejectReason = ""
        await this.fetchPendingPhotos()
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "审核失败"))
      } finally {
        this.reviewSaving = false
      }
    },
    async handleDeletePhoto(row) {
      try {
        await ElMessageBox.confirm(`确定删除照片 ${row.photoName || row.id} 吗？`, "删除照片", {
          confirmButtonText: "删除",
          cancelButtonText: "取消",
          type: "warning"
        })
      } catch (error) {
        return
      }

      this.reviewSaving = true

      try {
        const { data } = await request.delete("/photo/admin/delete", {
          params: {
            id: row.id
          }
        })

        if (!data.success) {
          ElMessage.error(data.message || "照片删除失败")
          return
        }

        ElMessage.success(data.message || "照片删除成功")
        await this.fetchPendingPhotos()
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "照片删除失败"))
      } finally {
        this.reviewSaving = false
      }
    },
    async handleDeleteAdmin() {
      if (!this.deleteAdminId) {
        ElMessage.warning("请输入要删除的管理员账号")
        return
      }

      try {
        await ElMessageBox.confirm("确定要删除这个管理员吗？", "删除管理员", {
          confirmButtonText: "删除",
          cancelButtonText: "取消",
          type: "warning"
        })
      } catch (error) {
        return
      }

      this.deleteAdminLoading = true

      try {
        const { data } = await request.delete("/api/delete", {
          params: {
            id: this.deleteAdminId
          }
        })

        if (!data.success) {
          ElMessage.error(data.message || "管理员删除失败")
          return
        }

        ElMessage.success(data.message || "管理员删除成功")

        if (String(this.deleteAdminId) === String(this.adminInfo.id)) {
          await this.handleLogout()
          return
        }

        this.deleteAdminId = ""
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "管理员删除失败"))
      } finally {
        this.deleteAdminLoading = false
      }
    },
    async fetchUsers() {
      this.userLoading = true

      try {
        const { data } = await request.get("/api/adminLogin/all")

        if (!data.success) {
          ElMessage.error(data.message || "用户列表查询失败")
          return
        }

        this.users = Array.isArray(data.data) ? data.data : []
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "用户列表查询失败"))
      } finally {
        this.userLoading = false
      }
    },
    async handleCreateUser() {
      const valid = await this.$refs.userFormRef.validate().catch(() => false)

      if (!valid) {
        return
      }

      this.userSaving = true

      try {
        const { data } = await request.post("/api/adminLogin/insert", {
          id: Number(this.userForm.id),
          username: this.userForm.username,
          password: Number(this.userForm.password),
          email: this.userForm.email
        })

        if (!data.success) {
          ElMessage.error(data.message || "用户添加失败")
          return
        }

        ElMessage.success(data.message || "用户添加成功")
        this.userDialogVisible = false
        this.resetUserForm()
        this.fetchUsers()
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "用户添加失败"))
      } finally {
        this.userSaving = false
      }
    },
    async handleDeleteUser(row) {
      try {
        await ElMessageBox.confirm(`确定要删除用户 ${row.username || row.id} 吗？`, "删除用户", {
          confirmButtonText: "删除",
          cancelButtonText: "取消",
          type: "warning"
        })
      } catch (error) {
        return
      }

      try {
        const { data } = await request.delete("/api/adminLogin/delete", {
          params: {
            id: row.id
          }
        })

        if (!data.success) {
          ElMessage.error(data.message || "用户删除失败")
          return
        }

        ElMessage.success(data.message || "用户删除成功")
        this.fetchUsers()
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "用户删除失败"))
      }
    },
    async handleLogout() {
      await this.authStore.logout()
      this.$router.push("/login")
    }
  }
}
</script>

<template>
  <div class="admin-page">
    <el-container class="layout-container">
      <el-header class="header">
        <div>
          <h1>照片管理系统</h1>
          <span>后台管理 · {{ adminInfo.username || "管理员" }}</span>
        </div>
        <el-button type="primary" plain @click="handleLogout">退出登录</el-button>
      </el-header>

      <el-container class="body-container">
        <el-aside class="aside" width="220px">
          <div class="menu-title">功能菜单</div>
          <el-menu :default-active="activeMenu" class="menu" @select="handleMenuSelect">
            <el-menu-item index="dashboard">首页看板</el-menu-item>
            <el-menu-item index="photos">照片审核</el-menu-item>
            <el-menu-item index="users">用户管理</el-menu-item>
            <el-menu-item index="admins">管理员管理</el-menu-item>
            <el-menu-item index="settings">系统设置</el-menu-item>
          </el-menu>
        </el-aside>

        <el-main class="main">
          <template v-if="activeMenu === 'dashboard'">
            <section class="welcome">
              <h2>欢迎回来，{{ adminInfo.username || "管理员" }}</h2>
              <p>你可以在这里维护照片审核、用户信息和管理员资料。</p>
            </section>

            <el-card class="admin-info-card" shadow="never" v-loading="adminLoading">
              <template #header>
                <div class="card-header">
                  <span>管理员信息</span>
                  <el-button type="primary" link @click="fetchAdminInfo">刷新</el-button>
                </div>
              </template>

              <el-descriptions :column="3" border>
                <el-descriptions-item label="管理员ID">
                  {{ adminInfo.id || "-" }}
                </el-descriptions-item>
                <el-descriptions-item label="用户名">
                  {{ adminInfo.username || "-" }}
                </el-descriptions-item>
                <el-descriptions-item label="邮箱">
                  {{ adminInfo.email || "-" }}
                </el-descriptions-item>
              </el-descriptions>
            </el-card>

            <el-card class="admin-info-card" shadow="never">
              <template #header>
                <div class="card-header">
                  <span>我的信息更新</span>
                </div>
              </template>

              <el-form ref="adminFormRef" :model="adminForm" :rules="adminRules" label-position="top">
                <div class="form-grid">
                  <el-form-item label="管理员名称" prop="username">
                    <el-input v-model.trim="adminForm.username" placeholder="请输入管理员名称" clearable />
                  </el-form-item>
                  <el-form-item label="邮箱" prop="email">
                    <el-input v-model.trim="adminForm.email" placeholder="请输入邮箱" clearable />
                  </el-form-item>
                </div>
                <el-button type="primary" :loading="adminSaving" @click="handleUpdateAdmin">
                  保存修改
                </el-button>
              </el-form>
            </el-card>
          </template>

          <el-card v-else-if="activeMenu === 'photos'" class="table-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>照片审核</span>
                <el-button type="primary" @click="fetchPendingPhotos">刷新待审核照片</el-button>
              </div>
            </template>

            <el-table :data="pendingPhotos" border stripe v-loading="reviewLoading" empty-text="暂无待审核照片">
              <el-table-column label="照片" width="130">
                <template #default="{ row }">
                  <el-image
                    class="review-thumb"
                    :src="getPhotoUrl(row)"
                    :preview-src-list="[getPhotoUrl(row)]"
                    fit="cover"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="id" label="照片ID" width="90" />
              <el-table-column prop="userId" label="上传用户ID" width="120" />
              <el-table-column prop="photoName" label="照片名称" min-width="180" />
              <el-table-column label="大小" width="110">
                <template #default="{ row }">
                  {{ formatFileSize(row.photoSize) }}
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="上传时间" min-width="180" />
              <el-table-column label="操作" width="210" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" link :loading="reviewSaving" @click="handleApprovePhoto(row)">通过</el-button>
                  <el-button type="warning" link :loading="reviewSaving" @click="openRejectDialog(row)">拒绝</el-button>
                  <el-button type="danger" link :loading="reviewSaving" @click="handleDeletePhoto(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>

          <el-card v-else-if="activeMenu === 'users'" class="table-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>用户管理</span>
                <div class="header-actions">
                  <el-button type="primary" plain @click="userDialogVisible = true">新增用户</el-button>
                  <el-button type="primary" @click="fetchUsers">查询所有用户</el-button>
                </div>
              </div>
            </template>

            <el-table :data="users" border stripe v-loading="userLoading" empty-text="暂无用户数据">
              <el-table-column prop="id" label="用户ID" width="120" />
              <el-table-column prop="username" label="用户名" min-width="160" />
              <el-table-column prop="email" label="邮箱" min-width="220" />
              <el-table-column label="操作" width="120" fixed="right">
                <template #default="{ row }">
                  <el-button type="danger" link @click="handleDeleteUser(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>

          <el-card v-else-if="activeMenu === 'admins'" class="table-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>管理员管理</span>
              </div>
            </template>

            <div class="delete-admin-panel">
              <div>
                <h3>删除管理员</h3>
                <p>输入管理员账号后执行删除。删除当前登录管理员后会自动退出登录。</p>
              </div>
              <div class="delete-admin-row">
                <el-input v-model.trim="deleteAdminId" placeholder="请输入管理员账号" clearable />
                <el-button type="danger" :loading="deleteAdminLoading" @click="handleDeleteAdmin">
                  删除
                </el-button>
              </div>
            </div>
          </el-card>

          <el-card v-else class="table-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>系统设置</span>
              </div>
            </template>
            <el-empty description="该功能待完善" />
          </el-card>
        </el-main>
      </el-container>
    </el-container>

    <el-dialog
      v-model="userDialogVisible"
      title="新增用户"
      width="460px"
      destroy-on-close
      @closed="resetUserForm"
    >
      <el-form ref="userFormRef" :model="userForm" :rules="userRules" label-position="top">
        <el-form-item label="用户账号" prop="id">
          <el-input v-model.trim="userForm.id" placeholder="请输入用户账号" clearable />
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model.trim="userForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model.trim="userForm.password" placeholder="请输入密码" type="password" show-password />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model.trim="userForm.email" placeholder="请输入邮箱" clearable />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="userSaving" @click="handleCreateUser">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rejectDialogVisible" title="拒绝原因" width="420px">
      <el-input
        v-model.trim="rejectReason"
        type="textarea"
        :rows="4"
        placeholder="请输入拒绝原因，可以为空"
      />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="reviewSaving" @click="handleRejectPhoto">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.admin-page {
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: #f3f4f6;
}

.layout-container {
  height: 100%;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  color: #fff;
  background: #111827;
}

.header h1 {
  margin: 0;
  font-size: 20px;
}

.header span {
  color: #cbd5e1;
  font-size: 13px;
}

.body-container {
  height: calc(100vh - 64px);
}

.aside {
  padding: 18px 0;
  background: #fff;
  border-right: 1px solid #e5e7eb;
}

.menu-title {
  padding: 0 20px 14px;
  color: #6b7280;
  font-size: 13px;
  font-weight: 700;
}

.menu {
  border-right: 0;
}

.main {
  padding: 24px;
  overflow: auto;
}

.welcome {
  padding: 24px;
  border-radius: 8px;
  color: #fff;
  background: linear-gradient(135deg, #2563eb, #0f766e);
}

.welcome h2 {
  margin: 0 0 8px;
  font-size: 24px;
}

.welcome p {
  margin: 0;
  color: rgba(255, 255, 255, 0.86);
}

.admin-info-card {
  margin-top: 18px;
  border-radius: 8px;
}

.table-card {
  border-radius: 8px;
}

.card-header,
.header-actions {
  display: flex;
  align-items: center;
}

.card-header {
  justify-content: space-between;
  gap: 12px;
  font-weight: 700;
}

.header-actions {
  gap: 10px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.review-thumb {
  width: 92px;
  height: 72px;
  display: block;
  border-radius: 8px;
}

.delete-admin-panel {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(280px, 420px);
  gap: 24px;
  align-items: end;
}

.delete-admin-panel h3 {
  margin: 0 0 8px;
  color: #111827;
}

.delete-admin-panel p {
  margin: 0;
  color: #6b7280;
  line-height: 1.7;
}

.delete-admin-row {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 12px;
}

@media (max-width: 760px) {
  .aside {
    display: none;
  }

  .form-grid,
  .delete-admin-panel {
    grid-template-columns: 1fr;
  }
}
</style>
