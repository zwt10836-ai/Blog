<script setup lang="ts">
definePageMeta({ layout: 'admin', middleware: ['auth', 'admin-only'] })
const auth = useAuthStore()
const config = useRuntimeConfig()
const items = ref<any[]>([])
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    const res = await $fetch<ApiResponse<any[]>>(`${config.public.apiBase}/api/v1/admin/reviews`, {
      headers: { Authorization: `Bearer ${auth.token}` }
    })
    items.value = res.data
  } finally {
    loading.value = false
  }
}

async function approve(id: number) {
  await $fetch(`${config.public.apiBase}/api/v1/admin/versions/${id}/approve`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${auth.token}` }
  })
  await load()
}

async function reject(id: number) {
  const comment = window.prompt('驳回原因（可留空）')
  await $fetch(`${config.public.apiBase}/api/v1/admin/versions/${id}/reject`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${auth.token}` },
    body: { comment }
  })
  await load()
}

onMounted(load)
</script>

<template>
  <div>
    <h1 class="text-2xl font-semibold">待审核</h1>
    <div v-if="loading" class="py-20 text-center text-[var(--ink-soft)]">加载中...</div>
    <table v-else class="mt-8 w-full text-left text-sm">
      <thead class="border-b border-[var(--line)] text-[var(--ink-soft)]">
        <tr>
          <th class="py-3">标题</th>
          <th class="py-3">作者</th>
          <th class="py-3">版本</th>
          <th class="py-3">投稿时间</th>
          <th class="py-3"></th>
        </tr>
      </thead>
      <tbody class="divide-y divide-[var(--line)]">
        <tr v-for="item in items" :key="item.id">
          <td class="py-3">{{ item.title }}</td>
          <td class="py-3">{{ item.author_name }}</td>
          <td class="py-3">v{{ item.version_no }}</td>
          <td class="py-3 text-[var(--ink-soft)]">{{ item.created_at }}</td>
          <td class="py-3 text-right">
            <button class="text-[var(--accent)]" @click="approve(item.id)">通过</button>
            <button class="ml-4 text-[var(--ink-soft)]" @click="reject(item.id)">驳回</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

