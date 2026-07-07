import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/student/home',
    name: 'StudentHome',
    component: () => import('../views/student/Home.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/question',
    name: 'StudentQuestion',
    component: () => import('../views/student/Question.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/plan-apply',
    name: 'StudentPlanApply',
    component: () => import('../views/student/PlanApply.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/plan-my',
    name: 'StudentPlanMy',
    component: () => import('../views/student/PlanMy.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/ai-chat',
    name: 'StudentAiChat',
    component: () => import('../views/student/AiChat.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/study-record',
    name: 'StudentStudyRecord',
    component: () => import('../views/student/StudyRecord.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/wrong-question',
    name: 'StudentWrongQuestion',
    component: () => import('../views/student/WrongQuestion.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/mock-exam',
    name: 'StudentMockExam',
    component: () => import('../views/student/MockExam.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/real-question',
    name: 'StudentRealQuestion',
    component: () => import('../views/student/RealQuestion.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/video-course',
    name: 'StudentVideoCourse',
    component: () => import('../views/student/VideoCourse.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/video-player/:id',
    name: 'StudentVideoPlayer',
    component: () => import('../views/student/VideoPlayer.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/product-center',
    name: 'StudentProductCenter',
    component: () => import('../views/student/ProductCenter.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/my-order',
    name: 'StudentMyOrder',
    component: () => import('../views/student/MyOrder.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/vocab-book',
    name: 'StudentVocabBook',
    component: () => import('../views/student/VocabBook.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/daily-sentence',
    name: 'StudentDailySentence',
    component: () => import('../views/student/DailySentence.vue'),
    meta: { role: '0' }
  },
  {
    path: '/student/reading',
    name: 'StudentReading',
    component: () => import('../views/student/ReadingComprehension.vue'),
    meta: { role: '0' }
  },
  {
    path: '/teacher/home',
    name: 'TeacherHome',
    component: () => import('../views/teacher/Home.vue'),
    meta: { role: '1' }
  },
  {
    path: '/teacher/question',
    name: 'TeacherQuestion',
    component: () => import('../views/teacher/Question.vue'),
    meta: { role: '1' }
  },
  {
    path: '/teacher/plan-audit',
    name: 'TeacherPlanAudit',
    component: () => import('../views/teacher/PlanAudit.vue'),
    meta: { role: '1' }
  },
  {
    path: '/teacher/knowledge',
    name: 'TeacherKnowledge',
    component: () => import('../views/teacher/Knowledge.vue'),
    meta: { role: '1' }
  },
  {
    path: '/admin/home',
    name: 'AdminHome',
    component: () => import('../views/admin/Home.vue'),
    meta: { role: '2' }
  },
  {
    path: '/admin/user-manage',
    name: 'AdminUserManage',
    component: () => import('../views/admin/UserManage.vue'),
    meta: { role: '2' }
  },
  {
    path: '/admin/knowledge-manage',
    name: 'AdminKnowledgeManage',
    component: () => import('../views/admin/KnowledgeManage.vue'),
    meta: { role: '2' }
  },
  {
    path: '/admin/video-manage',
    name: 'AdminVideoManage',
    component: () => import('../views/admin/VideoManage.vue'),
    meta: { role: '2' }
  },
  {
    path: '/admin/system-config',
    name: 'AdminSystemConfig',
    component: () => import('../views/admin/SystemConfig.vue'),
    meta: { role: '2' }
  },
  {
    path: '/admin/resource-manage',
    name: 'AdminResourceManage',
    component: () => import('../views/admin/ResourceManage.vue'),
    meta: { role: '2' }
  },
  {
    path: '/admin/order-manage',
    name: 'AdminOrderManage',
    component: () => import('../views/admin/OrderManage.vue'),
    meta: { role: '2' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  if (to.path === '/login') {
    if (token) {
      if (role === '0') {
        next('/student/home')
      } else if (role === '1') {
        next('/teacher/home')
      } else if (role === '2') {
        next('/admin/home')
      } else {
        next()
      }
    } else {
      next()
    }
  } else {
    if (token) {
      if (to.meta.role && to.meta.role !== role) {
        // 角色不匹配，重定向到对应首页
        if (role === '0') {
          next('/student/home')
        } else if (role === '1') {
          next('/teacher/home')
        } else if (role === '2') {
          next('/admin/home')
        } else {
          next('/login')
        }
      } else {
        next()
      }
    } else {
      next('/login')
    }
  }
})

export default router