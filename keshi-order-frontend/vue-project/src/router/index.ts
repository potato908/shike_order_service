import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "@/store/auth";

// 页面组件导入
// dev...
import Dev from "@/views/dev.vue";
import Login from "@/views/Login.vue";
import Register from "@/views/Register.vue";
// 用户端：订单管理
import OrderList from "@/views/order/OrderList.vue";
import OrderDetail from "@/views/order/OrderDetail.vue";
// 用户端：个人中心
import UserProfile from "@/views/user/UserProfile.vue";
import AddressList from "@/views/user/AddressList.vue";
import AddressEdit from "@/views/user/AddressEdit.vue";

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
  },
  // ===== 用户端：订单管理 =====
  {
    path: '/order/list',
    name: 'OrderList',
    component: OrderList
  },
  {
    path: '/order/:id',
    name: 'OrderDetail',
    component: OrderDetail
  },
  // ===== 用户端：个人中心 =====
  {
    path: '/user',
    redirect: '/user/profile'
  },
  {
    path: '/user/profile',
    name: 'UserProfile',
    component: UserProfile
  },
  {
    path: '/user/address',
    name: 'AddressList',
    component: AddressList
  },
  {
    path: '/user/address/new',
    name: 'AddressCreate',
    component: AddressEdit
  },
  {
    path: '/user/address/:id',
    name: 'AddressEdit',
    component: AddressEdit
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

