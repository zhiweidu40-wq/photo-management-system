<script>
import { ElMessage, ElMessageBox } from "element-plus"
import { useAuthStore } from "../stores/auth"
import request, { getErrorMessage } from "../utils/request"

export default {
  name: "UserHome",
  setup() {
    return {
      authStore: useAuthStore()
    }
  },
  data() {
    return {
      loading: false,
      saving: false,
      photoLoading: false,
      uploadLoading: false,
      deletePhotoLoading: false,
      chatLoading: false,
      chatQuestion: "",
      chatAnswer: "",
      userInfo: {
        id: "",
        username: "",
        email: ""
      },
      userForm: {
        username: "",
        email: ""
      },
      photos: [],
      rules: {
        username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
        email: [{ required: true, message: "请输入邮箱", trigger: "blur" }]
      }
    }
  },
  created() {
    this.fetchUserInfo()
    this.fetchMyPhotos()
  },
  methods: {
    fillUserForm() {
      this.userForm = {
        username: this.userInfo.username,
        email: this.userInfo.email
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
    async fetchUserInfo() {
      this.loading = true

      try {
        const { data } = await request.get("/user/toUserMain")

        if (!data.success) {
          ElMessage.error(data.message || "用户信息查询失败")
          await this.handleLogout()
          return
        }

        this.userInfo = {
          id: data.id || "",
          username: data.username || "",
          email: data.email || ""
        }
        this.fillUserForm()
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "用户信息查询失败"))
        await this.handleLogout()
      } finally {
        this.loading = false
      }
    },
    async fetchMyPhotos() {
      this.photoLoading = true

      try {
        const { data } = await request.get("/photo/my")

        if (!data.success) {
          ElMessage.error(data.message || "照片查询失败")
          return
        }

        this.photos = Array.isArray(data.photos) ? data.photos : []
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "照片查询失败"))
      } finally {
        this.photoLoading = false
      }
    },
    async handleUploadPhoto(options) {
      this.uploadLoading = true

      try {
        const formData = new FormData()
        formData.append("file", options.file)

        const { data } = await request.post("/photo/upload", formData, {
          headers: {
            "Content-Type": "multipart/form-data"
          }
        })

        if (!data.success) {
          const message = data.message || "照片上传失败"
          ElMessage.error(message)
          options.onError?.(new Error(message))
          return
        }

        ElMessage.success(data.message || "上传成功，等待管理员审核")
        options.onSuccess?.(data)
        await this.fetchMyPhotos()
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "照片上传失败"))
        options.onError?.(error)
      } finally {
        this.uploadLoading = false
      }
    },
    async handleDeletePhoto(photo) {
      try {
        await ElMessageBox.confirm(`确定删除照片 ${photo.photoName || photo.id} 吗？`, "删除照片", {
          confirmButtonText: "删除",
          cancelButtonText: "取消",
          type: "warning"
        })
      } catch (error) {
        return
      }

      this.deletePhotoLoading = true

      try {
        const { data } = await request.delete("/photo/user/delete", {
          params: {
            id: photo.id
          }
        })

        if (!data.success) {
          ElMessage.error(data.message || "照片删除失败")
          return
        }

        ElMessage.success(data.message || "照片删除成功")
        await this.fetchMyPhotos()
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "照片删除失败"))
      } finally {
        this.deletePhotoLoading = false
      }
    },
    async handleUpdateUser() {
      const valid = await this.$refs.userFormRef.validate().catch(() => false)

      if (!valid) {
        return
      }

      this.saving = true

      try {
        const { data } = await request.put("/user/updateById", {
          username: this.userForm.username,
          email: this.userForm.email
        })

        if (!data.success) {
          ElMessage.error(data.message || "用户信息修改失败")
          return
        }

        ElMessage.success(data.message || "用户信息修改成功")
        await this.fetchUserInfo()
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "用户信息修改失败"))
      } finally {
        this.saving = false
      }
    },
    async handleAskAssistant() {
      const question = this.chatQuestion.trim()
      if (!question) {
        ElMessage.warning("请输入问题")
        return
      }

      this.chatLoading = true

      try {
        const { data } = await request.post("/chat/ask", {
          message: question
        })

        if (!data.success) {
          ElMessage.error(data.message || "智能问答请求失败")
          return
        }

        this.chatAnswer = data.answer || "暂无回答"
      } catch (error) {
        ElMessage.error(getErrorMessage(error, "智能问答请求失败"))
      } finally {
        this.chatLoading = false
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
  <div class="user-page">
    <el-container class="user-layout">
      <el-header class="user-header">
        <div>
          <h1>照片管理系统</h1>
          <span>用户中心</span>
        </div>
        <el-button type="primary" plain @click="handleLogout">退出登录</el-button>
      </el-header>

      <el-main class="user-main">
        <section class="profile-card" v-loading="loading">
          <div class="avatar">U</div>
          <div>
            <h2>欢迎使用照片管理系统</h2>
            <p>当前登录用户账号：{{ userInfo.id || "-" }}</p>
          </div>
        </section>

        <el-card class="info-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>我的信息</span>
              <el-button type="primary" link @click="fetchUserInfo">刷新</el-button>
            </div>
          </template>

          <el-descriptions :column="3" border>
            <el-descriptions-item label="用户ID">
              {{ userInfo.id || "-" }}
            </el-descriptions-item>
            <el-descriptions-item label="用户名">
              {{ userInfo.username || "-" }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              {{ userInfo.email || "-" }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card class="info-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>我的信息更新</span>
            </div>
          </template>

          <el-form ref="userFormRef" :model="userForm" :rules="rules" label-position="top">
            <div class="form-grid">
              <el-form-item label="用户名" prop="username">
                <el-input v-model.trim="userForm.username" placeholder="请输入用户名" clearable />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model.trim="userForm.email" placeholder="请输入邮箱" clearable />
              </el-form-item>
            </div>
            <el-button type="primary" :loading="saving" @click="handleUpdateUser">
              保存修改
            </el-button>
          </el-form>
        </el-card>

        <el-card class="info-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>智能问答</span>
              <el-button type="primary" :loading="chatLoading" @click="handleAskAssistant">发送</el-button>
            </div>
          </template>

          <div class="chat-box">
            <el-input
              v-model.trim="chatQuestion"
              type="textarea"
              :rows="4"
              placeholder="请输入你想咨询的问题"
              @keyup.ctrl.enter="handleAskAssistant"
            />
            <div v-if="chatAnswer" class="chat-answer">
              <strong>回答</strong>
              <p>{{ chatAnswer }}</p>
            </div>
          </div>
        </el-card>

        <el-card class="info-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>我的照片</span>
              <div class="photo-actions">
                <el-button type="primary" link @click="fetchMyPhotos">刷新</el-button>
                <el-upload
                  accept="image/*"
                  :show-file-list="false"
                  :http-request="handleUploadPhoto"
                  :disabled="uploadLoading"
                >
                  <el-button type="primary" :loading="uploadLoading">上传照片</el-button>
                </el-upload>
              </div>
            </div>
          </template>

          <div v-loading="photoLoading">
            <el-empty v-if="photos.length === 0" description="暂无通过审核的照片" />
            <section v-else class="photo-grid">
              <article v-for="item in photos" :key="item.id" class="photo-item">
                <el-image
                  class="photo-image"
                  :src="getPhotoUrl(item)"
                  :preview-src-list="[getPhotoUrl(item)]"
                  fit="cover"
                />
                <div class="photo-meta">
                  <div>
                    <strong>{{ item.photoName || "未命名照片" }}</strong>
                    <span>{{ formatFileSize(item.photoSize) }}</span>
                  </div>
                  <el-button
                    type="danger"
                    link
                    :loading="deletePhotoLoading"
                    @click="handleDeletePhoto(item)"
                  >
                    删除
                  </el-button>
                </div>
              </article>
            </section>
          </div>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<style scoped>
.user-page {
  width: 100vw;
  min-height: 100vh;
  background: #f3f4f6;
}

.user-layout {
  min-height: 100vh;
}

.user-header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #fff;
  background: #0f172a;
}

.user-header h1 {
  margin: 0;
  font-size: 20px;
}

.user-header span {
  color: #cbd5e1;
  font-size: 13px;
}

.user-main {
  padding: 24px;
}

.profile-card {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 28px;
  border-radius: 8px;
  color: #fff;
  background: linear-gradient(135deg, #2563eb, #059669);
}

.avatar {
  width: 64px;
  height: 64px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  color: #2563eb;
  font-size: 28px;
  font-weight: 800;
  background: #fff;
}

.profile-card h2 {
  margin: 0 0 8px;
  font-size: 24px;
}

.profile-card p {
  margin: 0;
  color: rgba(255, 255, 255, 0.86);
}

.info-card {
  margin-top: 18px;
  border-radius: 8px;
}

.card-header,
.photo-actions {
  display: flex;
  align-items: center;
}

.card-header {
  justify-content: space-between;
  gap: 12px;
  font-weight: 700;
}

.photo-actions {
  gap: 10px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.chat-box {
  display: grid;
  gap: 14px;
}

.chat-answer {
  padding: 14px;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  background: #eff6ff;
}

.chat-answer strong {
  display: block;
  margin-bottom: 8px;
  color: #1d4ed8;
}

.chat-answer p {
  margin: 0;
  color: #111827;
  line-height: 1.8;
  white-space: pre-wrap;
}

.photo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 16px;
}

.photo-item {
  overflow: hidden;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
}

.photo-image {
  width: 100%;
  height: 150px;
  display: block;
}

.photo-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 12px;
}

.photo-meta div {
  min-width: 0;
  display: grid;
  gap: 4px;
}

.photo-meta strong {
  color: #111827;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.photo-meta span {
  color: #6b7280;
  font-size: 13px;
}

@media (max-width: 760px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .card-header {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
