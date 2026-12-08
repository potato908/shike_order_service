<script setup lang="ts">
import { ref, reactive } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, type FormInstance, type FormRules } from "element-plus";
import { User, Lock } from "@element-plus/icons-vue";
import { registerApi } from "@/api/auth";

const router = useRouter();

const registerFormRef = ref<FormInstance>();
const registerForm = reactive({
  username: "",
  password: "",
  confirmPassword: "",
});

const loading = ref(false);

const rules: FormRules = {
  username: [
    { required: true, message: "请输入用户名", trigger: "blur" },
    { min: 3, max: 20, message: "长度在 3 到 20 个字符", trigger: "blur" },
  ],
  password: [
    { required: true, message: "请输入密码", trigger: "blur" },
    {
      validator: (rule, value, callback) => {
        const reg = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{6,12}$/;
        if (!reg.test(value)) {
          callback(new Error("密码必须包含大小写字母和数字，长度6-12位"));
        } else {
          callback();
        }
      },
      trigger: "blur",
    },
  ],
  confirmPassword: [
    { required: true, message: "请再次输入密码", trigger: "blur" },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error("两次输入密码不一致"));
        } else {
          callback();
        }
      },
      trigger: "blur",
    },
  ],
};

const handleRegister = async () => {
  if (!registerFormRef.value) return;
  const valid = await registerFormRef.value.validate().catch(() => false);
  if (!valid) return;

  loading.value = true;
  try {
    await registerApi({
      username: registerForm.username,
      password: registerForm.password,
      confirmPwd: registerForm.confirmPassword,
      roleCode: "USER"
    });
    ElMessage.success("注册成功，请登录");
    router.push("/login");
  } catch (err: any) {
    ElMessage.error(err?.msg || "注册失败");
  } finally {
    loading.value = false;
  }
};

const goLogin = () => {
  router.push("/login");
};
</script>

<template>
  <div class="register-page">
    <el-card class="register-card" shadow="always">
      <div class="register-title">
        <h2>欢迎注册</h2>
        <p>创建你的食刻账号</p>
      </div>

      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="rules"
        label-position="top"
        size="large"
        @keyup.enter="handleRegister"
      >
        <el-form-item label="账号" prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请设置用户名"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="密码包含大小写字母+数字，6-12位"
            :prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="再次输入密码"
            :prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            class="register-btn"
            :loading="loading"
            @click="handleRegister"
          >
            {{ loading ? "注册中..." : "注 册" }}
          </el-button>
        </el-form-item>

        <div class="register-footer">
          已有账号？
          <el-link type="primary" underline="never" @click="goLogin">
            立即登录
          </el-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>



<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-image: url("@/assets/login-bg.png");
  background-repeat: no-repeat;
  background-size: cover;
  background-position: center;
  padding: 20px;
}

.register-card {
  width: 400px;
  max-width: 100%;
  border-radius: 20px;
  padding: 32px 28px;
  background-color: rgba(255, 255, 255, 0.82);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.35);
  backdrop-filter: blur(6px);
}

.register-title {
  text-align: center;
  margin-bottom: 28px;
}

.register-title h2 {
  margin: 0 0 8px;
  font-size: 26px;
  color: #d45010;
  font-weight: 600;
}

.register-title p {
  margin: 0;
  color: #7c4224;
  font-size: 14px;
}

.register-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  border-radius: 10px;
  background-color: #f27022;
  border-color: #f27022;
}
.register-btn:hover {
  background-color: #e05f15;
  border-color: #e05f15;
}

.register-footer {
  margin-top: 16px;
  text-align: center;
  font-size: 14px;
  color: #6c381d;
}
</style>
