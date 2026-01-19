<script setup>
import { ref } from 'vue';
import MainLayout from './layouts/MainLayout.vue';
import DecoderView from './features/decoder/DecoderView.vue';
import DojoSimulator from './features/dojo/DojoSimulator.vue';
import DashboardView from './features/dashboard/DashboardView.vue';

const activeTab = ref('decoder');
</script>

<template>
  <MainLayout v-model:activeTab="activeTab">
    <DecoderView v-if="activeTab === 'decoder'" />
    <DojoSimulator v-if="activeTab === 'dojo'" />
    <DashboardView v-if="activeTab === 'dashboard'" />
  </MainLayout>
</template>
