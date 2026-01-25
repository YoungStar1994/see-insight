<script setup>
import { useRoute } from 'vue-router';
import MainLayout from './layouts/MainLayout.vue';
import ToastContainer from '@/components/ui/ToastContainer.vue';

const route = useRoute();
</script>

<template>
  <MainLayout v-if="!route.meta.hideLayout">
    <RouterView />
  </MainLayout>
  <RouterView v-else />
  <ToastContainer />
</template>
