<script setup lang="ts">
definePageMeta({ layout: 'admin', middleware: ['auth', 'admin-only'] })
const auth = useAuthStore()
const config = useRuntimeConfig()
const items = ref<any[]>([])
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    const res = await $fetch<ApiResponse<any[]>>(`${config.public.apiBase}/api/v1/admin/comments`, {
      headers: { Authorization: `Bearer ${auth.token}` }
    })
    items.value = res.data
  } finally {
    loading.value = false
  }
}

async function approve(id: number) {
  await $fetch(`${config.public.apiBase}/api/v1/admin/comments/${id}/approve`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${auth.token}` }
  })
  await load()
}

async function remove(id: number) {
  await $fetch(`${config.public.apiBase}/api/v1/admin/comments/${id}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${auth.token}` }
  })
  await load()
}

onMounted(load)
</script>

<template>
  <div>
    <h1 class="text-2xl font-semibold">评论审核</h1>
    <div v-if="loading" class="py-20 text-center text-[var(--ink-soft)]">加载中...</div>
    <table v-else class="mt-8 w-full text-left text-sm">
      <thead class="border-b border-[var(--line)] text-[var(--ink-soft)]">
        <tr>
          <th class="py-3">昵称</th>
          <th class="py-3">内容</th>
          <th class="py-3">文章</th>
          <th class="py-3"></th>
        </tr>
      </thead>
      <tbody class="divide-y divide-[var(--line)]">
        <tr v-for="item in items" :key="item.id">
          <td class="py-3">{{ item.nickname }}</td>
          <td class="py-3 max-w-md truncate">{{ item.content }}</td>
          <td class="py-3 text-[var(--ink-soft)]">{{ item.article_title }}</td>
          <td class="py-3 text-right">
            <button class="text-[var(--accent)]" @click="approve(item.id)">通过</button>
            <button class="ml-4 text-[var(--ink-soft)]" @click="remove(item.id)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

