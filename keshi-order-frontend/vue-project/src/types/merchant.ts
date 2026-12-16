// 商家端类型定义：字段与后端 VO/DTO 保持一致
export interface PageResult<T> {
  records: T[]
  total: number
  pageNum: number
  pageSize: number
}

export interface ShopVO {
  id: string
  shopName: string
  shopAvatar?: string | null
  startDeliveryPrice: number
  deliveryFee: number
  shopIntro?: string | null
  businessStatus: number
  shopStatus: number
  createTime?: string
  updateTime?: string
}

export interface ShopDTO {
  shopName: string
  shopAvatar?: string | null
  startDeliveryPrice: number
  deliveryFee: number
  shopIntro?: string | null
}

export interface DishCategoryVO {
  id: string
  categoryName: string
  sort: number
  dishCount: number
  createTime?: string
}

export interface DishCategoryDTO {
  categoryName: string
  sort: number
}

export interface DishVO {
  id: string
  categoryId: string
  categoryName?: string
  dishName: string
  dishImg?: string | null
  price: number
  stock: number
  dishDesc?: string | null
  isSale: number
  createTime?: string
}

export interface DishDTO {
  categoryId: string | number
  dishName: string
  dishImg?: string | null
  price: number
  stock: number
  dishDesc?: string | null
  isSale: number
}

export interface OrderItemVO {
  dishName: string
  dishImg?: string | null
  dishPrice: number
  dishNum: number
  subAmount: number
}

export interface OrderListVO {
  id: string
  orderNo: string
  receiverName: string
  receiverPhone: string
  addressDetail: string
  totalAmount: number
  deliveryFee: number
  payAmount: number
  payStatus: number
  orderStatus: number
  createTime: string
  shopName?: string
}

export interface OrderDetailVO extends OrderListVO {
  refuseReason?: string | null
  payTime?: string | null
  acceptTime?: string | null
  finishTime?: string | null
  items: OrderItemVO[]
  userId: string
  shopId: string
}

export interface StatsOverviewVO {
  todayOrderCount: number
  todayTurnover: number
  pendingCount: number
  totalOrderCount: number
}

export interface TrendPointVO {
  date: string
  orderCount: number
  turnover: number
}

export interface TopDishVO {
  dishName: string
  dishNum: number
  amount: number
}
