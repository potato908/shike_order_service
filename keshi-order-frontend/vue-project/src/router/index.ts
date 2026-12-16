import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "@/store/auth";
import type { RouteRecordRaw } from "vue-router";

type Role = "USER" | "MERCHANT" | "ADMIN";

// 页面组件导入
// dev...
import Dev from "@/views/dev.vue";
import Login from "@/views/Login.vue";
import Register from "@/views/Register.vue";
// 用户端：店铺浏览 / 购物车 / 下单结算
import ShopList from "@/views/shop/ShopList.vue";
import ShopDetail from "@/views/shop/ShopDetail.vue";
import Cart from "@/views/cart/Cart.vue";
import Checkout from "@/views/order/Checkout.vue";
// 用户端：订单管理
import OrderList from "@/views/order/OrderList.vue";
import OrderDetail from "@/views/order/OrderDetail.vue";
// 用户端：个人中心
import UserProfile from "@/views/user/UserProfile.vue";
import AddressList from "@/views/user/AddressList.vue";
import AddressEdit from "@/views/user/AddressEdit.vue";
// 商家端
import MerchantLayout from "@/views/merchant/MerchantLayout.vue";
import MerchantShop from "@/views/merchant/Shop.vue";
import MerchantCategory from "@/views/merchant/Category.vue";
import MerchantDish from "@/views/merchant/Dish.vue";
import MerchantOrder from "@/views/merchant/Order.vue";
import MerchantStats from "@/views/merchant/Stats.vue";
// 管理员端
import AdminLayout from "@/views/admin/AdminLayout.vue";
import AdminUser from '@/views/admin/user/index.vue';
import AdminMerchant from '@/views/admin/merchant/index.vue';
import AdminShop from '@/views/admin/shop/index.vue';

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
  // ===== 用户端：店铺浏览 / 菜品 / 购物车 / 下单结算 =====
  {
    path: '/shop/list',
    name: 'ShopList',
    component: ShopList,
    meta: { role : ['USER'] }
  },
  {
    path: '/shop/:id',
    name: 'ShopDetail',
    component: ShopDetail,
    meta: { role : ['USER'] }
  },
  {
    path: '/cart',
    name: 'Cart',
    component: Cart,
    meta: { role : ['USER'] }
  },
  {
    path: '/checkout/:shopId',
    name: 'Checkout',
    component: Checkout,
    meta: { role : ['USER'] }
  },
  // ===== 用户端：订单管理 =====
  {
    path: '/order/list',
    name: 'OrderList',
    component: OrderList,
    meta: { role : ['USER'] }
  },
  {
    path: '/order/:id',
    name: 'OrderDetail',
    component: OrderDetail,
    meta: { role : ['USER'] }
  },
  // ===== 用户端：个人中心 =====
  {
    path: '/user',
    redirect: '/user/profile',
    meta: { role : ['USER'] }
  },
  {
    path: '/user/profile',
    name: 'UserProfile',
    component: UserProfile,
    meta: { role : ['USER'] }
  },
  {
    path: '/user/address',
    name: 'AddressList',
    component: AddressList,
    meta: { role : ['USER'] }
  },
  {
    path: '/user/address/new',
    name: 'AddressCreate',
    component: AddressEdit,
    meta: { role : ['USER'] }
  },
  {
    path: '/user/address/:id',
    name: 'AddressEdit',
    component: AddressEdit,
    meta: { role : ['USER'] }
  },
  // 商家端
  {
    path: '/merchant',
    component: MerchantLayout,
    redirect: '/merchant/order',
    meta: { role: ['MERCHANT'] },
    children: [
      { path: 'order', name: 'MerchantOrder', component: MerchantOrder, meta: { role: ['MERCHANT'] } },
      { path: 'dish', name: 'MerchantDish', component: MerchantDish, meta: { role: ['MERCHANT'] } },
      { path: 'category', name: 'MerchantCategory', component: MerchantCategory, meta: { role: ['MERCHANT'] } },
      { path: 'shop', name: 'MerchantShop', component: MerchantShop, meta: { role: ['MERCHANT'] } },
      { path: 'stats', name: 'MerchantStats', component: MerchantStats, meta: { role: ['MERCHANT'] } }
    ]
  },  // 管理员端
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

  try {
    const authStore = useAuthStore();
    let token: string | null = authStore.token;
    // store 没有，再去 localStorage 拿并且回填
    if (!token) {
      const localToken = localStorage.getItem("token");
      if (localToken) {
        token = localToken;
        authStore.token = localToken;
      }
    }

    if (!token) {
      console.log('无token，跳登录')
      next("/login");
      return;
    }

    // 没有用户信息，拉取（里面会带上token请求后端）
    if (!authStore.userInfo.id) {
      console.log('开始拉取用户信息')
      await authStore.fetchUserInfo();
      console.log('拉取用户信息完成')
    }

    // ========== 角色校验 ==========
    const needRoles = to.meta.role as Role[] | undefined;
    if (needRoles) {
      const userRoleList = authStore.userInfo.roleCodeList;
      const hasPermission = needRoles.some(r => userRoleList.includes(r));
      if (!hasPermission) {
        console.log('角色不匹配，跳回角色首页')
        const home = userRoleList.includes('ADMIN')
          ? '/admin'
          : userRoleList.includes('MERCHANT')
            ? '/merchant'
            : '/shop/list'
        next(home);
        return;
      }
    }

    console.log('放行', to.path)
    next();
  } catch (err) {
    console.error('守卫异常', err)
    localStorage.removeItem("token");
    next("/login");
    return;
  }
})


export default router

