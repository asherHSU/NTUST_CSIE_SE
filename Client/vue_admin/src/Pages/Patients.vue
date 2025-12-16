<template>
  <Layout>
    <div class="space-y-4 p-6">
      <div>
        <h2 class="text-xl font-bold text-slate-800">Manage Patients</h2>
      </div>

      <!-- Search and Actions Bar -->
      <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between mb-4">
        <div class="relative flex-1 max-w-sm">
          <Search class="absolute left-3 top-2.5 h-4 w-4 text-gray-400" />
          <input
            type="text"
            placeholder="Search patients..."
            v-model="searchTerm"
            class="w-full rounded border border-gray-300 bg-white pl-9 pr-4 py-2 text-sm text-slate-900 placeholder:text-gray-400 outline-none focus:ring-1 focus:ring-slate-800"
          />
        </div>
        <button
          @click="handleAdd"
          class="flex items-center space-x-2 rounded bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800 shadow-sm"
        >
          <Plus class="h-4 w-4" />
          <span>Add Patient</span>
        </button>
      </div>

      <!-- 表格 -->
      <div class="overflow-hidden rounded border border-gray-200 bg-white shadow-sm">
        <table class="w-full">
          <thead>
            <tr class="border-b border-gray-200 bg-gray-50 text-xs text-slate-600 uppercase tracking-wider font-semibold">
              <th @click="sortBy('id')" class="px-4 py-2 text-left cursor-pointer w-[10%]">ID <span v-if="sortKey === 'id'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
              <th @click="sortBy('name')" class="px-4 py-2 text-left cursor-pointer w-[20%]">Name <span v-if="sortKey === 'name'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
              <th @click="sortBy('gender')" class="px-4 py-2 text-left cursor-pointer w-[10%]">Gender <span v-if="sortKey === 'gender'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
              <th @click="sortBy('birthday')" class="px-4 py-2 text-left cursor-pointer w-[20%]">Birthday <span v-if="sortKey === 'birthday'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
              <th @click="sortBy('idNumber')" class="px-4 py-2 text-left cursor-pointer w-[25%]">ID Number <span v-if="sortKey === 'idNumber'">{{ sortOrder === 'asc' ? '▲' : '▼' }}</span></th>
              <th class="px-4 py-2 text-left w-[15%]">Actions</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100">
            <tr v-if="sortedAndFilteredPatients.length > 0" v-for="patient in sortedAndFilteredPatients" :key="patient.id" class="hover:bg-gray-50 transition-colors">
              <td class="px-4 py-2 text-sm font-medium text-slate-900">{{ patient.id }}</td>
              <td class="px-4 py-2 text-sm text-slate-700">{{ patient.name }}</td>
              <td class="px-4 py-2 text-sm text-slate-600 capitalize">{{ patient.gender }}</td>
              <td class="px-4 py-2 text-sm text-slate-600">{{ patient.birthday }}</td>
              <td class="px-4 py-2 text-sm text-slate-600 font-mono">{{ patient.idNumber }}</td>
              <td class="px-4 py-2 text-sm">
                <div class="flex space-x-1">
                  <button @click="handleEdit(patient)" class="p-1 text-slate-400 hover:text-slate-800 hover:bg-gray-100 rounded transition-colors"><Edit2 class="h-4 w-4" /></button>
                  <button @click="handleDelete(patient.id)" class="p-1 text-slate-400 hover:text-red-600 hover:bg-red-50 rounded transition-colors"><Trash2 class="h-4 w-4" /></button>
                  <button @click="handleViewHistory(patient)" class="px-2 py-0.5 text-xs border border-gray-300 rounded hover:bg-gray-100 text-slate-600 transition-colors">History</button>
                </div>
              </td>
            </tr>
             <tr v-if="sortedAndFilteredPatients.length === 0">
              <td colspan="6" class="px-4 py-8 text-center text-slate-400 text-sm italic">No patients found.</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Add/Edit Modal -->
      <div v-if="showAddEditModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-[1px]">
        <div class="w-full max-w-md rounded bg-white p-6 shadow-lg border border-gray-200">
          <h3 class="mb-4 text-base font-bold text-slate-800">{{ editingId !== null ? 'Edit Patient' : 'Add Patient' }}</h3>
          <div class="space-y-3">
            <div>
              <label class="text-xs font-bold text-slate-500 mb-1 block">Name</label>
              <input type="text" v-model="formData.name" class="w-full rounded border border-gray-300 p-2 text-sm focus:ring-1 focus:ring-slate-800 outline-none" />
            </div>
            <div>
              <label class="text-xs font-bold text-slate-500 mb-1 block">Gender</label>
              <select v-model="formData.gender" class="w-full rounded border border-gray-300 p-2 text-sm focus:ring-1 focus:ring-slate-800 outline-none bg-white">
                <option value="">Select</option>
                <option value="male">Male</option>
                <option value="female">Female</option>
                <option value="other">Other</option>
              </select>
            </div>
            <div>
              <label class="text-xs font-bold text-slate-500 mb-1 block">Birthday</label>
              <input type="date" v-model="formData.birthday" class="w-full rounded border border-gray-300 p-2 text-sm focus:ring-1 focus:ring-slate-800 outline-none" />
            </div>
            <div>
              <label class="text-xs font-bold text-slate-500 mb-1 block">ID Number</label>
              <input type="text" v-model="formData.idNumber" class="w-full rounded border border-gray-300 p-2 text-sm focus:ring-1 focus:ring-slate-800 outline-none" />
            </div>
          </div>
          <div class="mt-6 flex space-x-2 justify-end">
            <button @click="showAddEditModal = false" class="px-3 py-1.5 rounded border border-gray-200 text-sm font-medium text-slate-600 hover:bg-gray-50">Cancel</button>
            <button @click="handleSave" :disabled="!formData.name" class="px-3 py-1.5 rounded bg-slate-900 text-sm font-medium text-white hover:bg-slate-800 disabled:opacity-50">Save</button>
          </div>
        </div>
      </div>

      <!-- History Modal -->
      <div v-if="showHistoryModal && selectedPatient" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-[1px]">
        <div class="w-full max-w-2xl rounded bg-white p-6 shadow-lg border border-gray-200">
          <h3 class="mb-4 text-base font-bold text-slate-800">Registration History</h3>
          <div class="mb-4 text-sm text-slate-700 bg-gray-50 p-3 rounded border border-gray-200 flex justify-between">
            <span><strong>Name:</strong> {{ selectedPatient.name }}</span>
            <span><strong>ID:</strong> {{ selectedPatient.id }}</span>
          </div>
          
          <div class="flex justify-end mb-2">
            <button @click="handleAddNewHistory" class="flex items-center space-x-1 rounded bg-slate-900 px-3 py-1 text-xs font-medium text-white hover:bg-slate-800">
              <Plus class="h-3 w-3" /><span>New</span>
            </button>
          </div>

          <div class="h-56 overflow-y-auto rounded border border-gray-200">
            <table v-if="registrationHistory.length > 0" class="w-full text-sm">
              <thead>
              <tr class="bg-gray-50 border-b border-gray-200 text-xs text-slate-500 font-semibold uppercase">
                <th class="text-left px-3 py-2">Date</th>
                <th class="text-left px-3 py-2">Time</th>
                <th class="text-left px-3 py-2">Dept</th>
                <th class="text-left px-3 py-2">Doctor</th>
                <th class="text-left px-3 py-2">State</th>
                <th class="text-left px-3 py-2">Actions</th>
              </tr>
              </thead>
              <tbody class="divide-y divide-gray-100">
              <tr v-for="history in registrationHistory" :key="history.id" class="hover:bg-gray-50 transition-colors">
                <td class="px-3 py-2 text-slate-700">{{ history.date }}</td>
                <td class="px-3 py-2 text-slate-700">{{ history.time }}</td>
                <td class="px-3 py-2"><span class="bg-gray-100 px-1.5 py-0.5 rounded text-xs border border-gray-200 text-slate-600">{{ history.department }}</span></td>
                <td class="px-3 py-2 text-slate-700">{{ history.doctor }}</td>
                <td class="px-3 py-2 text-slate-700">{{ history.stateName }}</td>
                <td class="px-3 py-2">
                  <button @click="handleEditHistory(history)" class="mr-2 text-slate-400 hover:text-slate-800"><Edit2 class="h-3 w-3"/></button>
                  <button @click="handleDeleteHistory(history.id)" class="text-slate-400 hover:text-red-600"><Trash2 class="h-3 w-3"/></button>
                </td>
              </tr>
              </tbody>
            </table>
            <div v-else class="text-center p-4 text-sm text-slate-400 italic">No history found.</div>
          </div>
          <div class="mt-4 text-right">
            <button @click="showHistoryModal = false" class="rounded px-4 py-1.5 text-sm font-medium text-slate-600 hover:bg-gray-100 border border-gray-300">Close</button>
          </div>
        </div>
      </div>

      <!-- Add/Edit History Form Modal -->
      <div v-if="showHistoryFormModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-[1px]">
        <div class="w-full max-w-md rounded bg-white p-6 shadow-lg border border-gray-200">
          <h3 class="mb-4 text-base font-bold text-slate-800">{{ editingHistoryId ? 'Edit Record' : 'Add Record' }}</h3>
          <div class="space-y-3">
            <div class="grid grid-cols-2 gap-3">
               <div><label class="text-xs font-bold text-slate-500 mb-1 block">Date</label><input type="date" v-model="historyFormData.date" class="w-full p-2 border rounded text-sm outline-none focus:ring-1 focus:ring-slate-800"/></div>
               <div><label class="text-xs font-bold text-slate-500 mb-1 block">Time</label><input type="time" v-model="historyFormData.time" class="w-full p-2 border rounded text-sm outline-none focus:ring-1 focus:ring-slate-800"/></div>
            </div>
            <div>
              <label class="text-xs font-bold text-slate-500 mb-1 block">Department</label>
              <select v-model="historyFormData.department" class="w-full p-2 border rounded text-sm outline-none focus:ring-1 focus:ring-slate-800 bg-white">
                <option value="">Select</option>
                <option v-for="dept in availableDepartments" :key="dept.id" :value="dept.name">{{ dept.name }}</option>
              </select>
            </div>
            <div>
              <label class="text-xs font-bold text-slate-500 mb-1 block">Doctor</label>
              <select v-model="historyFormData.doctor" class="w-full p-2 border rounded text-sm outline-none focus:ring-1 focus:ring-slate-800 bg-white">
                <option value="">Select</option>
                <option v-for="doc in filteredDoctors" :key="doc.id" :value="doc.name">{{ doc.name }}</option>
              </select>
            </div>
          </div>
          <div class="mt-6 flex justify-end gap-2">
            <button @click="showHistoryFormModal = false" class="px-3 py-1.5 border rounded text-sm hover:bg-gray-50 text-slate-600">Cancel</button>
            <button @click="handleSaveHistory" class="px-3 py-1.5 bg-slate-900 text-white rounded text-sm hover:bg-slate-800">Save</button>
          </div>
        </div>
      </div>

      <!-- Confirm Dialog -->
      <div v-if="showConfirmDialog" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-[1px]">
        <div class="w-full max-w-sm rounded bg-white p-5 shadow-lg border border-gray-200">
          <h3 class="mb-2 text-base font-bold text-slate-800">確認刪除</h3>
          <p class="text-sm text-slate-600 mb-4">{{ confirmMessage }}</p>
          <div class="flex justify-end gap-2">
            <button @click="cancelConfirm" class="px-3 py-1.5 border rounded text-sm hover:bg-gray-50 text-slate-600">取消</button>
            <button @click="confirmAction" class="px-3 py-1.5 bg-red-600 text-white rounded text-sm hover:bg-red-700">刪除</button>
          </div>
        </div>
      </div>
    </div>
  </Layout>
</template>
<script setup>
import { ref, computed, onMounted, watch, onUnmounted } from 'vue'
import { Search, Plus, Edit2, Trash2 } from 'lucide-vue-next'
import Layout from '@/components/layout.vue'
import { PatientService } from '@/services/PatientService.js'
import { DataService } from '@/services/DataService.js'

// Patient list state
const patients = ref([])
const searchTerm = ref('')
const showAddEditModal = ref(false)
const editingId = ref(null)
const sortKey = ref('id');
const sortOrder = ref('asc');
const formData = ref({
  name: "",
  gender: "",
  birthday: "",
  idNumber: "",
})

// History state
const showHistoryModal = ref(false)
const selectedPatient = ref(null)
const registrationHistory = ref([])
const isLoadingHistory = ref(false)

// History form state
const showHistoryFormModal = ref(false)
const editingHistoryId = ref(null)
const historyFormData = ref({
  department: '',
  doctor: '',
  date: '',
  time: '' // 新增：時間（'HH:MM'）
});
const isInitializingHistoryForm = ref(false);

// Dropdown data state
const availableDepartments = ref([])
const availableDoctors = ref([])

const refreshInterval = ref(null); // Add this line

const filteredDoctors = computed(() => {
  if (!historyFormData.value.department) {
    return availableDoctors.value;
  }
  const selectedDept = availableDepartments.value.find(
    (dept) => dept.name === historyFormData.value.department
  );
  if (!selectedDept) {
    return [];
  }
  return availableDoctors.value.filter(
    (doctor) => doctor.subject === selectedDept.id
  );
});

watch(() => historyFormData.value.department, () => {
  historyFormData.value.doctor = '';
});


const loadPatients = async () => {
  try {
    patients.value = await PatientService.getAllPatients();
  } catch (error) {
    alert(error.message || '無法載入病患資料');
  }
}

const loadDropdownData = async () => {
  try {
    const [depts, docs] = await Promise.all([
      DataService.getDepartments(),
      DataService.getDoctors(),
    ]);
    availableDepartments.value = depts;
    availableDoctors.value = docs;
  } catch (error) {
    alert(error.message || '無法載入下拉選單資料');
  }
}

onMounted(() => {
  loadPatients();
  loadDropdownData();
  refreshInterval.value = setInterval(() => {
    loadPatients();
    loadDropdownData();
  }, 5000); // Refresh every 5 seconds
});

onUnmounted(() => {
  if (refreshInterval.value) {
    clearInterval(refreshInterval.value);
  }
});

const sortedAndFilteredPatients = computed(() => {
  if (!Array.isArray(patients.value)) return [];

  let filtered = patients.value.filter(
    (patient) =>
      (patient.name && patient.name.toLowerCase().includes(searchTerm.value.toLowerCase())) ||
      (String(patient.id).toLowerCase().includes(searchTerm.value.toLowerCase())) ||
      (patient.idNumber && patient.idNumber.toLowerCase().includes(searchTerm.value.toLowerCase()))
  );

  return filtered.sort((a, b) => {
    const valA = a[sortKey.value];
    const valB = b[sortKey.value];
    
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


// --- Patient CRUD ---
const handleAdd = () => {
  editingId.value = null;
  formData.value = { name: "", gender: "male", birthday: "", idNumber: "" }
  showAddEditModal.value = true
}

const handleEdit = (patient) => {
  editingId.value = patient.id;
  formData.value = { ...patient, birthday: new Date(patient.birthday).toISOString().slice(0,10) }
  showAddEditModal.value = true
}

const handleDelete = async (id) => {
  openConfirm("確定要刪除這位病患嗎？", async () => {
    try {
      await PatientService.deletePatient(id);
      await loadPatients();
    } catch (error) {
      alert(error.message || '刪除失敗');
    }
  });
}

const handleSave = async () => {
  if (!formData.value.name || !formData.value.gender || !formData.value.birthday || !formData.value.idNumber) {
    alert('請填寫所有必填欄位');
    return;
  }
  try {
    if (editingId.value !== null && editingId.value !== undefined) {
      await PatientService.updatePatient(editingId.value, formData.value);
    } else {
      await PatientService.createPatient(formData.value);
    }
    await loadPatients(); 
    showAddEditModal.value = false; 
  } catch (error) {
    alert(error.message || '儲存失敗');
  }
}

// --- History Modal & CRUD ---
const loadRegistrationHistory = async () => {
  if (!selectedPatient.value) return;
  isLoadingHistory.value = true;
  try {
    registrationHistory.value = await PatientService.getPatientHistory(selectedPatient.value.id);
  } catch (error) {
    alert(error.message || '無法載入掛號紀錄');
  } finally {
    isLoadingHistory.value = false;
  }
};

const handleViewHistory = async (patient) => {
  selectedPatient.value = patient
  showHistoryModal.value = true
  await loadRegistrationHistory();
}

const handleAddNewHistory = () => {
  editingHistoryId.value = null;
  const now = new Date();
  const hh = String(now.getHours()).padStart(2, '0');
  const mm = String(now.getMinutes()).padStart(2, '0');

  isInitializingHistoryForm.value = true;
  historyFormData.value = { 
    department: '', 
    doctor: '', 
    date: new Date().toISOString().slice(0, 10),
    time: `${hh}:${mm}`
  };
  isInitializingHistoryForm.value = false;

  showHistoryFormModal.value = true;
};

const handleEditHistory = (historyRecord) => {
  editingHistoryId.value = historyRecord.id;
  historyFormData.value = { ...historyRecord };
  showHistoryFormModal.value = true;
};

const handleDeleteHistory = async (historyId) => {
  openConfirm('確定要刪除這筆掛號紀錄嗎？', async () => {
    try {
      await PatientService.deleteHistory(selectedPatient.value.id, historyId);
      await loadRegistrationHistory();
    } catch (error) {
      alert(error.message || '刪除掛號紀錄失敗');
    }
  });
};

const handleSaveHistory = async () => {
  if (!historyFormData.value.department || !historyFormData.value.doctor || !historyFormData.value.date || !historyFormData.value.time) {
    alert('請填寫所有掛號紀錄欄位');
    return;
  }
  try {
    const { date, time } = historyFormData.value;
    // 組合為 YYYY-MM-DDTHH:mm:ss+08:00
    const isoWithTZ = `${date} ${time}:00+08:00`;

    const payload = { ...historyFormData.value, date: isoWithTZ }; // 用 date 欄攜帶完整時間字串

    if (editingHistoryId.value) {
      await PatientService.updateHistory(selectedPatient.value.id, editingHistoryId.value, payload);
    } else {
      await PatientService.createHistory(selectedPatient.value.id, payload);
    }
    await loadRegistrationHistory();
    showHistoryFormModal.value = false;
  } catch (error) {
    alert(error.message || '儲存掛號紀錄失敗');
  }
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
  confirmMessage.value = '';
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
</script>

<style>
.cursor-pointer {
  cursor: pointer;
}
</style>