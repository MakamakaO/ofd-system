<template>
  <router-view />
</template>

<script setup>
import { onBeforeUnmount, onMounted } from "vue";
import { useRouter } from "vue-router";
import {
  clearAuthStorage,
  getToken,
  isSessionValid,
  updateSessionActivity,
} from "./utils/auth";

const router = useRouter();

let sessionTimer = null;

const syncSessionState = () => {
  if (!getToken()) {
    return;
  }

  if (!isSessionValid()) {
    clearAuthStorage();
    if (router.currentRoute.value.path !== "/login") {
      router.replace("/login");
    }
  }
};

const handleUserActivity = () => {
  updateSessionActivity();
};

onMounted(() => {
  const events = ["click", "keydown", "scroll", "mousemove"];
  events.forEach((eventName) => {
    window.addEventListener(eventName, handleUserActivity, { passive: true });
  });

  updateSessionActivity(true);
  sessionTimer = window.setInterval(syncSessionState, 10000);
});

onBeforeUnmount(() => {
  const events = ["click", "keydown", "scroll", "mousemove"];
  events.forEach((eventName) => {
    window.removeEventListener(eventName, handleUserActivity);
  });

  if (sessionTimer) {
    window.clearInterval(sessionTimer);
    sessionTimer = null;
  }
});
</script>
