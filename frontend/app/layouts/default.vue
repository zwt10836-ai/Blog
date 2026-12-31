<script setup lang="ts">
</script>

<template>
  <div class="min-h-screen">
    <header class="sticky top-0 z-10 border-b border-[var(--line)] bg-[var(--paper)]/90 backdrop-blur">
      <nav class="mx-auto flex max-w-5xl items-center justify-between px-5 py-4">
        <NuxtLink to="/" class="text-lg font-semibold">拾光博客</NuxtLink>
        <div class="flex items-center gap-5 text-sm">
          <NuxtLink to="/archive" class="hover:text-[var(--accent)]">归档</NuxtLink>
          <NuxtLink to="/admin" class="hover:text-[var(--accent)]">后台</NuxtLink>
        </div>
      </nav>
    </header>
    <main><slot /></main>
    <footer class="border-t border-[var(--line)]">
      <div class="mx-auto max-w-5xl px-5 py-8 text-sm text-[var(--ink-soft)]">
        拾光博客 · 记录技术、生活与思考
      </div>
    </footer>
  </div>
</template>
