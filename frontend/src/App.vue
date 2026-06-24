<template>
  <router-view />
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from '@/store/user'
const userStore = useUserStore()
onMounted(async () => {
  if (!userStore.isLogin) {
    try { await userStore.fetchMe() } catch (e) {}
  }
})
</script>