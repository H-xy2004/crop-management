<template>
  <div class="login-bg">
    <div class="login-box">
      <div class="login-logo">
        <div class="icon"><el-icon :size="36"><Grape /></el-icon></div>
        <h2>农作物生长状态管理系统</h2>
        <p>基于 Spring Boot + Vue.js</p>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef" @keyup.enter="handleLogin">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-button type="primary" size="large" class="login-btn" @click="handleLogin" :loading="loading">
          登 录
        </el-button>
        <div style="text-align:center;margin-top:14px;font-size:12px;color:#bbb">
          演示账号：admin / admin123
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "@/store/user";
import { login } from "@/api";
import { ElMessage } from "element-plus";

const router = useRouter();
const userStore = useUserStore();
const formRef = ref(null);
const loading = ref(false);

const form = reactive({ username: "admin", password: "admin123" });
const rules = {
  username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
};

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false);
  if (!valid) return;
  loading.value = true;
  try {
    const res = await login(form);
    if (res.code === 200) {
      userStore.setUser(res.data);
      ElMessage.success("登录成功");
      router.push("/dashboard");
    } else {
      ElMessage.error(res.msg);
    }
  } catch (e) {
    ElMessage.error("登录失败");
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.login-bg {
  height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #0f9d58, #1a73e8, #0d47a1);
  position: relative; overflow: hidden;
}
.login-bg::before {
  content: ""; position: absolute; width: 600px; height: 600px;
  border-radius: 50%; background: rgba(255,255,255,.06);
  top: -200px; right: -100px;
}
.login-bg::after {
  content: ""; position: absolute; width: 400px; height: 400px;
  border-radius: 50%; background: rgba(255,255,255,.04);
  bottom: -150px; left: -80px;
}
.login-box {
  background: #fff; border-radius: 16px; padding: 48px 40px;
  width: 400px; box-shadow: 0 20px 60px rgba(0,0,0,.3);
  position: relative; z-index: 1;
}
.login-logo { text-align: center; margin-bottom: 28px; }
.login-logo .icon {
  width: 64px; height: 64px; border-radius: 50%;
  background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
  display: inline-flex; align-items: center; justify-content: center; margin-bottom: 12px;
}
.login-logo h2 { font-size: 20px; color: #1a73e8; font-weight: 700; }
.login-logo p { font-size: 12px; color: #aaa; margin-top: 4px; }
.login-btn { width: 100%; height: 44px; font-size: 16px; letter-spacing: 4px; }
</style>
