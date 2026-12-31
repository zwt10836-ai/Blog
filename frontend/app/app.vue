<script setup lang="ts">
const auth = useAuthStore()
onMounted(() => auth.restore())
</script>

<template>
  <div>
    <NuxtLayout><NuxtPage /></NuxtLayout>
  </div>
</template>
