import { createRouter, createWebHistory } from "vue-router";
import { clearAuthStorage, getToken } from "../utils/auth";
import MainLayout from "../layout/MainLayout.vue";

const LoginView = () => import("../views/LoginView.vue");
const RegisterView = () => import("../views/RegisterView.vue");
const DashboardView = () => import("../views/DashboardView.vue");
const FileView = () => import("../views/FileView.vue");
const TaskView = () => import("../views/TaskView.vue");
const TaskDetailView = () => import("../views/TaskDetailView.vue");
const RecordView = () => import("../views/RecordView.vue");
const ProfileView = () => import("../views/ProfileView.vue");
const AdminDashboardView = () => import("../views/admin/AdminDashboardView.vue");
const AdminUserView = () => import("../views/admin/AdminUserView.vue");
const AdminFileView = () => import("../views/admin/AdminFileView.vue");
const AdminTaskView = () => import("../views/admin/AdminTaskView.vue");
const AdminTaskDetailView = () =>
  import("../views/admin/AdminTaskDetailView.vue");
const AdminSettingsView = () => import("../views/admin/AdminSettingsView.vue");

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: "/login",
      name: "login",
      component: LoginView,
      meta: {
        title: "登录",
      },
    },
    {
      path: "/register",
      name: "register",
      component: RegisterView,
      meta: {
        title: "注册",
      },
    },
    {
      path: "/",
      component: MainLayout,
      redirect: "/dashboard",
      children: [
        {
          path: "dashboard",
          name: "dashboard",
          component: DashboardView,
          meta: {
            title: "系统概览",
          },
        },
        {
          path: "file",
          name: "file",
          component: FileView,
          meta: {
            title: "文件中心",
          },
        },
        {
          path: "task",
          name: "task",
          component: TaskView,
          meta: {
            title: "文件转换",
          },
        },
        {
          path: "task/:id",
          name: "task-detail",
          component: TaskDetailView,
          meta: {
            title: "任务详情",
          },
        },
        {
          path: "record",
          name: "record",
          component: RecordView,
          meta: {
            title: "转换历史",
          },
        },
        {
          path: "profile",
          name: "profile",
          component: ProfileView,
          meta: {
            title: "个人信息",
          },
        },
        {
          path: "admin/dashboard",
          name: "admin-dashboard",
          component: AdminDashboardView,
          meta: {
            title: "管理概览",
            admin: true,
          },
        },
        {
          path: "admin/users",
          name: "admin-users",
          component: AdminUserView,
          meta: {
            title: "用户管理",
            admin: true,
          },
        },
        {
          path: "admin/files",
          name: "admin-files",
          component: AdminFileView,
          meta: {
            title: "文件管理",
            admin: true,
          },
        },
        {
          path: "admin/tasks",
          name: "admin-tasks",
          component: AdminTaskView,
          meta: {
            title: "任务管理",
            admin: true,
          },
        },
        {
          path: "admin/tasks/:id",
          name: "admin-task-detail",
          component: AdminTaskDetailView,
          meta: {
            title: "管理任务详情",
            admin: true,
          },
        },
        {
          path: "admin/settings",
          name: "admin-settings",
          component: AdminSettingsView,
          meta: {
            title: "系统配置",
            admin: true,
          },
        },
      ],
    },
  ],
});

router.beforeEach((to) => {
  const token = getToken();
  const userInfo = JSON.parse(localStorage.getItem("userInfo") || "{}");
  const adminHome = "/admin/dashboard";
  const userHome = "/dashboard";

  if (!token) {
    clearAuthStorage();
  }

  if (to.path === "/login" || to.path === "/register") {
    if (token) {
      return userInfo.role === "ADMIN" ? adminHome : userHome;
    }
    return true;
  }

  if (!token) {
    return "/login";
  }

  if (to.meta?.admin && userInfo.role !== "ADMIN") {
    return "/dashboard";
  }

  return true;
});

router.afterEach((to) => {
  const title = to.meta?.title ? `${to.meta.title} - OFD Pro` : "OFD Pro";
  document.title = title;
});

export default router;
