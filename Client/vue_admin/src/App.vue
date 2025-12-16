<template>
  <div class="flex h-screen bg-gray-50 font-sans text-gray-900">
    <!-- Sidebar -->
    <aside class="w-64 flex flex-col bg-white border-r border-gray-200 z-10 shadow-sm">
      
      <!-- Brand (Icon Removed) -->
      <div class="h-16 flex items-center px-6 border-b border-gray-100">
        <h1 class="text-xl font-bold text-gray-900 tracking-tight">Hospital Admin</h1>
      </div>

      <!-- Navigation -->
      <nav class="flex-1 p-4 overflow-y-auto">
        <!-- 🔵 藍色區域調整：增加間距 (space-y-2) -->
        <div class="space-y-2">
            <p class="px-3 text-xs font-bold text-gray-400 uppercase tracking-wider mb-3">Main Menu</p>
            
            <button
              v-for="item in navItems"
              :key="item.path"
              @click="goTo(item.path)"
              :class="[
                'group flex items-center w-full px-3 py-3 rounded-md transition-all duration-200 text-sm font-bold',
                isActive(item.path) 
                  ? 'bg-gray-900 text-white shadow-md' 
                  : 'text-gray-600 hover:bg-gray-100 hover:text-gray-900'
              ]"
            >
              <div class="flex items-center justify-center w-5 h-5 mr-3">
                  <img
                    :src="item.icon"
                    alt="icon"
                    :class="[
                      'w-5 h-5 object-contain transition-all duration-200',
                      isActive(item.path) ? 'brightness-0 invert' : 'opacity-60 group-hover:opacity-100'
                    ]"
                  />
              </div>
              <span class="truncate">{{ item.label }}</span>
            </button>
        </div>
      </nav>
    </aside>

    <!-- Main Content -->
    <div class="flex-1 overflow-y-auto relative">
      <!-- 🟣 紫色區域調整：縮小 Padding (p-4) 拉近距離 -->
      <main class="p-4 max-w-full mx-auto min-h-full">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { useRouter, useRoute } from "vue-router";

const router = useRouter();
const route = useRoute();

const navItems = [
  { path: "/doctors", label: "Manage Doctors", icon: require('@/assets/icon/person_filled.svg') },
  { path: "/rooms", label: "Manage Rooms", icon: require('@/assets/icon/meeting_room.svg') },
  { path: "/patients", label: "Manage Patients", icon: require('@/assets/icon/person_filled.svg') },
  { path: "/room-control", label: "Room Control", icon: require('@/assets/icon/airplay.svg') },
];
const isActive = (path) => route.path === path;
const goTo = (path) => router.push(path);
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>