import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/login',
    },
    {
      path: '/manager',
      component: () => import('@/views/Manager.vue'),
      redirect: '/manager/home',
      children: [
        { path: 'person', component: () => import('@/views/manager/Person.vue') },
        { path: 'password', component: () => import('@/views/manager/Password.vue') },
        { path: 'home', component: () => import('@/views/manager/Home.vue') },
        { path: 'admin', component: () => import('@/views/manager/Admin.vue') },
        { path: 'teacher-manage', component: () => import('@/views/manager/TeacherManage.vue') },
        { path: 'textbook-manage', component: () => import('@/views/manager/TextbookManage.vue') },
        { path: 'class-manage', name: 'ClassManage', component: () => import('../views/manager/ClassManage.vue') },
        { path: 'student-manage', component: () => import('@/views/StudentManage.vue') },
        { path: 'class-assignment', name: 'ClassAssignment', component: () => import('../views/manager/ClassAssignment.vue') },
        { path: 'classroom-manage', name: 'ClassroomManage', component: () => import('../views/manager/ClassroomManage.vue') },
        { path: 'smart-scheduling', name: 'SmartScheduling', component: () => import('@/views/manager/SmartScheduling.vue') },
        { path: 'timetable-manage', name: 'TimetableManage', component: () => import('@/views/manager/TimetableManage.vue') },
        { path: 'classroom-application', name: 'ClassroomApplicationManage', component: () => import('@/views/manager/ClassroomApplicationManage.vue') },
      ]
    },
    {
      path: '/student',
      component: () => import('@/views/student/StudentPortal.vue'),
      redirect: '/student/home',
      children: [
        { path: 'home', component: () => import('@/views/student/StudentHome.vue') },
        { path: 'info', component: () => import('@/views/student/StudentInfo.vue') },
        { path: 'timetable', component: () => import('@/views/student/StudentTimetable.vue') },
        { path: 'classroom-application', component: () => import('@/views/student/ClassroomApplication.vue') },
        { path: 'password', component: () => import('@/views/student/StudentPassword.vue') },
      ]
    },
    {
      path: '/teacher',
      component: () => import('@/views/teacher/TeacherPortal.vue'),
      redirect: '/teacher/home',
      children: [
        { path: 'home', component: () => import('@/views/teacher/TeacherHome.vue') },
        { path: 'info', component: () => import('@/views/teacher/TeacherInfo.vue') },
        { path: 'timetable', component: () => import('@/views/teacher/TeacherTimetable.vue') },
        { path: 'schedule', component: () => import('@/views/teacher/TeacherSchedule.vue') },
        { path: 'students', component: () => import('@/views/teacher/TeacherStudents.vue') },
        { path: 'password', component: () => import('@/views/teacher/TeacherPassword.vue') },
      ]
    },
    { path: '/login', component: () => import('@/views/Login.vue') },
    { path: '/register', component: () => import('@/views/Register.vue') },
  ]
})

router.beforeEach((to, from, next) => {
  const publicPaths = ['/login', '/register']
  if (publicPaths.includes(to.path)) {
    return next()
  }

  const userStr = localStorage.getItem('system-user')
  if (!userStr) {
    return next('/login')
  }

  try {
    const user = JSON.parse(userStr)
    const role = user.role
    
    if (to.path.startsWith('/manager') && role !== 'ADMIN') {
      if (role === 'STUDENT') return next('/student')
      if (role === 'TEACHER') return next('/teacher')
      return next('/login')
    }
    
    if (to.path.startsWith('/student') && role !== 'STUDENT') {
      if (role === 'ADMIN') return next('/manager')
      if (role === 'TEACHER') return next('/teacher')
      return next('/login')
    }
    
    if (to.path.startsWith('/teacher') && role !== 'TEACHER') {
      if (role === 'ADMIN') return next('/manager')
      if (role === 'STUDENT') return next('/student')
      return next('/login')
    }
    
    next()
  } catch (e) {
    localStorage.removeItem('system-user')
    return next('/login')
  }
})

export default router
