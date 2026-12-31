<script setup lang="ts">
const config = useRuntimeConfig()
const { data } = await useFetch<ApiResponse<PageResult<ArticleListItem>>>(`${config.public.apiBase}/api/v1/articles`, {
  query: { page: 1, size: 8 }
})
</script>

<template>
  <div>
    <section class="border-b border-[var(--line)] py-16">
      <div class="mx-auto max-w-3xl px-5">
        <p class="text-sm tracking-widest text-[var(--ink-soft)]">拾光博客</p>
        <h1 class="mt-3 text-4xl font-semibold">把值得记录的事，写下来。</h1>
        <p class="mt-4 text-[var(--ink-soft)]">技术、生活与思考，一群人的写字台。</p>
      </div>
    </section>

    <section class="mx-auto max-w-3xl px-5 py-12">
      <div v-if="data?.data.records.length" class="divide-y divide-[var(--line)]">
        <article v-for="post in data.data.records" :key="post.id" class="py-8">
          <NuxtLink :to="`/posts/${post.slug}`" class="group block">
            <h2 class="text-xl font-semibold group-hover:text-[var(--accent)]">{{ post.title }}</h2>
            <p class="mt-2 line-clamp-2 text-[var(--ink-soft)]">{{ post.summary }}</p>
            <div class="mt-3 flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-[var(--ink-soft)]">
              <span>{{ post.authorName }}</span>
              <span>{{ formatDate(post.publishedAt) }}</span>
              <span>{{ post.readingMinutes }} 分钟</span>
              <span v-if="post.categoryName" class="text-[var(--accent)]">{{ post.categoryName }}</span>
            </div>
          </NuxtLink>
        </article>
      </div>
      <p v-else class="py-12 text-center text-[var(--ink-soft)]">还没有文章，去后台发布第一篇吧。</p>
    </section>
  </div>
</template>
