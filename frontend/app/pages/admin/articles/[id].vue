<script setup lang="ts">
definePageMeta({ layout: 'admin', middleware: ['auth', 'admin-only'] })
const route = useRoute()
const auth = useAuthStore()
const config = useRuntimeConfig()
const articleId = computed(() => Number(route.params.id))

const title = ref('')
const summary = ref('')
const contentMd = ref('')
const categoryId = ref<number | null>(null)
const tagsInput = ref('')
const categories = ref<any[]>([])
const message = ref('')
const saving = ref(false)

async function loadCategories() {
  const res = await $fetch<ApiResponse<any[]>>(`${config.public.apiBase}/api/v1/categories`)
  categories.value = res.data
}

async function loadDraft() {
  try {
    const res = await $fetch<ApiResponse<any>>(`${config.public.apiBase}/api/v1/author/articles/${articleId.value}/draft`, {
      headers: { Authorization: `Bearer ${auth.token}` }
    })
    const draft = res.data
    title.value = draft.title
    summary.value = draft.summary
    contentMd.value = draft.contentMd
    categoryId.value = draft.categoryId
    tagsInput.value = (draft.tags || []).join(', ')
  } catch {
    message.value = '当前没有可编辑的草稿'
  }
}

async function save(submit: boolean) {
  saving.value = true
  message.value = ''
  try {
    const body = {
      title: title.value,
      summary: summary.value,
      contentMd: contentMd.value,
      categoryId: categoryId.value,
      tags: tagsInput.value.split(/[,，]/).map((s) => s.trim()).filter(Boolean)
    }
    await $fetch(`${config.public.apiBase}/api/v1/author/articles/${articleId.value}/draft`, {
      method: 'PUT',
      headers: { Authorization: `Bearer ${auth.token}` },
      body
    })
    if (submit) {
      await $fetch(`${config.public.apiBase}/api/v1/author/articles/${articleId.value}/submit`, {
        method: 'POST',
        headers: { Authorization: `Bearer ${auth.token}` }
      })
    }
    message.value = submit ? '已提交审核' : '草稿已保存'
  } catch (e: any) {
    message.value = e?.data?.message || '保存失败'
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await loadCategories()
  await loadDraft()
})
</script>

<template>
  <div>
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-semibold">编辑文章</h1>
      <div class="flex gap-3">
        <button class="border border-[var(--line)] px-4 py-2 text-sm" :disabled="saving" @click="save(false)">保存草稿</button>
        <button class="bg-[var(--ink)] px-4 py-2 text-sm text-white" :disabled="saving" @click="save(true)">提交审核</button>
      </div>
    </div>
    <p v-if="message" class="mt-3 text-sm text-[var(--accent)]">{{ message }}</p>

    <div class="mt-6 space-y-4">
      <input v-model="title" placeholder="标题" class="w-full border border-[var(--line)] bg-white px-3 py-2 text-lg outline-none focus:border-[var(--accent)]" />
      <input v-model="summary" placeholder="摘要" class="w-full border border-[var(--line)] bg-white px-3 py-2 outline-none focus:border-[var(--accent)]" />
      <div class="flex gap-3">
        <select v-model="categoryId" class="border border-[var(--line)] bg-white px-3 py-2 text-sm">
          <option :value="null">未分类</option>
          <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
        </select>
        <input v-model="tagsInput" placeholder="标签，用逗号分隔" class="flex-1 border border-[var(--line)] bg-white px-3 py-2 text-sm outline-none focus:border-[var(--accent)]" />
      </div>
      <textarea v-model="contentMd" rows="18" class="w-full border border-[var(--line)] bg-white p-3 font-mono text-sm leading-7 outline-none focus:border-[var(--accent)]" />
    </div>
  </div>
</template>

