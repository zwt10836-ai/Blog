<script setup lang="ts">
definePageMeta({ layout: 'admin', middleware: ['auth', 'admin-only'] })
const auth = useAuthStore()
const config = useRuntimeConfig()
const items = ref<any[]>([])
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    const res = await $fetch<ApiResponse<any>>(`${config.public.apiBase}/api/v1/author/articles`, {
      headers: { Authorization: `Bearer ${auth.token}` }
    })
    items.value = res.data.records
  } finally {
    loading.value = false
  }
}

async function submitReview(id: number) {
  await $fetch(`${config.public.apiBase}/api/v1/author/articles/${id}/submit`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${auth.token}` }
  })
  await load()
}

function statusText(item: any) {
  if (item.reviewStatus === 'pending') return '审核中'
  if (item.reviewStatus === 'rejected') return '已驳回'
  if (item.articleStatus === 'published') return '已发布'
  return '草稿'
}

onMounted(load)
</script>

<template>
  <div>
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-semibold">我的文章</h1>
      <NuxtLink to="/admin/articles/new" class="bg-[var(--ink)] px-4 py-2 text-sm text-white">新建文章</NuxtLink>
    </div>

    <div v-if="loading" class="py-20 text-center text-[var(--ink-soft)]">加载中...</div>
    <table v-else class="mt-8 w-full text-left text-sm">
      <thead class="border-b border-[var(--line)] text-[var(--ink-soft)]">
        <tr>
          <th class="py-3">标题</th>
          <th class="py-3">状态</th>
          <th class="py-3">更新时间</th>
          <th class="py-3"></th>
        </tr>
      </thead>
      <tbody class="divide-y divide-[var(--line)]">
        <tr v-for="item in items" :key="item.id">
          <td class="py-3">{{ item.title }}</td>
          <td class="py-3 text-[var(--ink-soft)]">{{ statusText(item) }}</td>
          <td class="py-3 text-[var(--ink-soft)]">{{ item.updatedAt }}</td>
          <td class="py-3 text-right">
            <NuxtLink :to="`/admin/articles/${item.id}`" class="text-[var(--accent)]">编辑</NuxtLink>
            <button v-if="item.reviewStatus === 'draft'" class="ml-4 text-[var(--accent)]" @click="submitReview(item.id)">提交审核</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
