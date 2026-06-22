import { createRouter, createWebHistory } from "vue-router";
import Login from "../views/Login.vue";
import Dashboard from "../views/Dashboard.vue";
import Monitor from "../views/Monitor.vue";
import Surveillance from "../views/Surveillance.vue";
import Weather from "../views/Weather.vue";
import Finance from "../views/Finance.vue";
import Trace from "../views/Trace.vue";
import Feed from "../views/Feed.vue";
import Users from "../views/Users.vue";
import TracePublic from "../views/TracePublic.vue";
import { isAdmin } from "../utils/auth";

const routes = [
  { path: "/", redirect: "/login" },
  { path: "/login", component: Login },
  { path: "/dashboard", redirect: "/home/dashboard" },
  { path: "/trace/:fishId", component: TracePublic, meta: { public: true } },
  {
    path: "/home",
    component: () => import("../layout/MainLayout.vue"),
    children: [
      { path: "dashboard", component: Dashboard },
      { path: "monitor", component: Monitor },
      { path: "surveillance", component: Surveillance },
      { path: "weather", component: Weather },
      { path: "finance", component: Finance, meta: { adminOnly: true } },
      { path: "feed", component: Feed },
      { path: "trace", component: Trace, meta: { adminOnly: true } },
      { path: "users", component: Users, meta: { adminOnly: true } },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem("token");
  if (to.meta.public) return next();
  if (to.path !== "/login" && !token) return next("/login");
  if (to.meta.adminOnly && !isAdmin()) return next("/monitor");
  next();
});

export default router;
