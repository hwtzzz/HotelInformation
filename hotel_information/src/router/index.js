import Admin from '@/components/admin/Admin.vue'
import Audit from '@/components/admin/Audit.vue'
import Hotel from '@/components/admin/Hotel.vue'
import Region from '@/components/admin/Region.vue'
import User from '@/components/admin/User.vue'
import Worker from '@/components/admin/Worker.vue'
import AdminHome from '@/views/AdminHome.vue'
import Login from '@/views/Login.vue'
import UserHome from '@/views/UserHome.vue'
import UserIndex from '@/components/user/UserIndex.vue'
import Vue from 'vue'
import VueRouter from 'vue-router'
import ChangePassword from '@/components/ChangePassword.vue'
import WorkerManager from '@/components/worker/WorkerManager.vue'
import HotelInfo from '@/components/worker/HotelInfo.vue'
import Room from '@/components/worker/Room.vue'
import Order from '@/components/worker/Order.vue'
import Stats from '@/components/worker/Stats.vue'
import MyOrder from '@/components/user/MyOrder.vue'
import MyInfo from '@/components/user/MyInfo.vue'
import Service from '@/components/worker/Service.vue'
import ServiceOrder from '@/components/worker/ServiceOrder.vue'
import Register from '@/views/Register.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    name: '默认登录页',
    component: Login
  },
  {
    path: '/login',
    name: '登录页',
    component: Login
  },
  {
    path: '/register',
    name: '注册页',
    component: Register
  },
  {
    path: '/adminHome',
    name: '管理员和工作人员主页',
    component: AdminHome,
    redirect: '/adminHome/user',
    children: [
      {
        path: 'changePassword',
        component: ChangePassword,
        meta: {
          title: '更改密码'
        }
      },
      {
        path: 'user',
        component: User,
        meta: {
          title: '会员管理'
        }
      },
      {
        path: 'admin',
        component: Admin,
        meta: {
          title: '管理员管理'
        }
      },
      {
        path: 'worker',
        component: Worker,
        meta: {
          title: '工作人员管理'
        }
      },
      {
        path: 'region',
        component: Region,
        meta: {
          title: '地区管理'
        }
      },
      {
        path: 'hotel',
        component: Hotel,
        meta: {
          title: '酒店管理'
        }
      },
      {
        path: 'audit',
        component: Audit,
        meta: {
          title: '入驻审核'
        }
      },
      {
        path: 'workerManager',
        component: WorkerManager,
        meta: {
          title: '酒店人员管理'
        }
      },
      {
        path: 'hotelInfo',
        component: HotelInfo,
        meta: {
          title: '酒店信息维护'
        }
      },
      {
        path: 'room',
        component: Room,
        meta: {
          title: '客房管理'
        }
      },
      {
        path: 'order',
        component: Order,
        meta: {
          title: '客房订单'
        }
      },
      {
        path: 'stats',
        component: Stats,
        meta: {
          title: '数据统计'
        }
      },
      {
        path: 'service',
        component: Service,
        meta: {
          title: '服务管理'
        }
      },
      {
        path: 'serviceOrder',
        component: ServiceOrder,
        meta: {
          title: '服务订单'
        }
      },
    ]
  },
  {
    path: '/userHome',
    name: '管理员和工作人员主页',
    component: UserHome,
    redirect: '/userHome/userIndex',
    children: [
      {
        path: 'userIndex',
        component: UserIndex,
        meta: {
          title: '主页'
        }
      },
      {
        path: 'changePassword',
        component: ChangePassword,
        meta: {
          title: '更改密码'
        }
      },
      {
        path: 'myOrder',
        component: MyOrder,
        meta: {
          title: '我的订单'
        }
      },
      {
        path: 'myInfo',
        component: MyInfo,
        meta: {
          title: '我的信息'
        }
      },

    ]
  },

]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

export default router
