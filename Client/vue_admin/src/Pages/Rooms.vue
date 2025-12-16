<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { Search, Plus, Edit2, Trash2, RotateCcw } from 'lucide-vue-next'; 
import Layout from '../components/layout.vue';
import { RoomService } from '@/services/RoomService.js';
import { DataService } from '@/services/DataService.js';

const rooms = ref([]);
const availableDepartments = ref([]);

const searchTerm = ref('');
const showModal = ref(false);
const editingRoom = ref(null); 
const sortKey = ref('id');
const sortOrder = ref('asc');
const formData = ref({
    name: null, 
    department: null, // Changed to null
});
const refreshInterval = ref(null); // Add this line

// Create a map for department ID to name
const departmentMap = computed(() => {
    return availableDepartments.value.reduce((map, dept) => {
        map[dept.id] = dept.name;
        return map;
    }, {});
});

const loadData = async () => {
    try {
        const [roomsData, departmentsData] = await Promise.all([
            RoomService.getAllRooms(),
            DataService.getDepartments()
        ]);
        rooms.value = roomsData;
        availableDepartments.value = departmentsData;
    } catch (error) {
        console.error(error);
        alert('無法載入資料');
    }
}

onMounted(() => {
  loadData();
  refreshInterval.value = setInterval(loadData, 5000); // Refresh every 5 seconds
});

onUnmounted(() => {
  if (refreshInterval.value) {
    clearInterval(refreshInterval.value);
  }
});

const sortedAndFilteredRooms = computed(() => {
    // Filter first
    let filtered = rooms.value.filter(
        (room) =>
            (room.name && String(room.name).toLowerCase().includes(searchTerm.value.toLowerCase())) ||
            (departmentMap.value[room.department] && departmentMap.value[room.department].toLowerCase().includes(searchTerm.value.toLowerCase()))
    );

    // Then sort
    return filtered.sort((a, b) => {
        let valA = a[sortKey.value];
        let valB = b[sortKey.value];

        // Special case for department to sort by name
        if (sortKey.value === 'department') {
            valA = departmentMap.value[a.department] || '';
            valB = departmentMap.value[b.department] || '';
        }
        
        let comparison = 0;
        if (valA > valB) {
            comparison = 1;
        } else if (valA < valB) {
            comparison = -1;
        }
        
        return sortOrder.value === 'asc' ? comparison : -comparison;
    });
});

const sortBy = (key) => {
    if (sortKey.value === key) {
        sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc';
    } else {
        sortKey.value = key;
        sortOrder.value = 'asc';
    }
};

const modalTitle = computed(() => 
    editingRoom.value ? "編輯診間名稱" : "新增診間名稱"
);

const isSaveDisabled = computed(() => formData.value.department === null || !formData.value.name);

const handleAdd = () => {
    editingRoom.value = null;
    formData.value = { name: null, department: null }; 
    showModal.value = true;
};

const handleEdit = (room) => {
    editingRoom.value = room; 
    formData.value = { 
        name: room.name, 
        department: room.department // This is now the ID
    };
    showModal.value = true;
};

const showConfirmDialog = ref(false);
const confirmMessage = ref('');
const onConfirm = ref(null);

const openConfirm = (message, confirmFn) => {
  confirmMessage.value = message;
  onConfirm.value = confirmFn;
  showConfirmDialog.value = true;
};

const cancelConfirm = () => {
  showConfirmDialog.value = false;
  onConfirm.value = null;
};

const confirmAction = async () => {
  if (typeof onConfirm.value === 'function') {
    try {
      await onConfirm.value();
    } finally {
      cancelConfirm();
    }
  } else {
    cancelConfirm();
  }
};

const handleDelete = (id) => {
    openConfirm('確定要刪除診間嗎？', async () => {
        try {
            await RoomService.deleteRoom(id); 
            await loadData(); 
        } catch (error) {
            alert(error.message || '刪除失敗');
        }
    });
};

const showResetDialog = ref(false);
const resetMessage = ref('');
const pendingResetId = ref(null);

const openResetConfirm = (id, message) => {
  pendingResetId.value = id;
  resetMessage.value = message;
  showResetDialog.value = true;
};

const cancelResetConfirm = () => {
  showResetDialog.value = false;
  resetMessage.value = '';
  pendingResetId.value = null;
};

const confirmResetAction = async () => {
  if (pendingResetId.value == null) return;
  try {
    await RoomService.resetRoomNumber(pendingResetId.value);
    await loadData();
  } catch (error) {
    alert(error.message || '重設失敗');
  } finally {
    cancelResetConfirm();
  }
};

const handleResetNumber = (id) => {
    openResetConfirm(id, '確定要重設目前號碼嗎？');
};

const handleToggleStatus = async (id) => {
    try {
        const roomToUpdate = rooms.value.find(r => r.id === id);
        if (!roomToUpdate) return;
        
        const newStatus = roomToUpdate.status === 'active' ? 'inactive' : 'active';
        const updatedRoom = { ...roomToUpdate, status: newStatus };

        await RoomService.updateRoom(updatedRoom); 
        await loadData(); 
    } catch (error) {
        alert(error.message || '狀態切換失敗');
    }
};

const handleSave = async () => {
    try {
        if (editingRoom.value) {
            const updatedRoomData = { 
                ...editingRoom.value, 
                name: formData.value.name, 
                department: formData.value.department // This is now the ID
            };
            
            await RoomService.updateRoom(updatedRoomData);
        } else {
            await RoomService.createRoom(formData.value);
        }
        await loadData(); 
        showModal.value = false;
    } catch (error) {
        alert(error.message || '儲存失敗');
    }
};
</script>

<template>
    <Layout>
        <div class="space-y-4 p-6"> <!-- 增加 p-6 -->
            <div>
                <h2 class="text-xl font-bold text-slate-800">Manage Rooms</h2>
            </div>

            <div class="flex gap-4 sm:flex-row sm:items-center sm:justify-between mb-4">
                <div class="relative flex-1 max-w-sm">
                    <Search class="absolute left-3 top-2.5 h-4 w-4 text-gray-400" />
                    <input
                        type="text"
                        placeholder="Search..."
                        v-model="searchTerm"
                        class="w-full rounded border border-gray-300 bg-white pl-9 pr-4 py-2 text-sm text-slate-900 placeholder:text-gray-400 outline-none focus:ring-1 focus:ring-slate-800"
                    />
                </div>
                
                <button
                    @click="handleAdd"
                    class="flex items-center space-x-2 rounded bg-slate-900 px-4 py-2 font-medium text-white hover:bg-slate-800 text-sm shadow-sm" 
                >
                    <Plus class="h-4 w-4" />
                    <span>Add Room</span>
                </button>
            </div>

            <div class="overflow-hidden rounded border border-gray-200 bg-white shadow-sm">
                <table class="w-full">
                    <thead>
                        <tr class="border-b border-gray-200 bg-gray-50 text-xs text-slate-600 uppercase tracking-wider font-semibold">
                            <th @click="sortBy('id')" class="px-4 py-2 text-left cursor-pointer w-[10%]">ID <span v-if="sortKey === 'id'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
                            <th @click="sortBy('name')" class="px-4 py-2 text-left cursor-pointer w-[25%]">Name <span v-if="sortKey === 'name'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
                            <th @click="sortBy('department')" class="px-4 py-2 text-left cursor-pointer w-[25%]">Department <span v-if="sortKey === 'department'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
                            <th @click="sortBy('currentNumber')" class="px-4 py-2 text-left cursor-pointer w-[10%]">Current <span v-if="sortKey === 'currentNumber'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
                            <th @click="sortBy('status')" class="px-4 py-2 text-left cursor-pointer w-[15%]">Status <span v-if="sortKey === 'status'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
                            <th class="px-4 py-2 text-left w-[15%]">Actions</th>
                        </tr>
                    </thead>
                    <tbody class="divide-y divide-gray-100">
                        <tr v-for="room in sortedAndFilteredRooms" :key="room.id" class="hover:bg-gray-50 transition-colors">
                            <td class="px-4 py-2 text-sm font-medium text-slate-900">{{ room.id }}</td> 
                            <td class="px-4 py-2 text-sm font-medium text-slate-700">{{ room.name }}</td> 
                            <td class="px-4 py-2 text-sm">
                                <span class="px-2 py-0.5 bg-gray-100 text-slate-600 rounded text-xs border border-gray-200">
                                    {{ departmentMap[room.department] || 'N/A' }}
                                </span>
                            </td>
                            <td class="px-4 py-2 text-sm font-bold text-slate-900 font-mono">
                                {{ room.currentNumber }}
                            </td>
                            <td class="px-4 py-2 text-sm">
                                <button
                                    @click="handleToggleStatus(room.id)" 
                                    :class="[
                                        'rounded px-2 py-0.5 font-bold text-xs transition-all border',
                                        room.status === 'active'
                                            ? 'bg-gray-50 text-green-700 border-green-200 hover:bg-green-50'
                                            : 'bg-gray-50 text-slate-500 border-gray-200 hover:bg-gray-100',
                                    ]"
                                >
                                    {{ room.status === 'active' ? 'Active' : 'Inactive' }}
                                </button>
                            </td>
                            <td class="px-4 py-2 text-sm">
                                <div class="flex space-x-1">
                                    <button @click="handleResetNumber(room.id)" class="rounded p-1 text-slate-400 hover:bg-gray-100 hover:text-slate-600 transition-colors" title="Reset number"><RotateCcw class="h-4 w-4" /></button>
                                    <button @click="handleEdit(room)" class="rounded p-1 text-slate-400 hover:bg-gray-100 hover:text-slate-900 transition-colors"><Edit2 class="h-4 w-4" /></button>
                                    <button @click="handleDelete(room.id)" class="rounded p-1 text-slate-400 hover:bg-red-50 hover:text-red-600 transition-colors"><Trash2 class="h-4 w-4" /></button>
                                </div>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <div v-if="sortedAndFilteredRooms.length === 0" class="rounded border border-gray-200 bg-white px-6 py-8 text-center">
                <p class="text-sm text-gray-400 italic">No rooms found.</p>
            </div>

            <div v-if="showModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-[1px]">
                <div class="w-full max-w-md rounded bg-white p-5 shadow-lg border border-gray-200">
                    <h3 class="mb-4 text-base font-bold text-slate-900">{{ modalTitle }}</h3>
                    <div class="space-y-3">
                        <div>
                            <label class="text-xs font-bold text-slate-600">Name *</label>
                            <input type="text" v-model="formData.name" class="mt-1 w-full rounded border border-gray-300 p-2 text-sm focus:ring-1 focus:ring-slate-900 outline-none" placeholder="例如: 101" />
                        </div>
                        <div>
                            <label class="text-xs font-bold text-slate-600">Department *</label>
                            <select v-model="formData.department" class="mt-1 w-full rounded border border-gray-300 p-2 text-sm focus:ring-1 focus:ring-slate-900 outline-none bg-white">
                                <option :value="null" disabled>Select department</option>
                                <option v-for="dept in availableDepartments" :key="dept.id" :value="dept.id">{{ dept.name }}</option>
                            </select>
                        </div>
                    </div>
                    <div class="mt-6 flex space-x-2 justify-end">
                        <button @click="showModal = false" class="px-3 py-1.5 rounded border border-gray-200 text-sm font-medium hover:bg-gray-50 text-slate-600">Cancel</button>
                        <button @click="handleSave" :disabled="isSaveDisabled" class="px-3 py-1.5 rounded bg-slate-900 text-sm font-medium text-white hover:bg-slate-800 disabled:opacity-50">Save</button>
                    </div>
                </div>
            </div>

            <!-- Confirmation Dialog -->
            <div v-if="showConfirmDialog" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-[1px]">
              <div class="w-full max-w-sm rounded bg-white p-5 shadow-lg border border-gray-200">
                <h3 class="mb-2 text-base font-bold text-slate-900">確認刪除</h3>
                <p class="text-sm text-slate-600 mb-4">{{ confirmMessage }}</p>
                <div class="flex justify-end space-x-2">
                  <button @click="cancelConfirm" class="px-3 py-1.5 border rounded border-gray-200 text-sm hover:bg-gray-50 text-slate-600">取消</button>
                  <button @click="confirmAction" class="px-3 py-1.5 bg-red-600 text-white rounded text-sm hover:bg-red-700">刪除</button>
                </div>
              </div>
            </div>

            <!-- Reset Confirmation Dialog -->
            <div v-if="showResetDialog" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-[1px]">
              <div class="w-full max-w-sm rounded bg-white p-5 shadow-lg border border-gray-200">
                <h3 class="mb-2 text-base font-bold text-slate-900">確認重設</h3>
                <p class="text-sm text-slate-600 mb-4">{{ resetMessage }}</p>
                <div class="flex justify-end space-x-2">
                  <button @click="cancelResetConfirm" class="px-3 py-1.5 border rounded border-gray-200 text-sm hover:bg-gray-50 text-slate-600">取消</button>
                  <button @click="confirmResetAction" class="px-3 py-1.5 bg-slate-900 text-white rounded text-sm hover:bg-slate-800">重設</button>
                </div>
              </div>
            </div>
        </div>
    </Layout>
</template>

<style scoped>
.cursor-pointer {
  cursor: pointer;
}
</style>