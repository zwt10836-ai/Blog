<script setup lang="ts">
definePageMeta({ layout: 'admin' })
const auth = useAuthStore()
const username = ref('')
const password = ref('')
const errorText = ref('')
const loading = ref(false)

async function submit() {
  errorText.value = ''
  loading.value = true
  try {
    await auth.login(username.value, password.value)
    navigateTo('/admin/articles')
  } catch (e: any) {
    errorText.value = e?.data?.message || '登录失败，请检查用户名和密码'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="mx-auto max-w-sm pt-20">
    <h1 class="text-2xl font-semibold">登录创作中心</h1>
    <form class="mt-8 space-y-4" @submit.prevent="submit">
      <input v-model="username" placeholder="用户名" class="w-full border border-[var(--line)] bg-white px-3 py-2 outline-none focus:border-[var(--accent)]" />
      <input v-model="password" type="password" placeholder="密码" class="w-full border border-[var(--line)] bg-white px-3 py-2 outline-none focus:border-[var(--accent)]" />
      <p v-if="errorText" class="text-sm text-[var(--accent)]">{{ errorText }}</p>
      <button type="submit" :disabled="loading" class="w-full bg-[var(--ink)] py-2 text-white disabled:opacity-60">
        {{ loading ? '登录中...' : '登录' }}
      </button>
    </form>
    <p class="mt-6 text-center text-sm text-[var(--ink-soft)]">
      没有账号？请联系管理员创建作者账号。
    </p>
  </div>
</template>

