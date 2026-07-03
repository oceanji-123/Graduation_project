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
    path: '/admin/home',
    name: 'AdminHome',
    component: () => import('../views/admin/Home.vue')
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
      next()
    } else {
      next('/login')
    }
  }
})

export default router