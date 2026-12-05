import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "@/store/auth";

// 页面组件导入
// dev...
import Dev from "@/views/dev.vue";
import Login from "@/views/Login.vue";
import Register from "@/views/Register.vue";

// 白名单路径
const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: "/dev",
    component: Dev
  },
  {
    path: '/login',
    component: Login
  },
  {
    path: '/register',
    component: Register
  }
]

// 创建路由
const router = createRouter({
  history: createWebHistory(),
  routes: routes
})

router.beforeEach((to, from, next) => {
  // 放到守卫内部再导入使用 store
  const authStore = useAuthStore();

  // 白名单：不需要登录就能访问
  const whiteList = ["/login", "/register"];

  // 拿到 token（你的 store 里面应该会存 token）
  const token = authStore.token || localStorage.getItem("token");

  if (whiteList.includes(to.path)) {
    // 在白名单，直接放行
    next();
  } else {
    // 不在白名单，判断有没有登录
    if (token) {
      // 有 token，放行（后面你还可以在这里加角色权限判断）
      next();
    } else {
      // 没有 token → 跳登录
      next("/login");
    }
  }
});

export default router

