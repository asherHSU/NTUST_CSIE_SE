<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import Layout from '../components/layout.vue';
import { 
  User, 
  Clock,
  UserMinus,
  Check,
  X,
  PhoneCall,
  UserCheck,
  UserX,
  CheckCircle,
  XCircle,
  Volume2 // 新增 icon 用於叫號顯示
} from 'lucide-vue-next';
import { RoomControlService, REG_STATE } from '@/services/RoomControlService.js';

// --- Component State ---
const rooms = ref({});
const selectedRoomId = ref('');
const isLoading = ref(true);
const refreshInterval = ref(null);
const activeTab = ref('queue'); // 'queue' | 'missed' | 'not_checked_in' | 'completed'
const selectedPatient = ref(null); // The patient currently selected for viewing/action

// --- Computed Properties ---
const roomData = computed(() => rooms.value[selectedRoomId.value] || null);
const isDisabled = computed(() => !roomData.value || roomData.value.isDisabled);

/**
 * The patient to display in the main panel.
 * Shows the selected patient if one is clicked, otherwise shows the currently called patient.
 */
const displayPatient = computed(() => {
  if (selectedPatient.value) {
    return {
      number: selectedPatient.value.number,
      name: selectedPatient.value.name,
      id: selectedPatient.value.id,
      state: selectedPatient.value.state,
    };
  }
  if (roomData.value) {
    return {
      number: roomData.value.currentPatientNumber,
      name: roomData.value.currentPatientName,
      id: roomData.value.currentRegisterId,
      state: null, // We don't know the state of the *current* patient without searching
    };
  }
  return { number: '—', name: '—', id: null, state: null };
});

const stateMap = {
  [REG_STATE.NOT_CHECKED_IN]: '未報到',
  [REG_STATE.CHECKED_IN]: '已報到',
  [REG_STATE.PASSED]: '已過號',
  [REG_STATE.COMPLETED]: '已看診',
};

const displayPatientState = computed(() => {
  if (selectedPatient.value && selectedPatient.value.state !== null && stateMap[selectedPatient.value.state]) {
    return stateMap[selectedPatient.value.state];
  }
  // If no patient is selected, or if selected patient has no state, or if currentPatient is displayed
  if (!selectedPatient.value && roomData.value && roomData.value.currentRegisterId) {
    // Attempt to find the state of the current patient from the roomData's queues
    const allRegs = [...roomData.value.queue, ...roomData.value.missedQueue, ...roomData.value.notCheckedInQueue, ...roomData.value.completedQueue];
    const currentReg = allRegs.find(r => r.id === roomData.value.currentRegisterId);
    if (currentReg && currentReg.state !== null && stateMap[currentReg.state]) {
      return stateMap[currentReg.state];
    }
  }
  return '';
});


const isCurrentlyCalled = computed(() => {
  if (selectedPatient.value && roomData.value && selectedPatient.value.number) {
    return roomData.value.currentPatientNumber === selectedPatient.value.number;
  }
  // If no patient is selected, then the displayPatient IS the current patient by default
  if (!selectedPatient.value && roomData.value && roomData.value.currentPatientNumber > 0) {
    // If a current patient is shown and no patient is selected in the list, then it IS the called patient
    return true;
  }
  return false;
});

const statusBadgeClass = computed(() => {
  let state = null;
  if (selectedPatient.value && selectedPatient.value.state !== null) {
    state = selectedPatient.value.state;
  } else if (!selectedPatient.value && roomData.value && roomData.value.currentRegisterId) {
    const allRegs = [...roomData.value.queue, ...roomData.value.missedQueue, ...roomData.value.notCheckedInQueue, ...roomData.value.completedQueue];
    const currentReg = allRegs.find(r => r.id === roomData.value.currentRegisterId);
    if (currentReg) {
      state = currentReg.state;
    }
  }

  // 使用邊框風格，保持灰階基調
  switch (state) {
    case REG_STATE.CHECKED_IN:
      return 'border border-blue-200 text-blue-600 bg-blue-50';
    case REG_STATE.PASSED:
      return 'border border-amber-200 text-amber-600 bg-amber-50';
    case REG_STATE.COMPLETED:
      return 'border border-green-200 text-green-600 bg-green-50';
    case REG_STATE.NOT_CHECKED_IN:
      return 'border border-gray-200 text-gray-500 bg-gray-50';
    default:
      return 'border border-gray-200 text-gray-400';
  }
});


// --- Data Fetching ---
const loadAllRoomData = async () => {
  try {
    const data = await RoomControlService.getAllRoomData();
    
    // If a patient is selected, find their updated data and refresh the selection
      if (selectedPatient.value) {
        let found = false;
        for (const key in data) {
          const room = data[key];
          const allQueues = [...room.queue, ...room.missedQueue, ...room.notCheckedInQueue, ...room.completedQueue];
          const updatedPatient = allQueues.find(p => p.id === selectedPatient.value.id);
          
          if (updatedPatient) {
            selectedPatient.value = updatedPatient;
            found = true;
            break;
          }
          // Check if the selected patient is now the current patient of this room
          if (room.currentRegisterId === selectedPatient.value.id) {
            selectedPatient.value = {
              id: room.currentRegisterId,
              name: room.currentPatientName,
              number: room.currentPatientNumber,
              state: REG_STATE.CHECKED_IN // Assuming a called patient is checked in
            };
            found = true;
            break;
          }
        }
        if (!found) selectedPatient.value = null; // Patient no longer exists anywhere
      }
    
    rooms.value = data;
    
    // Init default room selection
    if (!selectedRoomId.value && Object.keys(data).length > 0) {
      if (!rooms.value[selectedRoomId.value]) {
         selectedRoomId.value = Object.keys(data)[0];
      }
    }
  } catch (error) {
    console.error('Failed to load room data:', error);
  } finally {
    isLoading.value = false;
  }
};

onMounted(() => {
  loadAllRoomData();
  refreshInterval.value = setInterval(loadAllRoomData, 5000); 

  // [FIX] Add visibility change listener to force refresh on tab focus
  const handleVisibilityChange = () => {
    if (document.visibilityState === 'visible') {
      loadAllRoomData();
    }
  };
  document.addEventListener('visibilitychange', handleVisibilityChange);
  
  onUnmounted(() => {
    if (refreshInterval.value) {
      clearInterval(refreshInterval.value);
    }
    document.removeEventListener('visibilitychange', handleVisibilityChange);
  });
});

onUnmounted(() => {
  // This is a failsafe, but the main logic is now inside onMounted
  if (refreshInterval.value) {
    clearInterval(refreshInterval.value);
  }
});

// --- Event Handlers ---

const handleRoomChange = (id) => {
  if (rooms.value[id]) {
    selectedRoomId.value = id;
    selectedPatient.value = null; // Clear selection when changing rooms
  }
};

const handleSelectPatient = (patient) => {
  // If the same patient is clicked again, deselect them. Otherwise, select the new patient.
  if (selectedPatient.value && selectedPatient.value.id === patient.id) {
    selectedPatient.value = null;
  } else {
    selectedPatient.value = patient;
  }
};

const toggleDisableRoom = async () => {
  if (!roomData.value) return;
  try {
    roomData.value.isDisabled = !roomData.value.isDisabled; // Invert the isDisabled state
    await RoomControlService.toggleRoomStatus(roomData.value);
    await loadAllRoomData();
  } catch (error) {
    alert('Failed to toggle room status.');
  }
};

/**
 * Changes the state of the currently selected patient.
 * @param {number} newState - The new state from REG_STATE
 */
const handleChangePatientState = async (newState) => {
  if (!selectedPatient.value || isDisabled.value) return;
  try {
    isLoading.value = true;
    await RoomControlService.changeRegisterState(selectedPatient.value.id, newState);
    // After changing state, the patient might move to a different queue.
    // We'll clear the selection and let the next refresh show the result.
    selectedPatient.value = null;
    await loadAllRoomData();
  } catch (error) {
    console.error('Failed to change patient state:', error);
    alert('Failed to update patient status.');
  } finally {
    isLoading.value = false;
  }
};

/**
 * Calls the currently selected patient, making them the "current" patient for the room.
 */
const handleCallPatient = async () => {
  if (!selectedPatient.value || isDisabled.value) return;
  
  // You can't call a patient who is already done.
  if (selectedPatient.value.state === REG_STATE.COMPLETED) {
    alert("This patient's consultation is complete.");
    return;
  }

  try {
    isLoading.value = true;
    const clinicId = parseInt(selectedRoomId.value, 10);
    const targetNum = selectedPatient.value.number;

    await RoomControlService.gotoRegister(clinicId, targetNum);
    
    // After calling, clear the selection. The main display will now show the newly called patient.
    await loadAllRoomData();

  } catch (error) {
    console.error('Failed to call patient:', error);
    alert('Failed to call patient.');
  } finally {
    isLoading.value = false;
  }
};


defineOptions({ name: 'RoomControl' });
</script>

<template>
  <Layout>
    <div class="min-h-screen bg-transparent p-6 space-y-5">
      
      <!-- Header Area: 增加了 padding (py-2) 讓標題與邊緣有點距離 -->
      <div class="flex flex-col md:flex-row md:items-center justify-between gap-4 py-2">
        <div>
          <h2 class="text-2xl font-bold tracking-tight text-slate-800">Room Control</h2>
        </div>
        
        <!-- Room Selector & Status Toggle -->
        <div v-if="roomData" class="flex items-center gap-3 bg-white p-2 rounded-lg shadow-sm border border-gray-200">
          <select
            :value="selectedRoomId"
            @change="handleRoomChange($event.target.value)"
            class="h-9 rounded-md border-transparent bg-transparent py-0 pl-2 pr-8 text-sm focus:ring-1 focus:ring-slate-500 font-bold text-slate-700 outline-none cursor-pointer"
          >
            <option
              v-for="([id, data]) in Object.entries(rooms)"
              :key="id"
              :value="id"
            >
              {{ data.name }} ({{ data.department }})
            </option>
          </select>
          
          <div class="h-6 w-px bg-gray-200 mx-1"></div>

          <button
            @click="toggleDisableRoom"
            :class="[
              'px-3 py-1.5 rounded-md text-xs font-bold transition-all duration-200 shadow-sm flex items-center gap-2 border',
              isDisabled
                ? 'bg-red-50 text-red-600 border-red-200 hover:bg-red-100'
                : 'bg-green-50 text-green-600 border-green-200 hover:bg-green-100'
            ]"
          >
            <div :class="['w-2 h-2 rounded-full', isDisabled ? 'bg-red-500' : 'bg-green-500']"></div>
            {{ isDisabled ? 'Stopped' : 'Active' }}
          </button>
        </div>
      </div>

      <!-- Loading State -->
      <div v-if="isLoading && !roomData" class="flex justify-center items-center h-64">
        <div class="flex flex-col items-center gap-3 text-gray-400">
          <div class="w-8 h-8 border-4 border-gray-200 border-t-slate-600 rounded-full animate-spin"></div>
          <div class="animate-pulse font-medium text-sm">Loading clinic data...</div>
        </div>
      </div>

      <!-- Main Content -->
      <div v-else-if="roomData" class="grid grid-cols-1 lg:grid-cols-12 gap-6">
        
        <!-- Left Column: Current Status & Controls (7 cols) -->
        <div class="lg:col-span-7 space-y-6">
          
          <!-- Current Patient Card -->
          <div class="relative overflow-hidden rounded-xl border border-gray-200 bg-white shadow-sm transition-all h-full flex flex-col">
            <!-- Disabled Overlay -->
            <div v-if="isDisabled" class="absolute inset-0 z-10 bg-gray-50/90 backdrop-blur-[1px] flex flex-col items-center justify-center">
              <span class="text-lg font-bold text-slate-500">Room Paused</span>
              <button @click="toggleDisableRoom" class="mt-2 text-blue-600 text-sm font-bold hover:underline">Resume</button>
            </div>

            <div class="p-8 flex-1 flex flex-col justify-between">
              <div class="flex justify-between items-start mb-8">
                <div>
                  <h3 class="text-xs font-bold text-gray-400 uppercase tracking-widest mb-2 flex items-center gap-2">
                    {{ selectedPatient ? 'SELECTED PATIENT' : 'CURRENT PATIENT' }}
                    <!-- 狀態標籤移到這裡，更整潔 -->
                    <span v-if="displayPatientState" :class="['px-2 py-0.5 rounded text-[10px] tracking-normal font-bold uppercase', statusBadgeClass]">
                      {{ displayPatientState }}
                    </span>
                  </h3>
                  <div class="flex items-baseline gap-4 mt-1">
                    <span class="text-7xl font-black text-slate-800 tracking-tighter leading-none">{{ displayPatient.number }}</span>
                    
                    <div class="flex flex-col justify-end">
                      <span class="text-3xl font-bold text-slate-600 truncate max-w-[250px] leading-tight">
                        {{ displayPatient.name }}
                      </span>
                      
                      <!-- 叫號狀態顯示優化 -->
                      <div v-if="isCurrentlyCalled" class="flex items-center gap-1.5 mt-2 text-cyan-600 font-bold text-sm animate-pulse">
                         <Volume2 class="w-4 h-4"/>
                         <span>Calling Now</span>
                      </div>
                    </div>
                  </div>
                </div>
                <div class="text-right">
                   <div class="bg-gray-100 text-slate-600 px-3 py-1 rounded-full text-xs font-bold inline-flex items-center mb-1">
                      <User class="w-3 h-3 mr-1.5"/>
                      {{ roomData.currentDoctor }}
                   </div>
                   <div class="text-[10px] font-bold text-gray-400 uppercase tracking-wide">
                      Dept: {{ roomData.department }}
                   </div>
                </div>
              </div>

              <!-- Primary Actions (Use Grey/White contrast) -->
              <div class="space-y-4 mt-auto">
                <!-- 調整 grid gap 讓按鈕分佈更均勻 -->
                <div class="grid grid-cols-2 md:grid-cols-4 gap-3">
                  <button @click="handleChangePatientState(REG_STATE.NOT_CHECKED_IN)" :disabled="!selectedPatient || isDisabled" class="p-4 rounded-lg flex flex-col items-center gap-1 border border-gray-200 bg-white text-gray-500 hover:bg-gray-50 hover:border-gray-300 transition-all disabled:opacity-50">
                    <UserX class="w-5 h-5"/>
                    <span class="text-xs font-bold">未報到</span>
                  </button>
                  <button @click="handleChangePatientState(REG_STATE.CHECKED_IN)" :disabled="!selectedPatient || isDisabled" class="p-4 rounded-lg flex flex-col items-center gap-1 border border-blue-200 bg-blue-50 text-blue-600 hover:bg-blue-100 transition-all disabled:opacity-50">
                    <UserCheck class="w-5 h-5"/>
                    <span class="text-xs font-bold">已報到</span>
                  </button>
                   <button @click="handleChangePatientState(REG_STATE.PASSED)" :disabled="!selectedPatient || isDisabled" class="p-4 rounded-lg flex flex-col items-center gap-1 border border-amber-200 bg-amber-50 text-amber-600 hover:bg-amber-100 transition-all disabled:opacity-50">
                    <X class="w-5 h-5"/>
                    <span class="text-xs font-bold">已過號</span>
                  </button>
                  <button @click="handleChangePatientState(REG_STATE.COMPLETED)" :disabled="!selectedPatient || isDisabled" class="p-4 rounded-lg flex flex-col items-center gap-1 border border-green-200 bg-green-50 text-green-600 hover:bg-green-100 transition-all disabled:opacity-50">
                    <Check class="w-5 h-5"/>
                    <span class="text-xs font-bold">已看診</span>
                  </button>
                </div>
                 <!-- 加大叫號按鈕並填滿寬度 -->
                 <button @click="handleCallPatient" :disabled="!selectedPatient || isDisabled" class="w-full p-5 font-bold text-xl rounded-xl flex items-center justify-center gap-3 bg-slate-900 text-white hover:bg-slate-800 shadow-md transition-all active:scale-[0.99] disabled:opacity-50 disabled:shadow-none mt-2">
                    <PhoneCall class="w-6 h-6"/>
                    <span>叫號 (Call Patient)</span>
                  </button>
              </div>

            </div>
          </div>
        </div>

        <!-- Right Column: Lists (5 cols) -->
        <div class="lg:col-span-5 flex flex-col h-full min-h-[500px]">
          <div class="bg-white rounded-xl shadow-sm border border-gray-200 flex-1 flex flex-col overflow-hidden">
            
            <!-- Tabs Header -->
            <div class="flex border-b border-gray-200 bg-gray-50">
              <button 
                @click="activeTab = 'queue'"
                :class="['flex-1 py-3 text-xs font-bold text-center transition-all', activeTab === 'queue' ? 'bg-white text-gray-900 shadow-sm border-t-2 border-gray-900' : 'text-gray-400 hover:text-gray-600 hover:bg-gray-100']"
              >
                Waiting ({{ roomData.queue.length }})
              </button>
              <button 
                @click="activeTab = 'missed'"
                :class="['flex-1 py-3 text-xs font-bold text-center transition-all', activeTab === 'missed' ? 'bg-white text-gray-900 shadow-sm border-t-2 border-amber-500' : 'text-gray-400 hover:text-gray-600 hover:bg-gray-100']"
              >
                Missed ({{ roomData.missedQueue.length }})
              </button>
              <button 
                @click="activeTab = 'not_checked_in'"
                :class="['flex-1 py-3 text-xs font-bold text-center transition-all', activeTab === 'not_checked_in' ? 'bg-white text-gray-900 shadow-sm border-t-2 border-gray-400' : 'text-gray-400 hover:text-gray-600 hover:bg-gray-100']"
              >
                Later ({{ roomData.notCheckedInQueue.length }})
              </button>
              <button 
                @click="activeTab = 'completed'"
                :class="['flex-1 py-3 text-xs font-bold text-center transition-all', activeTab === 'completed' ? 'bg-white text-gray-900 shadow-sm border-t-2 border-green-500' : 'text-gray-400 hover:text-gray-600 hover:bg-gray-100']"
              >
                Done ({{ roomData.completedQueue.length }})
              </button>
            </div>

            <!-- List Content -->
            <div class="flex-1 overflow-y-auto p-4 space-y-3 bg-white">
              
              <!-- Waiting Queue -->
              <template v-if="activeTab === 'queue'">
                <div v-if="roomData.queue.length === 0" class="h-full flex flex-col items-center justify-center text-gray-300">
                  <User class="w-10 h-10 mb-2 opacity-50" />
                  <p class="text-xs font-medium">No patients waiting</p>
                </div>
                <div 
                  v-for="p in roomData.queue" 
                  :key="p.id"
                  @click="handleSelectPatient(p)"
                  :class="['group flex items-center justify-between p-4 rounded-lg border transition-all cursor-pointer', selectedPatient?.id === p.id ? 'border-gray-800 ring-1 ring-gray-800 bg-gray-50' : 'border-gray-200 bg-white hover:border-gray-300']"
                >
                  <div class="flex items-center gap-4">
                    <span class="w-10 h-10 flex items-center justify-center bg-gray-100 text-gray-700 font-bold rounded-md text-base border border-gray-200">
                      {{ p.number }}
                    </span>
                    <div>
                      <div class="font-bold text-gray-800 text-sm">{{ p.name }}</div>
                      <div class="text-[10px] text-gray-400 flex items-center gap-1 font-medium">
                        <Clock class="w-3 h-3" /> {{ p.arrivalTime }}
                      </div>
                    </div>
                  </div>
                  <div class="text-[10px] font-bold text-green-700 bg-green-50 px-2 py-0.5 rounded border border-green-100">
                    Checked In
                  </div>
                </div>
              </template>

              <!-- Missed Queue -->
              <template v-else-if="activeTab === 'missed'">
                <div v-if="roomData.missedQueue.length === 0" class="h-full flex flex-col items-center justify-center text-gray-300">
                  <XCircle class="w-10 h-10 mb-2 opacity-50" />
                  <p class="text-xs font-medium">No missed patients</p>
                </div>
                <div 
                  v-for="p in roomData.missedQueue" 
                  :key="p.id"
                  @click="handleSelectPatient(p)"
                  :class="['flex items-center justify-between p-4 rounded-lg border transition-all cursor-pointer', selectedPatient?.id === p.id ? 'border-amber-500 ring-1 ring-amber-500 bg-amber-50' : 'border-amber-100 bg-amber-50/50 hover:border-amber-200']"
                >
                  <div class="flex items-center gap-4 opacity-80">
                    <span class="w-10 h-10 flex items-center justify-center bg-white text-amber-600 font-bold rounded-md text-base shadow-sm border border-amber-100">
                      {{ p.number }}
                    </span>
                    <div>
                      <div class="font-bold text-gray-700 text-sm">{{ p.name }}</div>
                      <div class="text-[10px] text-amber-600 font-bold">Missed Call</div>
                    </div>
                  </div>
                </div>
              </template>

               <!-- Not Checked In Queue -->
              <template v-else-if="activeTab === 'not_checked_in'">
                <div v-if="roomData.notCheckedInQueue.length === 0" class="h-full flex flex-col items-center justify-center text-gray-300">
                  <UserMinus class="w-10 h-10 mb-2 opacity-50" />
                  <p class="text-xs font-medium">All checked in</p>
                </div>
                <div 
                  v-for="p in roomData.notCheckedInQueue" 
                  :key="p.id"
                  @click="handleSelectPatient(p)"
                  :class="['flex items-center justify-between p-4 rounded-lg border transition-all cursor-pointer opacity-80', selectedPatient?.id === p.id ? 'border-gray-400 ring-1 ring-gray-400 bg-gray-50' : 'bg-gray-50 border-transparent hover:bg-gray-100']"
                >
                  <div class="flex items-center gap-4">
                    <span class="w-10 h-10 flex items-center justify-center bg-gray-200 text-gray-500 font-bold rounded-md text-base">
                      {{ p.number }}
                    </span>
                    <div>
                      <div class="font-bold text-gray-500 text-sm">{{ p.name }}</div>
                      <div class="text-[10px] text-gray-400 flex items-center gap-1 font-medium">
                        <Clock class="w-3 h-3" /> {{ p.arrivalTime }}
                      </div>
                    </div>
                  </div>
                  <div class="text-[10px] font-bold text-gray-400 bg-gray-200 px-2 py-0.5 rounded">
                    Not Here
                  </div>
                </div>
              </template>

              <!-- Completed Queue -->
              <template v-else-if="activeTab === 'completed'">
                <div v-if="!roomData.completedQueue || roomData.completedQueue.length === 0" class="h-full flex flex-col items-center justify-center text-gray-300">
                  <CheckCircle class="w-10 h-10 mb-2 opacity-50" />
                  <p class="text-xs font-medium">No completed patients</p>
                </div>
                <div 
                  v-for="p in roomData.completedQueue" 
                  :key="p.id"
                  @click="handleSelectPatient(p)"
                  :class="['flex items-center justify-between p-4 rounded-lg border transition-all cursor-pointer opacity-60', selectedPatient?.id === p.id ? 'border-green-500 ring-1 ring-green-500 bg-green-50' : 'bg-white border-gray-100 hover:bg-gray-50']"
                >
                  <div class="flex items-center gap-4">
                    <span class="w-10 h-10 flex items-center justify-center bg-gray-100 text-gray-400 font-bold rounded-md text-base">
                      {{ p.number }}
                    </span>
                    <div>
                      <div class="font-bold text-gray-500 line-through decoration-gray-300">{{ p.name }}</div>
                      <div class="text-[10px] text-green-600 font-bold">Finished</div>
                    </div>
                  </div>
                </div>
              </template>

            </div>
          </div>
        </div>
      </div>
    </div>

  </Layout>
</template>