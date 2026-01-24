<script setup>
import MainLayout from './layouts/MainLayout.vue';
import ToastContainer from '@/components/ui/ToastContainer.vue';
</script>

<template>
  <MainLayout>
    <RouterView />
  </MainLayout>
  <ToastContainer />
</template>
