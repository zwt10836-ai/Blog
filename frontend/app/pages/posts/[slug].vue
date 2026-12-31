<script setup lang="ts">
const route = useRoute()
const config = useRuntimeConfig()
const slug = computed(() => String(route.params.slug))

const { data: post, error } = await useFetch<ArticleDetail>(
  `${config.public.apiBase}/api/v1/articles/slug/${slug.value}`,
  { key: `post-${slug.value}` }
)

if (error.value) {
  throw createError({ statusCode: 404, statusMessage: '文章不存在' })
}

useHead({
  title: post.value?.title || '文章',
  meta: [
    { name: 'description', content: post.value?.summary || '' }
  ]
})
</script>

<template>
  <article class="mx-auto max-w-3xl px-5 py-14">
    <p class="text-sm text-[var(--accent)]">{{ post?.categoryName || '未分类' }}</p>
    <h1 class="mt-3 text-3xl font-semibold">{{ post?.title }}</h1>
    <p class="mt-4 text-sm text-[var(--ink-soft)]">
      {{ post?.authorName }} · {{ formatDate(post?.publishedAt) }} · {{ post?.readingMinutes }} 分钟
    </p>
    <div class="prose-blog mt-10" v-html="post?.contentHtml" />
    <div class="mt-12 border-t border-[var(--line)] pt-6">
      <h2 class="text-lg font-semibold">评论</h2>
      <CommentPanel :article-id="post?.id" />
    </div>
  </article>
</template>

