import { createRouter, createWebHistory } from "vue-router";
import DoctorsPage from "../Pages/Doctors.vue";
import PatientsPage from "../Pages/Patients.vue";
import RoomsPage from "../Pages/Rooms.vue";
import RoomControl from "../Pages/RoomControl.vue";
import NotFound from "../Pages/NotFound.vue";

const routes = [
  { path: "/", redirect: "/doctors" },
  { path: "/doctors", component: DoctorsPage },
  { path: "/patients", component: PatientsPage },
  { path: "/rooms", component: RoomsPage },
  { path: "/room-control", component: RoomControl },
  { path: "/:pathMatch(.*)*", name: "NotFound", component: NotFound },
];

export default createRouter({
  history: createWebHistory(),
  routes,
});