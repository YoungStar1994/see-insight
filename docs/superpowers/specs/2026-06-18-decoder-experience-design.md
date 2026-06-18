# Relationship Decoder Experience Optimization Design

Date: 2026-06-18
Status: Approved for planning
Scope: Relationship Decoder full-chain product experience

## Goal

Upgrade the Relationship Decoder from an AI analysis display page into a communication decision page that is easier to trust, easier to scan, and easier to act on.

The design optimizes four user problems together:

- Results are too dense and lack a clear reading order.
- Analysis can feel generic because evidence and uncertainty are not visible.
- Text, image, and audio input states need clearer feedback.
- Users need concrete next replies and action steps, not only diagnosis.

## Non-Goals

- Do not redesign the whole application.
- Do not rebuild history, dashboard, or dojo flows in this phase.
- Do not remove existing response fields such as `subtext`, `emotions`, `powerBalance`, `icebergAnalysis`, `egoAnalysis`, `gottmanCheck`, `strategies`, `atmosphere`, or `analysisSummary`.
- Do not expose model chain-of-thought. Show evidence, judgment basis, confidence limits, and actionable suggestions instead.

## Recommended Approach

Use a compatible response-contract expansion plus targeted frontend restructuring.

The backend keeps returning the current fields and adds product-oriented fields. The frontend prefers the new fields when present and falls back to the current layout for older history records or partial responses. This avoids a large rewrite while improving the core experience.

## Product Information Architecture

The result page is reorganized into three layers.

### Layer 1: Action Summary

This appears first and answers what the user should do next.

It shows:

- `riskLevel`: low, medium, high, or urgent.
- `priorityInsight`: the core relationship dynamic in one concise judgment.
- `actionPlan`: three concrete next steps.
- `nextReplies`: copyable reply options, such as soft, firm, deescalate, and clarify.

### Layer 2: Evidence And Confidence

This explains why the AI made the judgment.

It shows:

- `evidenceQuotes`: key phrases from the original input.
- Evidence-linked judgments through each quote's `signal` and `interpretation`.
- `confidence`: overall confidence and important limits.
- `followUpQuestions`: questions that would improve the analysis if context is missing.

### Layer 3: Professional Models

This preserves the existing analytical depth but moves it below the decision-oriented sections.

It keeps:

- Relationship weather.
- Communication flags and Gottman checks.
- Emotion radar and Big Five radar when available.
- Four-sides subtext model.
- Power dynamics.
- Satir iceberg.
- TA ego-state analysis.
- Existing relationship analysis text when present.

## Backend Response Contract

The AI analysis JSON should keep all existing fields and add the following stable fields:

```json
{
  "riskLevel": {
    "level": "low|medium|high|urgent",
    "label": "中风险",
    "reason": "判断风险等级的主要依据"
  },
  "priorityInsight": {
    "title": "核心判断",
    "summary": "一句话说明这段对话最值得注意的关系动力",
    "whyItMatters": "这对用户下一步沟通有什么影响"
  },
  "evidenceQuotes": [
    {
      "quote": "原文关键句",
      "speaker": "对方|我|未知",
      "signal": "控制|回避|试探|求助|攻击|边界模糊",
      "interpretation": "这句话为什么支持当前判断"
    }
  ],
  "confidence": {
    "score": 0.75,
    "label": "低|中|高",
    "limits": ["缺少前文", "无法确认语气"]
  },
  "nextReplies": [
    {
      "style": "soft|firm|deescalate|clarify",
      "label": "温和回应",
      "text": "可直接复制的话术",
      "whenToUse": "适用场景",
      "risk": "可能副作用"
    }
  ],
  "actionPlan": [
    {
      "step": 1,
      "title": "先确认事实",
      "description": "具体行动"
    }
  ],
  "followUpQuestions": [
    "你们之前是否已有类似冲突？"
  ]
}
```

### Backend Data Flow

1. Text, image, or audio input reaches the existing analysis endpoint.
2. Image and audio paths extract `extractedContent` first.
3. All paths call the existing `analyzeText(content, relationship)`.
4. The prompt asks for existing fields plus the new product fields.
5. `parseResponse()` parses JSON and returns the full result.
6. A lightweight normalization step fills safe defaults for missing new fields while preserving old fields.
7. The frontend renders new sections first and falls back to old sections when needed.

## Frontend Component Design

`ResultPanel.vue` should become an orchestration component instead of a large template.

New or extracted components:

- `ActionSummary.vue`: renders `riskLevel`, `priorityInsight`, and `actionPlan`.
- `ReplySuggestions.vue`: renders copyable `nextReplies`.
- `EvidencePanel.vue`: renders `evidenceQuotes`, `confidence`, and `followUpQuestions`.
- `ProfessionalModels.vue`: hosts the existing radar, subtext, power, iceberg, TA, Gottman, and relationship sections.

Rendering behavior:

- If new fields exist, show action summary, evidence, reply suggestions, then professional models.
- If new fields do not exist, preserve the current legacy layout so older history remains readable.
- If only some new fields exist, show available sections with concise empty states.

## Input Experience Design

`InputPanel.vue` should receive targeted changes only.

Changes:

- Show what will be analyzed before submit: text, image, audio, or a combination.
- After image or audio analysis, mark the filled text as system-recognized content and ask the user to review it.
- Preserve current input and attachment state after an analysis failure.
- Add a retry path for the same input.
- When an attachment is removed in the child component, notify the parent so pending files stay synchronized.

## Error Handling

- Invalid AI JSON: return a clear analysis-format error, do not save history, and allow retry.
- Missing new fields: backend normalization and frontend fallback keep the result renderable.
- Image or audio extraction failure: stop before text analysis and ask the user to retry upload or paste text manually.
- Network and authentication errors: continue using the existing axios error handling and token refresh flow.
- History save failure: do not block result display; keep the current non-blocking behavior.

## Testing Plan

Backend tests:

- `PromptsTest`: verifies the prompt includes the new contract fields.
- `AIServiceImplTest`: covers parse and normalization for complete new fields, missing new fields, and invalid JSON.
- `InsightControllerTest`: verifies `analyze` returns compatible old fields and new fields.

Frontend tests:

- `ResultPanel.test.js`: covers new-structure rendering, legacy fallback, and partial-field rendering.
- Component tests for `ActionSummary`, `ReplySuggestions`, `EvidencePanel`, and `ProfessionalModels`.
- `DecoderView.test.js`: covers image and audio extracted-content notices, retry after failure, and attachment state preservation.
- `InputPanel.test.js`: covers attachment status and remove events.

Verification commands:

```bash
cd frontend && npm run test:run
cd frontend && npm run build
cd backend && JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home mvn test
```

## Implementation Phases

### Phase 1: Output Contract

Update the analysis prompt, add backend normalization, and cover new response behavior with tests.

### Phase 2: Result Page

Split the large result template into focused components and render action, evidence, reply, and professional sections in the new order.

### Phase 3: Input Experience

Improve input mode status, extracted-content notice, retry behavior, and attachment synchronization.

### Phase 4: Verification

Run frontend tests, frontend build, Java 21 backend tests, and one representative manual sample to check readability.

## Success Criteria

- A user can identify risk level, core judgment, and a next reply within the first screen of results.
- Every major judgment can point to at least one evidence quote or state a confidence limit.
- Old history records still render without crashing.
- Text, image, and audio analysis paths remain supported.
- The full automated verification set passes under the documented commands.
