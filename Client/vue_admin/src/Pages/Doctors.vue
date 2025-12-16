<template>
  <Layout>
    <div class="space-y-4 p-6"> <!-- 增加 p-6 讓內容不要貼邊 -->
      <div>
        <h2 class="text-xl font-bold text-slate-800">Manage Doctors</h2>
      </div>

      <!-- Search and Add section -->
      <div class="flex justify-between mb-4 gap-4">
        <div class="relative flex-1 max-w-sm">
          <input
            type="text"
            v-model="searchTerm"
            placeholder="Search doctors..."
            class="w-full pl-9 pr-3 py-2 border border-gray-300 rounded text-sm focus:outline-none focus:ring-1 focus:ring-slate-800 focus:border-slate-800 transition-all placeholder:text-gray-400"
          />
          <Search class="w-4 h-4 absolute left-3 top-2.5 text-gray-400" />
        </div>
        <button
          @click="handleAdd"
          class="flex items-center gap-2 px-4 py-2 bg-slate-900 text-white rounded hover:bg-slate-800 shadow-sm transition-all text-sm font-medium"
        >
          <Plus class="w-4 h-4" />
          Add Doctor
        </button>
      </div>

      <!-- Doctors Table -->
      <div class="overflow-hidden rounded border border-gray-200 bg-white shadow-sm">
        <table class="w-full">
          <thead>
            <tr class="bg-gray-50 border-b border-gray-200 text-slate-700 text-xs uppercase tracking-wider font-semibold">
              <th @click="sortBy('id')" class="px-4 py-2 text-left cursor-pointer w-[10%]">ID <span v-if="sortKey === 'id'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
              <th @click="sortBy('name')" class="px-4 py-2 text-left cursor-pointer w-[30%]">Name <span v-if="sortKey === 'name'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
              <th @click="sortBy('department')" class="px-4 py-2 text-left cursor-pointer w-[25%]">Department <span v-if="sortKey === 'department'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
              <th @click="sortBy('room')" class="px-4 py-2 text-left cursor-pointer w-[20%]">Room <span v-if="sortKey === 'room'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
              <th class="px-4 py-2 text-left w-[15%]">Actions</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100">
            <tr v-if="sortedAndFilteredDoctors.length > 0" v-for="doctor in sortedAndFilteredDoctors" :key="doctor.id" class="hover:bg-gray-50 transition-colors">
              <td class="px-4 py-2 text-sm font-medium text-slate-900">{{ doctor.id }}</td>
              <td class="px-4 py-2 text-sm text-slate-700">{{ doctor.name }}</td>
              <td class="px-4 py-2 text-sm">
                <span class="px-2 py-0.5 bg-gray-100 text-slate-600 rounded text-xs border border-gray-200">
                  {{ getDepartmentName(doctor.department) }}
                </span>
              </td>
              <td class="px-4 py-2 text-sm text-slate-600">{{ getRoomName(doctor.room) }}</td>
              <td class="px-4 py-2 text-sm">
                <div class="flex gap-2">
                  <button @click="handleEdit(doctor)" class="p-1 text-slate-400 hover:text-slate-800 hover:bg-gray-100 rounded transition-colors"><Edit2 class="w-4 h-4" /></button>
                  <button @click="openConfirm(doctor.id, '確定要刪除這位醫生嗎？')" class="p-1 text-slate-400 hover:text-red-600 hover:bg-red-50 rounded transition-colors"><Trash2 class="w-4 h-4" /></button>
                </div>
              </td>
            </tr>
            <tr v-if="sortedAndFilteredDoctors.length === 0">
              <td colspan="5" class="px-4 py-8 text-center text-gray-400 text-sm italic">No data found.</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Modal -->
      <div v-if="showModal" class="fixed inset-0 bg-black/50 backdrop-blur-[1px] flex items-center justify-center z-50">
        <div class="bg-white p-6 rounded shadow-lg w-96 border border-gray-200">
          <h2 class="text-base font-bold mb-4 text-slate-800">{{ editingId !== null ? 'Edit Doctor' : 'Add Doctor' }}</h2>
          <div class="space-y-3">
            <div>
              <label class="block text-xs font-bold text-slate-500 mb-1.5">Name</label>
              <input v-model="formData.name" type="text" class="w-full p-2 border border-gray-300 rounded text-sm focus:ring-1 focus:ring-slate-800 outline-none" placeholder="Enter name" />
            </div>
            <div>
              <label class="block text-xs font-bold text-slate-500 mb-1.5">Assign Room</label>
              <select v-model="formData.room" class="w-full p-2 border border-gray-300 rounded bg-white text-sm focus:ring-1 focus:ring-slate-800 outline-none">
                <option :value="null" disabled>Select a room</option>
                <option v-for="room in availableRooms" :key="room.id" :value="room.id">{{ room.name }}</option>
              </select>
            </div>
          </div>
          <div class="flex justify-end gap-2 mt-6">
            <button @click="showModal = false" class="px-3 py-1.5 text-slate-600 hover:bg-gray-100 rounded text-sm border border-gray-200">Cancel</button>
            <button @click="handleSave" :disabled="!formData.name || formData.room === null" class="px-3 py-1.5 bg-slate-900 text-white rounded hover:bg-slate-800 disabled:opacity-50 text-sm">Save</button>
          </div>
        </div>
      </div>

      <!-- Confirm Dialog -->
      <div v-if="showConfirmDialog" class="fixed inset-0 bg-black/50 backdrop-blur-[1px] flex items-center justify-center z-50">
        <div class="bg-white p-5 rounded shadow-lg w-80 border border-gray-200">
          <h3 class="text-base font-bold mb-2 text-slate-800">確認刪除</h3>
          <p class="text-sm text-slate-600 mb-5">{{ confirmMessage }}</p>
          <div class="flex justify-end gap-2">
            <button @click="cancelDelete" class="px-3 py-1.5 text-slate-600 hover:bg-gray-100 rounded text-sm border border-gray-200">取消</button>
            <button @click="confirmDelete" class="px-3 py-1.5 bg-red-600 text-white hover:bg-red-700 rounded text-sm">刪除</button>
          </div>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { Search, Plus, Edit2, Trash2 } from 'lucide-vue-next';
import Layout from '@/components/layout.vue';
import { DoctorService } from '@/services/DoctorService.js';
import { DataService } from '@/services/DataService.js';

const doctors = ref([]);
const availableRooms = ref([]); 
const subjects = ref([]); 

const searchTerm = ref('');
const showModal = ref(false);
const editingId = ref(null);
const sortKey = ref('id');
const sortOrder = ref('asc');
const showConfirmDialog = ref(false);
const confirmMessage = ref('');
const pendingDeleteId = ref(null);
const refreshInterval = ref(null); 

const formData = ref({
  name: "",
  department: "", 
  room: null, 
});

const loadData = async () => {
  try {
    const [doctorsData, roomsData, subjectsData] = await Promise.all([
      DoctorService.getAllDoctors(),
      DataService.getRooms(),
      DataService.getDepartments()
    ]);
    doctors.value = doctorsData;
    availableRooms.value = roomsData;
    subjects.value = subjectsData;
  } catch (error) {
    console.error(error);
    alert(error.message || '無法載入資料');
  }
};

onMounted(() => {
  loadData();
  refreshInterval.value = setInterval(loadData, 5000); 
});

onUnmounted(() => {
  if (refreshInterval.value) {
    clearInterval(refreshInterval.value);
  }
});

const sortedAndFilteredDoctors = computed(() => {
  if (!Array.isArray(doctors.value)) return [];
  const search = String(searchTerm.value || '').toLowerCase();
  let filtered = doctors.value.filter((doctor) => {
    const depName = getDepartmentName(doctor.department).toLowerCase();
    const roomName = getRoomName(doctor.room).toLowerCase();
    return (
      (doctor.name && doctor.name.toLowerCase().includes(search)) ||
      (doctor.id && String(doctor.id).toLowerCase().includes(search)) ||
      depName.includes(search) ||
      roomName.includes(search)
    );
  });
  return filtered.sort((a, b) => {
    const valA = a[sortKey.value];
    const valB = b[sortKey.value];
    let comparison = 0;
    if (valA > valB) comparison = 1;
    else if (valA < valB) comparison = -1;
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

const handleAdd = () => {
  editingId.value = null
  formData.value = { name: "", department: "", room: null }
  showModal.value = true
}

const handleEdit = (doctor) => {
  editingId.value = doctor.id
  const currentRoom = availableRooms.value.find(r => Number(r.id) === Number(doctor.room));
  formData.value = {
    name: doctor.name,
    department: doctor.department,
    room: currentRoom ? currentRoom.id : null,
  }
  showModal.value = true
}

const openConfirm = (id, message) => {
  pendingDeleteId.value = id;
  confirmMessage.value = message;
  showConfirmDialog.value = true;
};

const cancelDelete = () => {
  showConfirmDialog.value = false;
  pendingDeleteId.value = null;
};

const confirmDelete = async () => {
  if (pendingDeleteId.value == null) return;
  try {
    await DoctorService.deleteDoctor(pendingDeleteId.value);
    await loadData();
  } catch (error) {
    alert(error.message || '刪除失敗');
  } finally {
    cancelDelete();
  }
};

const handleDelete = async (id) => {
  openConfirm(id, "確定要刪除這位醫生嗎？")
}

const handleSave = async () => {
  if (!formData.value.name || formData.value.room === null) {
    alert('請輸入醫師名稱並選擇診間');
    return;
  }
  try {
    if (editingId.value !== null && editingId.value !== undefined) {
      await DoctorService.updateDoctor(editingId.value, formData.value);
    } else {
      await DoctorService.createDoctor(formData.value);
    }
    await loadData();
    showModal.value = false;
  } catch (error) {
    alert(error.message || '儲存失敗');
  }
}

const roomNameMap = computed(() => {
  const map = {};
  for (const r of availableRooms.value || []) {
    map[Number(r.id)] = String(r.name);
  }
  return map;
});

const subjectNameMap = computed(() => {
  const map = {};
  for (const s of subjects.value || []) {
    map[Number(s.id)] = String(s.name);
  }
  return map;
});

const getRoomName = (id) => {
  const num = Number(id);
  if (num === 0) return '未指派';
  return roomNameMap.value[num] ?? String(id ?? '');
};

const getDepartmentName = (id) => {
  const num = Number(id);
  return subjectNameMap.value[num] ?? String(id ?? '');
};
</script>

<style scoped>
.cursor-pointer {
  cursor: pointer;
}
</style>