import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "@/store/auth";
import type { RouteRecordRaw } from "vue-router";

type Role = "USER" | "MERCHANT" | "ADMIN";

// 页面组件导入
// dev...
import Dev from "@/views/dev.vue";
import Login from "@/views/Login.vue";
import Register from "@/views/Register.vue";
// 用户端：购物车
import Cart from "@/views/cart/Cart.vue";
// 用户端：订单管理
import OrderList from "@/views/order/OrderList.vue";
import OrderDetail from "@/views/order/OrderDetail.vue";
// 用户端：个人中心
import UserProfile from "@/views/user/UserProfile.vue";
import AddressList from "@/views/user/AddressList.vue";
import AddressEdit from "@/views/user/AddressEdit.vue";
// 管理员端
import AdminLayout from "@/views/admin/AdminLayout.vue";
import AdminUser from '@/views/admin/user/index.vue';
import AdminMerchant from '@/views/admin/merchant/index.vue';
import AdminShop from '@/views/admin/shop/index.vue';
import AdminOrder from '@/views/admin/order/index.vue';

// 白名单路径
const routes: RouteRecordRaw[] = [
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
  // ===== 用户端：购物车 =====
  {
    path: '/cart',
    name: 'Cart',
    component: Cart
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
  },
  // 管理员端
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/user',
    meta: { role: ['ADMIN'] },
    children: [
      {
        path: 'user',
        name: 'AdminUser',
        component: AdminUser,
        meta: { role: ['ADMIN'] }
      },
      {
        path: 'merchant',
        name: 'AdminMerchant',
        component: AdminMerchant,
        meta: { role: ['ADMIN'] }
      },
      {
        path: 'shop',
        name: 'AdminShop',
        component: AdminShop,
        meta: { role: ['ADMIN'] }
      },
      {
        path: 'order',
        name: 'AdminOrder',
        component: AdminOrder,
        meta: { role: ['ADMIN'] }
      }
    ]
  }
]

// 创建路由
const router = createRouter({
  history: createWebHistory(),
  routes: routes
})

router.beforeEach(async (to, from, next) => {
  console.log('【路由守卫】to.path = ', to.path)
  const whiteList = ["/login", "/register"];
  if (to.path === '/') {
    console.log('命中根路径，跳 login')
    next('/login')
    return
  }
  if (whiteList.includes(to.path)) {
    console.log('白名单放行', to.path)
    next();
    return;
  }

  let token: string | null = null;
  try {
    const authStore = useAuthStore();
    token = authStore.token;
    if (!token) {
      token = localStorage.getItem("token");
    }

    if (!token) {
      console.log('无token，跳登录')
      next("/login");
      return;
    }

    if (!authStore.userInfo.id) {
      console.log('开始拉取用户信息')
      await authStore.fetchUserInfo();
      console.log('拉取用户信息完成')
    }

    const needRoles = to.meta.role as Role[] | undefined;
    if (needRoles) {
      const userRoleList = authStore.userInfo.roleCodeList;
      const hasPermission = needRoles.some((r) => userRoleList.includes(r));
      if (!hasPermission) {
        console.log('角色不匹配，回到根')
        next("/");
        return;
      }
    }
    console.log('放行', to.path)
  } catch (err) {
    console.error('守卫异常', err)
    localStorage.removeItem("token");
    next("/login");
    return;
  }

  next();
});




export default router

