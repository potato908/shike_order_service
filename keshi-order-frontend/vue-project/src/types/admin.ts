export interface UserItem {
  id: number    // 普通用户id
  username: string    // 普通用户账号
  nickname: string    // 用户昵称
  phone: string       // 手机号
  avatar: string      // 头像
  createTime: string    // 创建时间
  lastLoginTime: string // 最后成功登录时间
  addressCount: number  // 收货地址数量
  orderCount: number  // 订单数量
  status: 0 | 1
}
         

export interface MerchantItem {
  id: number    // 商家id
  username: string    // 账号
  nickname: string    // 昵称
  phone: string   // 电话
  avatar: string    // 头像
  status: 0 | 1   // 商家状态
  shopId: number    // 店铺id
  shopName: string    // 店铺名称
  shopAvatar: string    // 店铺头像
  startDeliveryPrice: string    // 起步价
  deliveryFee: string     // 配送费
  businessStatus: 0 | 1   // 商家店铺的营业状态
  shopStatus: 0 | 1     // 店铺状态
  lastLoginTime: string   // 商家最后成功登录的时间
  createTime: string    // 商家账号的创建时间
  shopIntro?: string    // 店铺简介（详情弹窗使用）
}

export interface ShopItem {
  id: number      // 店铺 ID
  shopName: string    // 店铺名
  shopAvatar: string    // 头像
  shopIntro: string   // 简介
  startDeliveryPrice: string    // 起送价
  deliveryFee: string     // 配送费
  businessStatus: 0 | 1     // 0 打烊 1 营业中
  shopStatus: 0 | 1      // 0 禁用 1 正常
  merchantUserId: number    // 商家账号 ID
  merchantUsername: string    // 商家账号
  dishCount: number     // 在售菜品数量（可选，统计用）
  orderCount: number // 累计订单数（可选，统计用）
  createTime: string    // 创建时间
}



export interface PageResp<T> {
  records: T[]
  total: number
  pageNum: number;
  pageSize: number;
}
