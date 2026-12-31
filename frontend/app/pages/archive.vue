<script setup lang="ts">
const config = useRuntimeConfig()
const { data } = await useFetch<ApiResponse<PageResult<ArticleListItem>>>(`${config.public.apiBase}/api/v1/articles`, {
  query: { page: 1, size: 100 }
})
const grouped = computed(() => {
  const map = new Map<string, ArticleListItem[]>()
  for (const item of data.value?.data.records || []) {
    const year = (item.publishedAt || '').slice(0, 4)
    if (!year) continue
    if (!map.has(year)) map.set(year, [])
    map.get(year)!.push(item)
  }
  return [...map.entries()].sort((a, b) => b[0].localeCompare(a[0]))
})
</script>

<template>
  <div class="mx-auto max-w-3xl px-5 py-14">
    <h1 class="text-3xl font-semibold">归档</h1>
    <section v-for="[year, items] in grouped" :key="year" class="mt-10">
      <h2 class="text-lg font-semibold">{{ year }}</h2>
      <ul class="mt-4 divide-y divide-[var(--line)]">
        <li v-for="item in items" :key="item.id" class="flex items-baseline justify-between gap-4 py-3">
          <NuxtLink :to="`/posts/${item.slug}`" class="hover:text-[var(--accent)]">{{ item.title }}</NuxtLink>
          <span class="shrink-0 text-sm text-[var(--ink-soft)]">{{ formatDate(item.publishedAt) }}</span>
        </li>
      </ul>
    </section>
  </div>
</template>

