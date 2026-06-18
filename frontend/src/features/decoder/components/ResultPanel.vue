<script setup>
import { computed } from 'vue';
import ActionSummary from './ActionSummary.vue';
import EvidencePanel from './EvidencePanel.vue';
import ReplySuggestions from './ReplySuggestions.vue';
import ProfessionalModels from './ProfessionalModels.vue';

const props = defineProps({
  result: {
    type: Object,
    default: null,
  },
});

const hasDecisionFields = computed(() => {
  return Boolean(
    props.result?.riskLevel ||
      props.result?.priorityInsight ||
      props.result?.evidenceQuotes?.length ||
      props.result?.nextReplies?.length ||
      props.result?.actionPlan?.length
  );
});
</script>

<template>
  <div
    v-if="result"
    class="space-y-6 sm:space-y-8 animate-in fade-in slide-in-from-bottom-8 duration-1000"
  >
    <template v-if="hasDecisionFields">
      <ActionSummary
        :risk-level="result.riskLevel || {}"
        :priority-insight="result.priorityInsight || {}"
        :action-plan="result.actionPlan || []"
      />
      <EvidencePanel
        :evidence-quotes="result.evidenceQuotes || []"
        :confidence="result.confidence || {}"
        :follow-up-questions="result.followUpQuestions || []"
      />
      <ReplySuggestions :replies="result.nextReplies || []" />
      <ProfessionalModels :result="result" />
    </template>

    <ProfessionalModels v-else :result="result" />
  </div>
</template>
