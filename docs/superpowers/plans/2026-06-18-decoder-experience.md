# Decoder Experience Optimization Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Upgrade Relationship Decoder results into a decision-oriented experience with risk, evidence, confidence, copyable replies, and clearer text/image/audio input states.

**Architecture:** Keep the existing `/insight/analyze` API and legacy response fields. Extend the backend analysis contract with normalized product fields, then split the frontend result page into focused components that prefer new fields and preserve legacy fallback behavior.

**Tech Stack:** Spring Boot 3.4.1, Java 21, Jackson, JUnit 5, Mockito, Vue 3 `<script setup>`, Pinia, Vitest, Vue Test Utils, Tailwind CSS, lucide-vue-next.

---

## File Structure

- Modify `backend/src/main/java/com/insight/util/prompts/Prompts.java`
  - Adds the new decoder response contract to the analysis prompt.
- Modify `backend/src/main/java/com/insight/service/impl/AIServiceImpl.java`
  - Normalizes parsed analysis responses so new product fields always have safe defaults.
- Modify `backend/src/test/java/com/insight/util/prompts/PromptsTest.java`
  - Verifies the prompt includes new contract fields and anti-chain-of-thought guidance.
- Modify `backend/src/test/java/com/insight/service/AIServiceImplTest.java`
  - Verifies complete, partial, and invalid response parsing behavior.
- Create `frontend/src/features/decoder/components/ActionSummary.vue`
  - Shows risk, priority insight, and action steps.
- Create `frontend/src/features/decoder/components/ReplySuggestions.vue`
  - Shows copyable next replies and their usage notes.
- Create `frontend/src/features/decoder/components/EvidencePanel.vue`
  - Shows evidence quotes, confidence, and follow-up questions.
- Create `frontend/src/features/decoder/components/ProfessionalModels.vue`
  - Hosts the existing deep model sections currently embedded in `ResultPanel.vue`.
- Modify `frontend/src/features/decoder/components/ResultPanel.vue`
  - Becomes orchestration for new and legacy result layouts.
- Modify `frontend/src/features/decoder/components/InputPanel.vue`
  - Adds analysis-source status, attachment remove sync events, and retry support.
- Modify `frontend/src/features/decoder/DecoderView.vue`
  - Tracks extracted-content notice, retry, and parent-side pending file synchronization.
- Create tests:
  - `frontend/src/__tests__/ActionSummary.test.js`
  - `frontend/src/__tests__/ReplySuggestions.test.js`
  - `frontend/src/__tests__/EvidencePanel.test.js`
  - `frontend/src/__tests__/ProfessionalModels.test.js`
- Modify tests:
  - `frontend/src/__tests__/ResultPanel.test.js`
  - `frontend/src/__tests__/InputPanel.test.js`
  - `frontend/src/__tests__/DecoderView.test.js`

---

### Task 1: Backend Prompt Contract Tests

**Files:**
- Modify: `backend/src/test/java/com/insight/util/prompts/PromptsTest.java`

- [ ] **Step 1: Add failing tests for new decoder contract fields**

Append these tests to `PromptsTest`:

```java
@Test
@DisplayName("getAnalysisSystemPrompt - 应包含产品化决策字段")
void getAnalysisSystemPrompt_ContainsDecisionFields() {
    String prompt = Prompts.getAnalysisSystemPrompt("职场关系");

    assertTrue(prompt.contains("riskLevel"));
    assertTrue(prompt.contains("priorityInsight"));
    assertTrue(prompt.contains("evidenceQuotes"));
    assertTrue(prompt.contains("confidence"));
    assertTrue(prompt.contains("nextReplies"));
    assertTrue(prompt.contains("actionPlan"));
    assertTrue(prompt.contains("followUpQuestions"));
}

@Test
@DisplayName("getAnalysisSystemPrompt - 应要求证据和限制而非思维链")
void getAnalysisSystemPrompt_ContainsEvidenceNotChainOfThoughtRule() {
    String prompt = Prompts.getAnalysisSystemPrompt("一般关系");

    assertTrue(prompt.contains("不要输出完整思维链"));
    assertTrue(prompt.contains("引用原文关键句"));
    assertTrue(prompt.contains("置信度"));
    assertTrue(prompt.contains("不确定因素"));
}
```

- [ ] **Step 2: Run the prompt tests and verify failure**

Run:

```bash
cd /Users/yangxing/vscode_project/See/backend
JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home mvn test -Dtest=PromptsTest
```

Expected: FAIL because the current prompt does not include the new decision fields or anti-chain-of-thought wording.

- [ ] **Step 3: Commit the failing tests**

```bash
git add backend/src/test/java/com/insight/util/prompts/PromptsTest.java
git commit -m "test: cover decoder decision prompt contract"
```

---

### Task 2: Backend Response Normalization Tests

**Files:**
- Modify: `backend/src/test/java/com/insight/service/AIServiceImplTest.java`

- [ ] **Step 1: Add a helper for OpenRouter-style JSON responses**

Add this helper inside `AIServiceImplTest`:

```java
private Map<String, Object> openRouterResponse(String content) {
    Map<String, Object> response = new HashMap<>();
    Map<String, Object> message = new HashMap<>();
    message.put("content", content);
    Map<String, Object> choice = new HashMap<>();
    choice.put("message", message);
    response.put("choices", List.of(choice));
    return response;
}
```

- [ ] **Step 2: Add tests for complete and partial product fields**

Append these tests:

```java
@Test
@SuppressWarnings("unchecked")
public void testParseResponse_NormalizesCompleteDecisionFields() {
    String content = """
            {
              "analysisSummary": "关系中存在明显试探。",
              "riskLevel": {"level": "high", "label": "高风险", "reason": "持续越界"},
              "priorityInsight": {"title": "边界被测试", "summary": "对方在试探你的底线", "whyItMatters": "下一步需要清晰回应"},
              "evidenceQuotes": [{"quote": "你怎么又不回我", "speaker": "对方", "signal": "控制", "interpretation": "用责备制造压力"}],
              "confidence": {"score": 0.82, "label": "高", "limits": ["缺少前文"]},
              "nextReplies": [{"style": "firm", "label": "坚定回应", "text": "我会在方便时回复，但不接受被指责。", "whenToUse": "对方持续施压时", "risk": "可能短暂激化"}],
              "actionPlan": [{"step": 1, "title": "先稳住节奏", "description": "不要被对方催促牵走节奏"}],
              "followUpQuestions": ["之前是否有类似情况？"]
            }
            """;

    Map<String, Object> result = aiService.parseResponse(openRouterResponse(content));

    Map<String, Object> riskLevel = (Map<String, Object>) result.get("riskLevel");
    assertEquals("high", riskLevel.get("level"));
    assertEquals("高风险", riskLevel.get("label"));

    List<Map<String, Object>> replies = (List<Map<String, Object>>) result.get("nextReplies");
    assertEquals("firm", replies.get(0).get("style"));
}

@Test
@SuppressWarnings("unchecked")
public void testParseResponse_FillsMissingDecisionFields() {
    Map<String, Object> result = aiService.parseResponse(openRouterResponse("{\"analysisSummary\":\"旧格式结果\"}"));

    assertEquals("旧格式结果", result.get("analysisSummary"));
    assertTrue(result.containsKey("riskLevel"));
    assertTrue(result.containsKey("priorityInsight"));
    assertTrue(result.containsKey("evidenceQuotes"));
    assertTrue(result.containsKey("confidence"));
    assertTrue(result.containsKey("nextReplies"));
    assertTrue(result.containsKey("actionPlan"));
    assertTrue(result.containsKey("followUpQuestions"));

    Map<String, Object> confidence = (Map<String, Object>) result.get("confidence");
    assertEquals("低", confidence.get("label"));
    assertEquals(0.0, ((Number) confidence.get("score")).doubleValue());
}
```

- [ ] **Step 3: Add invalid JSON behavior test**

Append:

```java
@Test
public void testParseResponse_InvalidJsonThrowsReadableError() {
    RuntimeException ex = assertThrows(RuntimeException.class, () -> {
        aiService.parseResponse(openRouterResponse("not json"));
    });

    assertTrue(ex.getMessage().contains("AI 响应解析失败"));
}
```

- [ ] **Step 4: Run the targeted test and verify failure**

Run:

```bash
cd /Users/yangxing/vscode_project/See/backend
JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home mvn test -Dtest=AIServiceImplTest
```

Expected: FAIL because `parseResponse()` does not yet normalize missing decision fields.

- [ ] **Step 5: Commit the failing tests**

```bash
git add backend/src/test/java/com/insight/service/AIServiceImplTest.java
git commit -m "test: cover decoder response normalization"
```

---

### Task 3: Backend Prompt And Normalization Implementation

**Files:**
- Modify: `backend/src/main/java/com/insight/util/prompts/Prompts.java`
- Modify: `backend/src/main/java/com/insight/service/impl/AIServiceImpl.java`

- [ ] **Step 1: Extend the analysis prompt contract**

In `Prompts.getAnalysisSystemPrompt`, add these fields to the required JSON example after `analysisSummary` or before it:

```java
              "riskLevel": {
                "level": "low | medium | high | urgent",
                "label": "低风险/中风险/高风险/紧急",
                "reason": "用一句话说明风险等级依据"
              },
              "priorityInsight": {
                "title": "核心判断标题",
                "summary": "一句话说明这段对话最值得注意的关系动力",
                "whyItMatters": "说明这对用户下一步沟通有什么影响"
              },
              "evidenceQuotes": [
                {
                  "quote": "引用原文关键句，不要编造原文",
                  "speaker": "对方 | 我 | 未知",
                  "signal": "控制/回避/试探/求助/攻击/边界模糊等",
                  "interpretation": "这句话如何支持当前判断"
                }
              ],
              "confidence": {
                "score": 0.0-1.0,
                "label": "低 | 中 | 高",
                "limits": ["列出缺少上下文、语气不明等不确定因素"]
              },
              "nextReplies": [
                {
                  "style": "soft | firm | deescalate | clarify",
                  "label": "温和回应/坚定回应/降温回应/澄清追问",
                  "text": "可直接复制的话术",
                  "whenToUse": "适用场景",
                  "risk": "可能副作用"
                }
              ],
              "actionPlan": [
                {"step": 1, "title": "行动标题", "description": "具体行动"}
              ],
              "followUpQuestions": ["如果信息不足，建议用户补充的问题"]
```

Add this instruction before the JSON example:

```text
            可信度要求：
            - 必须引用原文关键句作为 evidenceQuotes，不能编造用户没有提供的内容。
            - 必须给出 confidence，并说明不确定因素。
            - 不要输出完整思维链；只输出证据、判断依据、置信度限制和可执行建议。
            - nextReplies 必须给出可复制的话术，并说明适用场景和风险。
```

- [ ] **Step 2: Add normalization helpers**

In `AIServiceImpl`, add these imports:

```java
import java.util.LinkedHashMap;
```

Add these private helpers before `getReasoningDetails`:

```java
@SuppressWarnings("unchecked")
private Map<String, Object> normalizeAnalysisResult(Map<String, Object> result) {
    Map<String, Object> normalized = new LinkedHashMap<>(result);

    normalized.putIfAbsent("riskLevel", Map.of(
            "level", "medium",
            "label", "中风险",
            "reason", stringValue(result.get("analysisSummary"), "模型未返回风险依据，请结合上下文谨慎判断")
    ));

    normalized.putIfAbsent("priorityInsight", Map.of(
            "title", "核心判断",
            "summary", stringValue(result.get("analysisSummary"), "当前结果缺少核心判断摘要"),
            "whyItMatters", "建议结合证据和上下文后再决定回应方式"
    ));

    normalized.putIfAbsent("evidenceQuotes", List.of());
    normalized.putIfAbsent("nextReplies", buildFallbackReplies(result.get("strategies")));
    normalized.putIfAbsent("actionPlan", List.of(
            Map.of("step", 1, "title", "先确认事实", "description", "回看原文，区分事实、情绪和推测"),
            Map.of("step", 2, "title", "选择回应强度", "description", "根据关系和风险等级选择温和、坚定或降温回应"),
            Map.of("step", 3, "title", "保留边界", "description", "回应后观察对方是否尊重你的界限")
    ));
    normalized.putIfAbsent("followUpQuestions", List.of("这段对话前后发生了什么？", "你希望这次沟通达到什么结果？"));
    normalized.putIfAbsent("confidence", Map.of(
            "score", 0.0,
            "label", "低",
            "limits", List.of("模型未返回置信度信息", "需要更多上下文确认判断")
    ));

    return normalized;
}

@SuppressWarnings("unchecked")
private List<Map<String, Object>> buildFallbackReplies(Object strategies) {
    if (!(strategies instanceof Map<?, ?> strategiesMap)) {
        return List.of();
    }

    List<Map<String, Object>> replies = new ArrayList<>();
    Object soft = strategiesMap.get("soft");
    Object firm = strategiesMap.get("firm");

    String softText = extractSuggestionText(soft);
    if (!softText.isBlank()) {
        replies.add(Map.of(
                "style", "soft",
                "label", "温和回应",
                "text", softText,
                "whenToUse", "希望维持连接并降低对抗时",
                "risk", "可能不足以阻止持续越界"
        ));
    }

    String firmText = extractSuggestionText(firm);
    if (!firmText.isBlank()) {
        replies.add(Map.of(
                "style", "firm",
                "label", "坚定回应",
                "text", firmText,
                "whenToUse", "需要明确边界时",
                "risk", "可能让对方短暂不适或反击"
        ));
    }

    return replies;
}

@SuppressWarnings("unchecked")
private String extractSuggestionText(Object value) {
    if (value instanceof String text) {
        return text;
    }
    if (value instanceof Map<?, ?> map) {
        Object suggestion = map.get("suggestion");
        if (suggestion instanceof String text) {
            return text;
        }
    }
    return "";
}

private String stringValue(Object value, String fallback) {
    if (value instanceof String text && !text.isBlank()) {
        return text;
    }
    return fallback;
}
```

- [ ] **Step 3: Normalize parsed responses**

Change `parseResponse()` from:

```java
return objectMapper.readValue(content, new TypeReference<Map<String, Object>>() {});
```

to:

```java
Map<String, Object> parsed = objectMapper.readValue(content, new TypeReference<Map<String, Object>>() {});
return normalizeAnalysisResult(parsed);
```

- [ ] **Step 4: Run backend targeted tests**

Run:

```bash
cd /Users/yangxing/vscode_project/See/backend
JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home mvn test -Dtest=PromptsTest,AIServiceImplTest
```

Expected: PASS.

- [ ] **Step 5: Commit backend implementation**

```bash
git add backend/src/main/java/com/insight/util/prompts/Prompts.java backend/src/main/java/com/insight/service/impl/AIServiceImpl.java
git commit -m "feat: normalize decoder decision response"
```

---

### Task 4: Frontend Decision Components

**Files:**
- Create: `frontend/src/features/decoder/components/ActionSummary.vue`
- Create: `frontend/src/features/decoder/components/ReplySuggestions.vue`
- Create: `frontend/src/features/decoder/components/EvidencePanel.vue`
- Create: `frontend/src/features/decoder/components/ProfessionalModels.vue`
- Create: `frontend/src/__tests__/ActionSummary.test.js`
- Create: `frontend/src/__tests__/ReplySuggestions.test.js`
- Create: `frontend/src/__tests__/EvidencePanel.test.js`
- Create: `frontend/src/__tests__/ProfessionalModels.test.js`

- [ ] **Step 1: Write ActionSummary test**

Create `frontend/src/__tests__/ActionSummary.test.js`:

```js
import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import ActionSummary from '../features/decoder/components/ActionSummary.vue';

describe('ActionSummary.vue', () => {
  it('renders risk, priority insight, and action steps', () => {
    const wrapper = mount(ActionSummary, {
      props: {
        riskLevel: { level: 'high', label: '高风险', reason: '持续施压' },
        priorityInsight: {
          title: '边界被测试',
          summary: '对方在试探你的底线',
          whyItMatters: '需要明确回应节奏',
        },
        actionPlan: [
          { step: 1, title: '先稳住节奏', description: '不要被催促牵走' },
        ],
      },
    });

    expect(wrapper.text()).toContain('高风险');
    expect(wrapper.text()).toContain('边界被测试');
    expect(wrapper.text()).toContain('先稳住节奏');
  });
});
```

- [ ] **Step 2: Write ReplySuggestions test**

Create `frontend/src/__tests__/ReplySuggestions.test.js`:

```js
import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import ReplySuggestions from '../features/decoder/components/ReplySuggestions.vue';

Object.assign(navigator, {
  clipboard: { writeText: vi.fn().mockResolvedValue(undefined) },
});

describe('ReplySuggestions.vue', () => {
  it('renders replies and copies text', async () => {
    const wrapper = mount(ReplySuggestions, {
      props: {
        replies: [
          {
            style: 'firm',
            label: '坚定回应',
            text: '我会在方便时回复，但不接受被指责。',
            whenToUse: '对方持续施压时',
            risk: '可能短暂激化',
          },
        ],
      },
    });

    expect(wrapper.text()).toContain('坚定回应');
    expect(wrapper.text()).toContain('我会在方便时回复');

    await wrapper.find('[data-testid="copy-reply-0"]').trigger('click');
    expect(navigator.clipboard.writeText).toHaveBeenCalledWith('我会在方便时回复，但不接受被指责。');
  });
});
```

- [ ] **Step 3: Write EvidencePanel test**

Create `frontend/src/__tests__/EvidencePanel.test.js`:

```js
import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import EvidencePanel from '../features/decoder/components/EvidencePanel.vue';

describe('EvidencePanel.vue', () => {
  it('renders evidence, confidence, and follow-up questions', () => {
    const wrapper = mount(EvidencePanel, {
      props: {
        evidenceQuotes: [
          {
            quote: '你怎么又不回我',
            speaker: '对方',
            signal: '控制',
            interpretation: '用责备制造压力',
          },
        ],
        confidence: {
          score: 0.82,
          label: '高',
          limits: ['缺少前文'],
        },
        followUpQuestions: ['之前是否有类似情况？'],
      },
    });

    expect(wrapper.text()).toContain('你怎么又不回我');
    expect(wrapper.text()).toContain('控制');
    expect(wrapper.text()).toContain('高');
    expect(wrapper.text()).toContain('之前是否有类似情况？');
  });
});
```

- [ ] **Step 4: Write ProfessionalModels test**

Create `frontend/src/__tests__/ProfessionalModels.test.js`:

```js
import { describe, it, expect } from 'vitest';
import { mount } from '@vue/test-utils';
import ProfessionalModels from '../features/decoder/components/ProfessionalModels.vue';

describe('ProfessionalModels.vue', () => {
  it('renders existing model sections', () => {
    const wrapper = mount(ProfessionalModels, {
      props: {
        result: {
          emotions: [{ label: '焦虑', value: 70, color: 'red' }],
          subtext: { fact: '事实', selfDisclosure: '自我', relationship: '关系', appeal: '诉求' },
          powerBalance: { trend: 'User低位', description: '对方更强势' },
          icebergAnalysis: { copingStance: '指责', expectations: '被重视', yearnings: '安全感' },
          egoAnalysis: { state: 'CP', description: '控制型父母状态' },
        },
      },
    });

    expect(wrapper.text()).toContain('情感多维模型');
    expect(wrapper.text()).toContain('潜台词解码');
    expect(wrapper.text()).toContain('心理交互分析');
  });
});
```

- [ ] **Step 5: Run tests and verify failure**

Run:

```bash
cd /Users/yangxing/vscode_project/See/frontend
npm run test:run -- ActionSummary ReplySuggestions EvidencePanel ProfessionalModels
```

Expected: FAIL because components do not exist.

- [ ] **Step 6: Implement `ActionSummary.vue`**

Create `frontend/src/features/decoder/components/ActionSummary.vue`:

```vue
<script setup>
import { AlertTriangle, CheckCircle2 } from 'lucide-vue-next';
import BaseCard from '@/components/ui/BaseCard.vue';

defineProps({
  riskLevel: { type: Object, default: () => ({}) },
  priorityInsight: { type: Object, default: () => ({}) },
  actionPlan: { type: Array, default: () => [] },
});
</script>

<template>
  <BaseCard class="space-y-5 border-purple-500/20 bg-purple-500/5">
    <div class="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
      <div>
        <div class="mb-2 flex items-center gap-2 text-sm font-black text-purple-500">
          <AlertTriangle :size="16" />
          {{ riskLevel.label || '风险待确认' }}
        </div>
        <h3 class="text-xl font-black text-[var(--text-primary)]">
          {{ priorityInsight.title || '核心判断' }}
        </h3>
        <p class="mt-2 text-sm leading-6 text-slate-600 dark:text-slate-300">
          {{ priorityInsight.summary || '当前结果缺少核心判断摘要。' }}
        </p>
      </div>
      <p class="max-w-sm rounded-xl border border-white/10 bg-white/5 p-3 text-xs leading-5 text-slate-500 dark:text-slate-300">
        {{ riskLevel.reason || priorityInsight.whyItMatters || '建议结合上下文谨慎判断。' }}
      </p>
    </div>

    <div v-if="actionPlan.length" class="grid gap-3 md:grid-cols-3">
      <div
        v-for="item in actionPlan"
        :key="item.step"
        class="rounded-xl border border-white/10 bg-white/5 p-4"
      >
        <div class="mb-2 flex items-center gap-2 text-xs font-black text-safe">
          <CheckCircle2 :size="14" />
          第 {{ item.step }} 步
        </div>
        <div class="text-sm font-bold text-[var(--text-primary)]">{{ item.title }}</div>
        <p class="mt-1 text-xs leading-5 text-slate-500 dark:text-slate-400">{{ item.description }}</p>
      </div>
    </div>
  </BaseCard>
</template>
```

- [ ] **Step 7: Implement `ReplySuggestions.vue`**

Create `frontend/src/features/decoder/components/ReplySuggestions.vue`:

```vue
<script setup>
import { Copy, MessageCircle } from 'lucide-vue-next';
import BaseCard from '@/components/ui/BaseCard.vue';

defineProps({
  replies: { type: Array, default: () => [] },
});

const copyReply = async (text) => {
  await navigator.clipboard.writeText(text);
};
</script>

<template>
  <BaseCard v-if="replies.length" class="space-y-4">
    <h3 class="flex items-center gap-2 text-sm font-black uppercase tracking-[0.2em] text-slate-500">
      <MessageCircle :size="16" class="text-emerald-500" />
      下一句话
    </h3>
    <div class="grid gap-3 md:grid-cols-2">
      <div
        v-for="(reply, index) in replies"
        :key="`${reply.style}-${index}`"
        class="rounded-xl border border-white/10 bg-white/5 p-4"
      >
        <div class="mb-3 flex items-center justify-between gap-3">
          <div class="text-sm font-black text-[var(--text-primary)]">{{ reply.label }}</div>
          <button
            :data-testid="`copy-reply-${index}`"
            class="rounded-lg border border-white/10 p-2 text-slate-400 hover:text-purple-400"
            @click="copyReply(reply.text)"
          >
            <Copy :size="14" />
          </button>
        </div>
        <p class="text-sm leading-6 text-slate-700 dark:text-slate-200">"{{ reply.text }}"</p>
        <div class="mt-3 grid gap-2 text-xs leading-5 text-slate-500 dark:text-slate-400">
          <p><span class="font-bold text-slate-400">适用：</span>{{ reply.whenToUse }}</p>
          <p><span class="font-bold text-slate-400">风险：</span>{{ reply.risk }}</p>
        </div>
      </div>
    </div>
  </BaseCard>
</template>
```

- [ ] **Step 8: Implement `EvidencePanel.vue`**

Create `frontend/src/features/decoder/components/EvidencePanel.vue`:

```vue
<script setup>
import { SearchCheck } from 'lucide-vue-next';
import BaseCard from '@/components/ui/BaseCard.vue';

defineProps({
  evidenceQuotes: { type: Array, default: () => [] },
  confidence: { type: Object, default: () => ({}) },
  followUpQuestions: { type: Array, default: () => [] },
});
</script>

<template>
  <BaseCard class="space-y-5">
    <h3 class="flex items-center gap-2 text-sm font-black uppercase tracking-[0.2em] text-slate-500">
      <SearchCheck :size="16" class="text-blue-500" />
      判断依据
    </h3>

    <div v-if="evidenceQuotes.length" class="grid gap-3">
      <div
        v-for="(item, index) in evidenceQuotes"
        :key="index"
        class="rounded-xl border border-white/10 bg-white/5 p-4"
      >
        <blockquote class="text-sm font-medium leading-6 text-[var(--text-primary)]">
          "{{ item.quote }}"
        </blockquote>
        <div class="mt-3 flex flex-wrap gap-2 text-xs">
          <span class="rounded-full bg-blue-500/10 px-2 py-1 text-blue-400">{{ item.speaker || '未知' }}</span>
          <span class="rounded-full bg-purple-500/10 px-2 py-1 text-purple-400">{{ item.signal || '信号待确认' }}</span>
        </div>
        <p class="mt-3 text-xs leading-5 text-slate-500 dark:text-slate-400">{{ item.interpretation }}</p>
      </div>
    </div>
    <p v-else class="text-sm text-slate-500">模型没有返回可引用证据，建议补充更多上下文后重试。</p>

    <div class="rounded-xl border border-white/10 bg-white/5 p-4 text-sm text-slate-600 dark:text-slate-300">
      置信度：{{ confidence.label || '低' }}
      <span v-if="confidence.score !== undefined">({{ Math.round(Number(confidence.score) * 100) }}%)</span>
      <ul v-if="confidence.limits?.length" class="mt-2 list-disc space-y-1 pl-5 text-xs text-slate-500">
        <li v-for="limit in confidence.limits" :key="limit">{{ limit }}</li>
      </ul>
    </div>

    <div v-if="followUpQuestions.length" class="text-xs text-slate-500">
      <div class="mb-2 font-bold text-slate-400">可补充的信息</div>
      <ul class="list-disc space-y-1 pl-5">
        <li v-for="question in followUpQuestions" :key="question">{{ question }}</li>
      </ul>
    </div>
  </BaseCard>
</template>
```

- [ ] **Step 9: Implement `ProfessionalModels.vue`**

Create `frontend/src/features/decoder/components/ProfessionalModels.vue` as the holder for the current deep-analysis model UI. Start with this script block:

```vue
<script setup>
import { ref, computed } from 'vue';
import {
  Sparkles,
  Flame,
  HeartHandshake,
  Lightbulb,
  Shield,
  Info,
  BrainCircuit,
  MessageCircle,
} from 'lucide-vue-next';
import BaseCard from '@/components/ui/BaseCard.vue';
import RadarSpectrum from './RadarSpectrum.vue';
import RelationshipWeather from './RelationshipWeather.vue';
import IcebergModel from './IcebergModel.vue';
import PowerDynamics from './PowerDynamics.vue';

const props = defineProps({
  result: { type: Object, default: null },
});

const activeChart = ref('emotion');

const bigFiveData = computed(() => {
  if (!props.result?.bigFive) return [];
  const map = {
    openness: { label: '开放性', short: 'O' },
    conscientiousness: { label: '尽责性', short: 'C' },
    extraversion: { label: '外向性', short: 'E' },
    agreeableness: { label: '宜人性', short: 'A' },
    neuroticism: { label: '神经质', short: 'N' },
  };

  return Object.entries(props.result.bigFive).map(([key, value]) => ({
    label: map[key]?.label || key,
    value,
  }));
});
</script>
```

Then move these existing template sections out of `ResultPanel.vue` into this component without changing their visible labels:

- `RelationshipWeather`
- Flags and Gottman checks
- Existing `strategies` cards
- Radar / Big Five tabs
- Four-sides subtext decoder
- `PowerDynamics`
- `IcebergModel`
- TA `egoAnalysis`
- `relationshipAnalysis`

Wrap them in:

```vue
<template>
  <div v-if="result" class="space-y-6 sm:space-y-8">
    <!-- Paste the current ResultPanel deep-analysis sections in the order listed above. Keep their current markup and labels unchanged. -->
  </div>
</template>
```

After moving, delete those same sections from `ResultPanel.vue` only after Task 5 wires `ProfessionalModels` there. Do not change labels such as `沟通雷点提示`, `共情连接`, `潜台词解码`, or `心理交互分析`; existing tests depend on them.

- [ ] **Step 10: Run component tests**

Run:

```bash
cd /Users/yangxing/vscode_project/See/frontend
npm run test:run -- ActionSummary ReplySuggestions EvidencePanel ProfessionalModels
```

Expected: PASS.

- [ ] **Step 11: Commit frontend components**

```bash
git add frontend/src/features/decoder/components/ActionSummary.vue frontend/src/features/decoder/components/ReplySuggestions.vue frontend/src/features/decoder/components/EvidencePanel.vue frontend/src/features/decoder/components/ProfessionalModels.vue frontend/src/__tests__/ActionSummary.test.js frontend/src/__tests__/ReplySuggestions.test.js frontend/src/__tests__/EvidencePanel.test.js frontend/src/__tests__/ProfessionalModels.test.js
git commit -m "feat: add decoder decision components"
```

---

### Task 5: ResultPanel Integration And Legacy Fallback

**Files:**
- Modify: `frontend/src/features/decoder/components/ResultPanel.vue`
- Modify: `frontend/src/__tests__/ResultPanel.test.js`

- [ ] **Step 1: Add ResultPanel tests for new and legacy rendering**

Append these tests to `ResultPanel.test.js`:

```js
it('renders decision-first layout when new fields are present', () => {
  const wrapper = mount(ResultPanel, {
    props: {
      result: {
        riskLevel: { level: 'high', label: '高风险', reason: '持续施压' },
        priorityInsight: { title: '边界被测试', summary: '对方在试探底线', whyItMatters: '需要明确回应' },
        actionPlan: [{ step: 1, title: '稳住节奏', description: '不要被催促牵走' }],
        evidenceQuotes: [{ quote: '你怎么又不回我', speaker: '对方', signal: '控制', interpretation: '责备施压' }],
        confidence: { score: 0.82, label: '高', limits: ['缺少前文'] },
        nextReplies: [{ style: 'firm', label: '坚定回应', text: '我会在方便时回复。', whenToUse: '持续施压时', risk: '可能激化' }],
        followUpQuestions: ['之前是否有类似情况？'],
        emotions: [{ label: '焦虑', value: 70, color: 'red' }],
        analysisSummary: '整体紧张',
      },
    },
  });

  expect(wrapper.text()).toContain('高风险');
  expect(wrapper.text()).toContain('判断依据');
  expect(wrapper.text()).toContain('下一句话');
  expect(wrapper.text()).toContain('情感多维模型');
});

it('renders legacy content when new fields are absent', () => {
  const wrapper = mount(ResultPanel, {
    props: {
      result: {
        emotions: [{ label: 'Anxiety', value: 70, color: 'red' }],
        flags: [{ type: 'High Risk', description: 'Immediate attention needed.' }],
        strategies: { soft: 'Be polite.', firm: 'Stand your ground.' },
        analysisSummary: 'Overall tense situation.',
      },
    },
  });

  expect(wrapper.text()).toContain('Overall tense situation.');
  expect(wrapper.text()).toContain('沟通雷点提示');
  expect(wrapper.text()).toContain('共情连接');
});
```

- [ ] **Step 2: Run ResultPanel tests and verify failure**

Run:

```bash
cd /Users/yangxing/vscode_project/See/frontend
npm run test:run -- ResultPanel
```

Expected: FAIL because `ResultPanel` has not been wired to new components.

- [ ] **Step 3: Refactor ResultPanel into orchestration**

In `ResultPanel.vue`, import new components:

```js
import ActionSummary from './ActionSummary.vue';
import ReplySuggestions from './ReplySuggestions.vue';
import EvidencePanel from './EvidencePanel.vue';
import ProfessionalModels from './ProfessionalModels.vue';
```

Add:

```js
const hasDecisionFields = computed(() => {
  return Boolean(
    props.result?.riskLevel ||
      props.result?.priorityInsight ||
      props.result?.evidenceQuotes?.length ||
      props.result?.nextReplies?.length ||
      props.result?.actionPlan?.length
  );
});
```

Change the template so:

```vue
<template>
  <div v-if="result" class="space-y-6 sm:space-y-8 animate-in fade-in slide-in-from-bottom-8 duration-1000">
    <template v-if="hasDecisionFields">
      <ActionSummary
        :risk-level="result.riskLevel"
        :priority-insight="result.priorityInsight"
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

    <template v-else>
      <!-- Keep the current legacy template here. Move only duplicated professional sections into ProfessionalModels if already extracted. -->
    </template>
  </div>
</template>
```

When moving existing code, preserve current text labels so existing tests keep passing.

- [ ] **Step 4: Run ResultPanel tests**

Run:

```bash
cd /Users/yangxing/vscode_project/See/frontend
npm run test:run -- ResultPanel
```

Expected: PASS.

- [ ] **Step 5: Commit ResultPanel integration**

```bash
git add frontend/src/features/decoder/components/ResultPanel.vue frontend/src/__tests__/ResultPanel.test.js
git commit -m "feat: render decoder decision layout"
```

---

### Task 6: Input Experience And Retry Flow

**Files:**
- Modify: `frontend/src/features/decoder/components/InputPanel.vue`
- Modify: `frontend/src/features/decoder/DecoderView.vue`
- Modify: `frontend/src/__tests__/InputPanel.test.js`
- Modify: `frontend/src/__tests__/DecoderView.test.js`

- [ ] **Step 1: Add InputPanel tests for source status and remove events**

Append to `InputPanel.test.js`:

```js
it('emits imageRemoved when an image preview is removed', async () => {
  class MockFileReader {
    readAsDataURL() {
      this.onload({ target: { result: 'data:image/png;base64,a' } });
    }
  }
  vi.stubGlobal('FileReader', MockFileReader);

  const wrapper = mount(InputPanel, {
    props: { inputContent: '', isAnalyzing: false, activeInputMode: 'image' },
    global: { plugins: [createTestingPinia({ createSpy: vi.fn })] },
  });

  const file = new File(['image'], 'chat.png', { type: 'image/png' });
  Object.defineProperty(wrapper.find('input[accept="image/*"]').element, 'files', {
    value: [file],
    configurable: true,
  });
  await wrapper.find('input[accept="image/*"]').trigger('change');
  await wrapper.vm.$nextTick();

  await wrapper.find('[data-testid="remove-image-0"]').trigger('click');
  expect(wrapper.emitted()).toHaveProperty('imageRemoved');
  expect(wrapper.emitted().imageRemoved[0]).toEqual([0]);

  vi.unstubAllGlobals();
});
```

- [ ] **Step 2: Add DecoderView retry test**

Append to `DecoderView.test.js`:

```js
it('keeps input after analysis failure so user can retry', async () => {
  const wrapper = mount(DecoderView, {
    global: {
      plugins: [createTestingPinia({ createSpy: vi.fn, stubActions: false })],
    },
  });
  const store = useDecoderStore();

  analyzeApi.analyze.mockRejectedValueOnce(new Error('Temporary failure'));
  await wrapper.findComponent(InputPanel).vm.$emit('update:inputContent', 'retry text');
  await wrapper.findComponent(InputPanel).vm.$emit('analyze');
  await new Promise(process.nextTick);

  expect(store.setError).toHaveBeenCalledWith('Temporary failure');
  expect(wrapper.findComponent(InputPanel).props('inputContent')).toBe('retry text');

  analyzeApi.analyze.mockResolvedValueOnce({ result: { analysisSummary: 'ok' } });
  await wrapper.findComponent(InputPanel).vm.$emit('analyze');
  await new Promise(process.nextTick);

  expect(analyzeApi.analyze).toHaveBeenLastCalledWith('retry text', '一般人际关系');
});
```

- [ ] **Step 3: Run targeted tests and verify failure**

Run:

```bash
cd /Users/yangxing/vscode_project/See/frontend
npm run test:run -- InputPanel DecoderView
```

Expected: FAIL until remove events and retry-visible behavior are implemented.

- [ ] **Step 4: Add remove events and submit status to InputPanel**

In `InputPanel.vue`, extend emits:

```js
const emit = defineEmits([
  'analyze',
  'startImage',
  'imageSelected',
  'imageRemoved',
  'audioSelected',
  'audioRemoved',
  'recordingStateChange',
]);
```

Change `removeFile`:

```js
const removeFile = (index) => {
  selectedFiles.value.splice(index, 1);
  emit('imageRemoved', index);
};
```

Change `removeAudio`:

```js
const removeAudio = () => {
  selectedAudio.value = null;
  if (audioInputRef.value) {
    audioInputRef.value.value = '';
  }
  emit('audioRemoved');
};
```

Add stable test ids to existing remove buttons:

```vue
<button :data-testid="`remove-image-${index}`" @click="removeFile(index)">
```

```vue
<button data-testid="remove-audio" @click="removeAudio">
```

Add a compact status line near the submit area:

```vue
<div class="text-xs text-slate-500 w-full sm:w-auto text-center sm:text-left">
  <Sparkles :size="12" class="inline mr-1" />
  将分析：
  <span v-if="inputContent?.trim()">文字</span>
  <span v-if="selectedFiles.length"> + 图片 {{ selectedFiles.length }} 张</span>
  <span v-if="selectedAudio"> + 语音</span>
  <span v-if="!canSubmit">支持多轮对话、图片与语音分析</span>
</div>
```

- [ ] **Step 5: Sync removals in DecoderView**

In `DecoderView.vue`, add:

```js
const handleImageRemoved = (index) => {
  pendingImages.value.splice(index, 1);
};

const handleAudioRemoved = () => {
  pendingAudio.value = null;
};
```

Pass handlers to `InputPanel`:

```vue
<InputPanel
  v-model:input-content="inputContent"
  v-model:active-input-mode="activeInputMode"
  :is-analyzing="decoderStore.isAnalyzing"
  @analyze="handleAnalyze"
  @image-selected="handleImageSelected"
  @image-removed="handleImageRemoved"
  @audio-selected="handleAudioSelected"
  @audio-removed="handleAudioRemoved"
  @recording-state-change="handleRecordingStateChange"
/>
```

Add extracted-content notice state:

```js
const extractedContentNotice = ref(null);
```

When `result.extractedContent` fills `inputContent`, set:

```js
extractedContentNotice.value = '识别文本已回填，请校对后可再次分析。';
```

Clear it when the user edits text:

```js
watch(inputContent, () => {
  if (!isRestoringHistory.value) {
    decoderStore.clearResult();
    extractedContentNotice.value = null;
  }
});
```

Render notice above `InputPanel`:

```vue
<div
  v-if="extractedContentNotice"
  class="rounded-xl border border-blue-500/20 bg-blue-500/10 px-4 py-3 text-sm text-blue-300"
>
  {{ extractedContentNotice }}
</div>
```

- [ ] **Step 6: Run targeted tests**

Run:

```bash
cd /Users/yangxing/vscode_project/See/frontend
npm run test:run -- InputPanel DecoderView
```

Expected: PASS.

- [ ] **Step 7: Commit input experience changes**

```bash
git add frontend/src/features/decoder/components/InputPanel.vue frontend/src/features/decoder/DecoderView.vue frontend/src/__tests__/InputPanel.test.js frontend/src/__tests__/DecoderView.test.js
git commit -m "feat: improve decoder input feedback"
```

---

### Task 7: Full Verification

**Files:**
- No new source files expected.
- Inspect: `frontend/src/features/decoder/components/*.vue`
- Inspect: `backend/src/main/java/com/insight/service/impl/AIServiceImpl.java`
- Inspect: `backend/src/main/java/com/insight/util/prompts/Prompts.java`

- [ ] **Step 1: Run frontend test suite**

Run:

```bash
cd /Users/yangxing/vscode_project/See/frontend
npm run test:run
```

Expected: all Vitest test files pass.

- [ ] **Step 2: Run frontend production build**

Run:

```bash
cd /Users/yangxing/vscode_project/See/frontend
npm run build
```

Expected: Vite build completes successfully and writes `frontend/dist`.

- [ ] **Step 3: Run backend tests under Java 21**

Run:

```bash
cd /Users/yangxing/vscode_project/See/backend
JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home mvn test
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 4: Check no hard-coded new secrets or unrelated edits**

Run:

```bash
cd /Users/yangxing/vscode_project/See
git diff --stat HEAD
git diff -- backend/src/main/resources/application.yml frontend/.env.production frontend/.env.development
```

Expected: no changes to secret-bearing config files as part of this feature.

- [ ] **Step 5: Commit verification-only adjustments if needed**

If tests required small fixes in files from this plan, commit only those files. Use the smallest matching command from this list:

```bash
git status --short
git add backend/src/main/java/com/insight/util/prompts/Prompts.java backend/src/main/java/com/insight/service/impl/AIServiceImpl.java backend/src/test/java/com/insight/util/prompts/PromptsTest.java backend/src/test/java/com/insight/service/AIServiceImplTest.java
git add frontend/src/features/decoder/components/ActionSummary.vue frontend/src/features/decoder/components/ReplySuggestions.vue frontend/src/features/decoder/components/EvidencePanel.vue frontend/src/features/decoder/components/ProfessionalModels.vue frontend/src/features/decoder/components/ResultPanel.vue frontend/src/features/decoder/components/InputPanel.vue frontend/src/features/decoder/DecoderView.vue
git add frontend/src/__tests__/ActionSummary.test.js frontend/src/__tests__/ReplySuggestions.test.js frontend/src/__tests__/EvidencePanel.test.js frontend/src/__tests__/ProfessionalModels.test.js frontend/src/__tests__/ResultPanel.test.js frontend/src/__tests__/InputPanel.test.js frontend/src/__tests__/DecoderView.test.js
git commit -m "fix: stabilize decoder experience tests"
```

If no fixes were needed, do not create an empty commit.
