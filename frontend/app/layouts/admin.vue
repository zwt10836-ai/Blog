<template>
  <div class="min-h-screen bg-[#f5f5f3]">
    <header class="border-b border-[var(--line)] bg-white">
      <nav class="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
        <div class="flex items-center gap-6">
          <NuxtLink to="/admin" class="font-semibold">创作中心</NuxtLink>
          <NuxtLink to="/admin/articles" class="text-sm text-[var(--ink-soft)] hover:text-[var(--ink)]">我的文章</NuxtLink>
          <NuxtLink v-if="isAdmin" to="/admin/reviews" class="text-sm text-[var(--ink-soft)] hover:text-[var(--ink)]">审核</NuxtLink>
          <NuxtLink v-if="isAdmin" to="/admin/comments" class="text-sm text-[var(--ink-soft)] hover:text-[var(--ink)]">评论</NuxtLink>
          <NuxtLink v-if="isAdmin" to="/admin/users" class="text-sm text-[var(--ink-soft)] hover:text-[var(--ink)]">用户</NuxtLink>
        </div>
        <div class="flex items-center gap-4 text-sm">
          <NuxtLink to="/" class="text-[var(--ink-soft)]">前台</NuxtLink>
          <span>{{ user?.nickname }}</span>
          <button class="text-[var(--ink-soft)] hover:text-[var(--accent)]" @click="logout">退出</button>
        </div>
      </nav>
    </header>
    <main class="mx-auto max-w-6xl px-6 py-8"><slot /></main>
  </div>
</template>

<script setup lang="ts">
const auth = useAuthStore()
const user = computed(() => auth.user)
const isAdmin = computed(() => auth.isAdmin)

async function logout() {
  await auth.logout()
  navigateTo('/admin/login')
}
</script>

