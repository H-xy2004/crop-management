<template>
  <div class="layout">
    <!-- Sidebar -->
    <div class="sidebar">
      <div class="sidebar-head">
        <div class="logo"><el-icon :size="28"><Grape /></el-icon></div>
        <h2>农作物生长管理系统</h2>
      </div>
      <el-menu :default-active="route.path" router background-color="#1a1a2e" text-color="rgba(255,255,255,.65)" active-text-color="#fff">
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon><span>系统首页</span>
        </el-menu-item>
        <el-menu-item index="/field">
          <el-icon><MapLocation /></el-icon><span>农田管理</span>
        </el-menu-item>
        <el-menu-item index="/growth">
          <el-icon><DataLine /></el-icon><span>作物生长记录</span>
        </el-menu-item>
        <el-menu-item index="/pest">
          <el-icon><WarningFilled /></el-icon><span>病虫害预警</span>
        </el-menu-item>
        <el-menu-item index="/visual">
          <el-icon><TrendCharts /></el-icon><span>数据可视化</span>
        </el-menu-item>
        <el-menu-item index="/user" v-if="userStore.role === '管理员'">
          <el-icon><UserFilled /></el-icon><span>用户管理</span>
        </el-menu-item>
      </el-menu>
    </div>

    <!-- Right -->
    <div class="right">
      <div class="topbar">
        <span class="title">{{ pageTitle }}</span>
        <div class="user-area">
          <el-avatar :size="32" style="background:#1a73e8">{{ userStore.realName?.[0] || "U" }}</el-avatar>
          <span class="name">{{ userStore.realName || userStore.username }}</span>
          <span class="role-tag">{{ userStore.role }}</span>
          <el-button type="danger" size="small" plain @click="handleLogout">退出</el-button>
        </div>
      </div>
      <div class="main">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useUserStore } from "@/store/user";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const titles = {
  "/dashboard": "系统首页",
  "/field": "农田管理",
  "/growth": "作物生长记录管理",
  "/pest": "病虫害预警管理",
  "/visual": "数据可视化",
  "/user": "用户管理",
};
const pageTitle = computed(() => titles[route.path] || "系统首页");

function handleLogout() {
  userStore.logout();
  router.push("/login");
}
</script>

<style scoped>
.layout { display: flex; height: 100vh; }
.sidebar {
  width: 230px; background: #1a1a2e; color: #fff;
  display: flex; flex-direction: column; flex-shrink: 0; overflow-y: auto;
}
.sidebar-head {
  padding: 22px 18px; text-align: center;
  border-bottom: 1px solid rgba(255,255,255,.08);
}
.sidebar-head .logo { margin-bottom: 6px; }
.sidebar-head h2 { font-size: 14px; font-weight: 600; color: #e0e0e0; letter-spacing: 1px; }
.sidebar .el-menu { border-right: none; }
.sidebar .el-menu-item { margin: 2px 8px; border-radius: 8px; }
.sidebar .el-menu-item.is-active { background: rgba(26,115,232,.25) !important; font-weight: 600; }
.right { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.topbar {
  height: 54px; background: #fff; display: flex; align-items: center;
  justify-content: space-between; padding: 0 24px;
  border-bottom: 1px solid #eee; flex-shrink: 0;
}
.topbar .title { font-size: 16px; font-weight: 700; color: #1a1a2e; }
.user-area { display: flex; align-items: center; gap: 10px; }
.user-area .name { font-size: 13px; color: #666; }
.role-tag {
  font-size: 11px; padding: 2px 8px; border-radius: 4px;
  background: #e3f2fd; color: #1565c0;
}
.main { flex: 1; overflow-y: auto; background: #f0f2f5; padding: 20px; }
</style>
