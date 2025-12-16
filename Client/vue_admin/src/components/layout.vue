<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Users, Users2, DoorOpen, Zap, Menu, X } from 'lucide-vue-next'

// Keep variable names consistent with the original TSX
const sidebarOpen = ref(true)
const location = useRoute()
const router = useRouter()
/** @param {string} path */
const navigate = (path) => router.push(path)

/** @param {string} path */
const isActive = (path) => location.path === path

/** @param {boolean} value */
const setSidebarOpen = (value) => {
  sidebarOpen.value = value
}

defineOptions({ name: 'Layout' })
</script>

<template>
  <div class="flex h-screen bg-background">
    <!-- Main Content -->
    <div class="flex flex-1 flex-col overflow-hidden">
      <!-- Content Area -->
      <main class="flex-1 overflow-y-auto">
        <div class="h-full">
          <slot />
        </div>
      </main>
    </div>
  </div>
</template>

<style scoped>
</style>

