export default defineNuxtRouteMiddleware((to) => {
  if (to.path === '/admin/login') {
    return
  }
  const auth = useAuthStore()
  if (auth.token && !auth.isAdmin) {
    const adminOnly = ['/admin/reviews', '/admin/comments', '/admin/users']
    if (adminOnly.some((path) => to.path.startsWith(path))) {
      return navigateTo('/admin/articles')
    }
  }
})
