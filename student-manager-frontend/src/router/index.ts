import { createRouter, createWebHistory } from "vue-router";
import type { RouteRecordRaw } from "vue-router";
import NProgress from "nprogress";
import "nprogress/nprogress.css";

// NProgress 配置
NProgress.configure({ showSpinner: false });

const routes: Array<RouteRecordRaw> = [
  {
    path: "/login",
    name: "Login",
    component: () => import("../views/Login.vue"),
  },
  {
    path: "/register",
    name: "Register",
    component: () => import("../views/Register.vue"),
  },
  {
    path: "/",
    component: () => import("../layout/Layout.vue"),
    redirect: "/home",
    children: [
      {
        path: "/home",
        name: "Home",
        component: () => import("../views/Student.vue"),
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// 路由守卫
router.beforeEach((to) => {
  NProgress.start();
  const user = localStorage.getItem("user");
  const isAuthPage = to.path === "/login" || to.path === "/register";

  // 未登录 且 不是登录/注册页 → 跳转到登录
  if (!user && !isAuthPage) {
    return "/login";
  }
});

router.afterEach(() => {
  NProgress.done();
});

export default router;
