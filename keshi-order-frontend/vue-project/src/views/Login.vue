<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useAuthStore } from '@/store/auth'
import { loginApi } from '@/api/auth'

const router = useRouter();
const authStore = useAuthStore();

// 表单引用与数据
const loginFormRef = ref<FormInstance>()
const loginForm = reactive({
  username: '',
  password: '',
});

// 记住我（演示用，可对接本地存储）
const remember = ref(false);

// 页面加载，读取记住的用户名
const savedName = localStorage.getItem("rememberUsername");
if (savedName) {
  loginForm.username = savedName;
  remember.value = true;
}

// 按钮 loading
const loading = ref(false);

// 校验规则
const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        // 正则：同时包含大写、小写、数字，长度 6~12
        const reg = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{6,12}$/
        if (!reg.test(value)) {
          callback(new Error('密码必须包含大小写字母和数字，长度6-12位'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ],
}

// 根据角色跳转对应首页
const redirectByRole = (roleCodeList: string[]) => {
  if (roleCodeList.includes('ADMIN')) return '/admin';
  if (roleCodeList.includes('MERCHANT')) return '/merchant';
  return '/user';
}

// 提交登录
const handleLogin = async () => {
  // 表单校验
  if (!loginFormRef.value) return;
  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return;

    loading.value = true
    try {
      // 调用登录接口（按你后端返回结构调整）
      const res = await loginApi({
        username: loginForm.username,
        password: loginForm.password,
      })

      // 保存 token + 用户信息到 Pinia（内部也会写 localStorage）
      authStore.setUserInfo({
        token: res.token,
        userInfo: {
          id: res.id,
          username: res.username,
          nickname: res.nickname,
          phone: res.phone,
          avatar: res.avatar,
          roleCodeList: res.roleCodeList
        }
      });

      // 记住我逻辑
      if (remember.value) {
        localStorage.setItem("rememberUsername", loginForm.username);
      } else {
        localStorage.removeItem("rememberUsername");
      }

      ElMessage.success('登录成功');

      // 按角色跳转
      // router.push(redirectByRole(res.roleCodeList))
      router.push('/dev');
    } catch (err: any) {
      // 拦截器已统一提示，这里可补充页面级处理
      ElMessage.error(err?.msg || '登录失败，请检查账号密码');
    } finally {
      loading.value = false;
    }
  })
}

// 跳转注册页
const goRegister = () => {
  router.push('/register');
}
</script>

<template>
  <div class="login-page">
    <el-card class="login-card" shadow="always">
      <!-- 标题 -->
      <div class="login-title">
        <h2>欢迎登录</h2>
        <p>请输入你的账号信息</p>
      </div>

      <!-- 登录表单 -->
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="rules"
        label-position="top"
        size="large"
        @keyup.enter="handleLogin"
      >
        <!-- 账号 -->
        <el-form-item label="账号" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>

        <!-- 密码 -->
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>

        <!-- 记住我 / 忘记密码（可选） -->
        <div class="login-extra">
          <el-checkbox v-model="remember">记住我</el-checkbox>
          <el-link type="primary" underline="never">忘记密码？</el-link>
        </div>

        <!-- 登录按钮 -->
        <el-form-item>
          <el-button
            type="primary"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>

        <!-- 跳转注册 -->
        <div class="login-footer">
          还没有账号？
          <el-link type="primary" underline="never" @click="goRegister">
            立即注册
          </el-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
/* 全屏背景 */
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-image: url('@/assets/login-bg.png');
  background-repeat: no-repeat;
  background-size: cover;
  background-position: center;
  padding: 20px;
}

.login-card {
  /* 删掉 left:-250px，恢复居中 */
  width: 400px;
  max-width: 100%;
  border-radius: 20px;
  padding: 32px 28px;
  /* 半透明白，柔和贴合橙色背景 */
  background-color: rgba(255, 255, 255, 0.82);
  /* 柔和阴影，不重 */
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.35);
  backdrop-filter: blur(6px);
}

.login-title {
  text-align: center;
  margin-bottom: 28px;
}

.login-title h2 {
  margin: 0 0 8px;
  font-size: 26px;
  color: #d45010; /* 暖橙色，和背景色调呼应 */
  font-weight: 600;
}

.login-title p {
  margin: 0;
  color: #7c4224;
  font-size: 14px;
}

.login-extra {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  border-radius: 10px;
  /* 按钮改成和画面协调的暖橙 */
  background-color: #f27022;
  border-color: #f27022;
}
.login-btn:hover {
  background-color: #e05f15;
  border-color: #e05f15;
}

.login-footer {
  margin-top: 16px;
  text-align: center;
  font-size: 14px;
  color: #6c381d;
}

</style>
