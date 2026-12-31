<script setup lang="ts">
definePageMeta({ layout: 'admin', middleware: ['auth', 'admin-only'] })
const auth = useAuthStore()
const config = useRuntimeConfig()
const users = ref<any[]>([])
const username = ref('')
const password = ref('')
const nickname = ref('')
const message = ref('')

async function load() {
  const res = await $fetch<ApiResponse<any[]>>(`${config.public.apiBase}/api/v1/admin/users`, {
    headers: { Authorization: `Bearer ${auth.token}` }
  })
  users.value = res.data
}

async function create() {
  message.value = ''
  try {
    await $fetch(`${config.public.apiBase}/api/v1/admin/users`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${auth.token}` },
      body: { username: username.value, password: password.value, nickname: nickname.value }
    })
    username.value = ''
    password.value = ''
    nickname.value = ''
    await load()
  } catch (e: any) {
    message.value = e?.data?.message || '创建失败'
  }
}

onMounted(load)
</script>

<template>
  <div>
    <h1 class="text-2xl font-semibold">用户管理</h1>

    <form class="mt-6 flex flex-wrap items-center gap-3" @submit.prevent="create">
      <input v-model="username" placeholder="用户名" class="border border-[var(--line)] bg-white px-3 py-2 text-sm" />
      <input v-model="password" type="password" placeholder="初始密码" class="border border-[var(--line)] bg-white px-3 py-2 text-sm" />
      <input v-model="nickname" placeholder="昵称" class="border border-[var(--line)] bg-white px-3 py-2 text-sm" />
      <button type="submit" class="bg-[var(--ink)] px-4 py-2 text-sm text-white">创建作者</button>
    </form>
    <p v-if="message" class="mt-2 text-sm text-[var(--accent)]">{{ message }}</p>

    <table class="mt-8 w-full text-left text-sm">
      <thead class="border-b border-[var(--line)] text-[var(--ink-soft)]">
        <tr>
          <th class="py-3">用户名</th>
          <th class="py-3">昵称</th>
          <th class="py-3">状态</th>
        </tr>
      </thead>
      <tbody class="divide-y divide-[var(--line)]">
        <tr v-for="item in users" :key="item.id">
          <td class="py-3">{{ item.username }}</td>
          <td class="py-3">{{ item.nickname }}</td>
          <td class="py-3 text-[var(--ink-soft)]">{{ item.enabled ? '启用' : '禁用' }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

