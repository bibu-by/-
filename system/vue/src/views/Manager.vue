<template>
  <div class="manager-container">
    <!-- 顶部导航栏 -->
    <div class="header">
      <div class="header-left">
        <img src="@/assets/imgs/logo.png" alt="Logo" class="logo">
        <div class="system-name">教学排课管理系统</div>
      </div>
      <div class="header-right">
        <div class="user-info">
          <img class="user-avatar"
            :src="data.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="用户头像">
          <span class="user-name">{{ data.user.name }}</span>
        </div>
      </div>
    </div>

    <div class="main-content">
      <!-- 左侧菜单栏 -->
      <div class="sidebar">
        <el-menu router :default-active="router.currentRoute.value.path" :default-openeds="['2', '3']"
          class="side-menu">
          <!-- 管理员菜单 -->
          <template v-if="data.user.role === 'ADMIN'">
            <el-menu-item index="/manager/home" class="menu-item-home">
              <el-icon>
                <HomeFilled />
              </el-icon>
              <span>系统首页</span>
            </el-menu-item>

            <div class="menu-divider"></div>

            <el-sub-menu index="2">
              <template #title>
                <el-icon>
                  <User />
                </el-icon>
                <span>用户管理</span>
              </template>
              <el-menu-item index="/manager/admin">
                <span class="sub-menu-dot">•</span>
                <span>用户信息</span>
              </el-menu-item>
              <el-menu-item index="/manager/student-manage">
                <span class="sub-menu-dot">•</span>
                <span>学生管理</span>
              </el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="3">
              <template #title>
                <el-icon>
                  <Memo />
                </el-icon>
                <span>基础数据</span>
              </template>
              <el-menu-item index="/manager/teacher-manage">
                <span class="sub-menu-dot">•</span>
                <span>教师管理</span>
              </el-menu-item>
              <el-menu-item index="/manager/textbook-manage">
                <span class="sub-menu-dot">•</span>
                <span>教材管理</span>
              </el-menu-item>
              <el-menu-item index="/manager/class-manage">
                <span class="sub-menu-dot">•</span>
                <span>班级管理</span>
              </el-menu-item>
              <el-menu-item index="/manager/classroom-manage">
                <span class="sub-menu-dot">•</span>
                <span>教室管理</span>
              </el-menu-item>
            </el-sub-menu>

            <el-sub-menu index="4">
              <template #title>
                <el-icon>
                  <Calendar />
                </el-icon>
                <span>排课管理</span>
              </template>
              <el-menu-item index="/manager/smart-scheduling">
                <span class="sub-menu-dot">•</span>
                <span>智能排课</span>
              </el-menu-item>
              <el-menu-item index="/manager/timetable-manage">
                <span class="sub-menu-dot">•</span>
                <span>课表查询</span>
              </el-menu-item>
              <el-menu-item index="/manager/class-assignment">
                <span class="sub-menu-dot">•</span>
                <span>班级分班</span>
              </el-menu-item>
              <el-menu-item index="/manager/classroom-application">
                <span class="sub-menu-dot">•</span>
                <span>教室申请</span>
              </el-menu-item>
            </el-sub-menu>

            <div class="menu-divider"></div>

            <el-menu-item index="/manager/person">
              <el-icon>
                <User />
              </el-icon>
              <span>个人资料</span>
            </el-menu-item>
            <el-menu-item index="/manager/password">
              <el-icon>
                <Lock />
              </el-icon>
              <span>修改密码</span>
            </el-menu-item>
          </template>

          <!-- 所有角色都有的退出菜单 -->
          <el-menu-item index="login" @click="logout" class="logout-menu">
            <el-icon>
              <SwitchButton />
            </el-icon>
            <span>退出系统</span>
          </el-menu-item>
        </el-menu>
      </div>

      <!-- 右侧内容区域 -->
      <div class="content-area">
        <router-view @updateUser="updateUser" />
      </div>
    </div>

  </div>
</template>

<script setup>
import { reactive } from "vue";
import { HomeFilled, Memo, User, Lock, SwitchButton, Operation } from "@element-plus/icons-vue";
import router from "@/router";
import { ElMessage } from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}')
})

if (!data.user?.id) {
  ElMessage.error('请登录！')
  router.push('/login')
}

const updateUser = () => {
  data.user = JSON.parse(localStorage.getItem('system-user') || '{}')
}

const logout = () => {
  ElMessage.success('退出成功')
  localStorage.removeItem('system-user')
  localStorage.removeItem('token')
  router.push('/')
}
</script>

<style scoped>
/* 容器 */
.manager-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

/* 顶部导航栏 */
.header {
  height: 60px;
  background: linear-gradient(135deg, #5B9BD5 0%, #8FC5E9 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: relative;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: white;
  padding: 4px;
}

.system-name {
  font-size: 20px;
  font-weight: 600;
  color: white;
  letter-spacing: 1px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.2);
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 2px solid white;
}

.user-name {
  color: white;
  font-size: 14px;
  font-weight: 500;
}

/* 主内容区 */
.main-content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

/* 左侧菜单栏 */
.sidebar {
  width: 220px;
  background: white;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
  overflow-y: auto;
  padding: 12px 0;
}

.side-menu {
  border: none;
  background: white;
}

/* 菜单分隔线 */
.menu-divider {
  height: 1px;
  background: #f0f2f5;
  margin: 12px 16px;
}

/* 菜单项样式 */
.side-menu :deep(.el-menu-item) {
  height: 44px;
  line-height: 44px;
  margin: 4px 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
  font-size: 14px;
}

.side-menu :deep(.el-menu-item:hover) {
  background-color: #f5f7fa;
  color: #5B9BD5;
}

.side-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, rgba(91, 155, 213, 0.12) 0%, rgba(143, 197, 233, 0.12) 100%);
  color: #5B9BD5;
  font-weight: 600;
  box-shadow: 0 2px 4px rgba(91, 155, 213, 0.1);
}

/* 系统首页特别样式 */
.menu-item-home.is-active {
  background: linear-gradient(135deg, rgba(91, 155, 213, 0.15) 0%, rgba(143, 197, 233, 0.15) 100%);
}

/* 子菜单样式 */
.side-menu :deep(.el-sub-menu__title) {
  height: 44px;
  line-height: 44px;
  margin: 4px 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
  font-size: 14px;
  font-weight: 500;
}

.side-menu :deep(.el-sub-menu__title:hover) {
  background-color: #f5f7fa;
  color: #5B9BD5;
}

.side-menu :deep(.el-sub-menu.is-opened) .el-sub-menu__title {
  color: #5B9BD5;
}

/* 子菜单项 */
.side-menu :deep(.el-menu .el-menu-item) {
  padding-left: 48px !important;
  min-width: auto;
  height: 40px;
  line-height: 40px;
}

.sub-menu-dot {
  display: inline-block;
  margin-right: 8px;
  color: #5B9BD5;
  font-size: 18px;
  font-weight: bold;
}

/* 退出菜单样式 */
.logout-menu {
  margin-top: 16px !important;
  border-top: 1px solid #f0f2f5;
  padding-top: 12px !important;
  color: #f56c6c !important;
}

.logout-menu:hover {
  background-color: #fef0f0 !important;
  color: #f56c6c !important;
}

/* 右侧内容区域 */
.content-area {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #f5f7fa;
}

/* 表格样式优化 */
:deep(th) {
  color: #333;
  font-weight: 600;
  background-color: #fafafa !important;
}

:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.el-table__header) {
  border-radius: 8px 8px 0 0;
}

/* 卡片样式 */
:deep(.card) {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

/* 滚动条样式 */
.sidebar::-webkit-scrollbar,
.content-area::-webkit-scrollbar {
  width: 6px;
}

.sidebar::-webkit-scrollbar-thumb,
.content-area::-webkit-scrollbar-thumb {
  background-color: #ddd;
  border-radius: 3px;
}

.sidebar::-webkit-scrollbar-thumb:hover,
.content-area::-webkit-scrollbar-thumb:hover {
  background-color: #ccc;
}
</style>