<script setup lang="ts">
const props = defineProps<{ articleId?: number }>()
const config = useRuntimeConfig()
const list = ref<any[]>([])
const nickname = ref('')
const content = ref('')
const message = ref('')

async function load() {
  if (!props.articleId) return
  const res = await $fetch<ApiResponse<any[]>>(`${config.public.apiBase}/api/v1/articles/${props.articleId}/comments`)
  list.value = res.data
}

async function submit() {
  if (!nickname.value.trim() || !content.value.trim()) {
    message.value = '请填写昵称和评论内容'
    return
  }
  await $fetch(`${config.public.apiBase}/api/v1/articles/${props.articleId}/comments`, {
    method: 'POST',
    body: { nickname: nickname.value, content: content.value }
  })
  content.value = ''
  message.value = '评论已提交，审核通过后显示'
  await load()
}

onMounted(load)
</script>

<template>
  <div class="mt-4">
    <ul v-if="list.length" class="space-y-4">
      <li v-for="item in list" :key="item.id" class="border-l-2 border-[var(--line)] pl-4">
        <p class="text-sm text-[var(--ink-soft)]">{{ item.nickname }} · {{ formatDate(item.createdAt) }}</p>
        <p class="mt-1">{{ item.content }}</p>
      </li>
    </ul>
    <p v-else class="text-sm text-[var(--ink-soft)]">还没有评论。</p>

    <form class="mt-6 space-y-3" @submit.prevent="submit">
      <input v-model="nickname" placeholder="昵称" class="w-full border-b border-[var(--line)] bg-transparent py-2 text-sm outline-none focus:border-[var(--accent)]" />
      <textarea v-model="content" rows="3" placeholder="说点什么" class="w-full resize-y border border-[var(--line)] bg-white p-3 text-sm outline-none focus:border-[var(--accent)]" />
      <button type="submit" class="border border-[var(--ink)] px-5 py-2 text-sm transition hover:bg-[var(--ink)] hover:text-white">发表评论</button>
      <p v-if="message" class="text-sm text-[var(--accent)]">{{ message }}</p>
    </form>
  </div>
</template>
