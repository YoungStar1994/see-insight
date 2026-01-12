// --- 模拟 AI 逻辑 (Mock AI Service) ---
// 在真实生产环境中，这里会调用 DeepSeek 或 GPT-4 的 API
export const mockAnalyzeText = async (text) => {
    return new Promise((resolve) => {
        setTimeout(() => {
            // 简单的关键词触发逻辑，用于模拟 AI 反应
            const isToxic = text.includes("总是") || text.includes("从来") || text.includes("随便") || text.includes("必须") || text.includes("错") || text.includes("少管");
            const isGuilt = text.includes("失望") || text.includes("为了你好") || text.includes("良心") || text.includes("外人");
            const isAnxious = text.includes("考虑过我的感受") || text.includes("不在乎") || text.includes("逃避");

            resolve({
                id: Date.now(),
                original: text,
                // 模拟潜台词解码
                subtext: isToxic
                    ? "我正在通过绝对化的语言（'总是'、'从来'）来否定你的努力，以此建立我的优越感。"
                    : isGuilt
                        ? "我试图利用内疚感来控制你的行为，让你觉得亏欠我，从而顺从我的意愿。"
                        : isAnxious
                            ? "我表面在指责，实际上是感到不安全，通过'抗议'的方式来索取你的关注和安抚。"
                            : "我表面在陈述事实，实际上在表达被忽视的委屈，希望你能主动安抚我。",
                // 模拟情绪分析
                emotion: {
                    primary: isToxic ? "攻击性 (Aggression)" : isGuilt ? "操控 (Manipulation)" : isAnxious ? "焦虑/绝望 (Anxiety)" : "防御 (Defensive)",
                    intensity: isToxic ? 85 : isAnxious ? 75 : 60, // 0-100
                    color: isToxic ? "text-red-500" : isGuilt ? "text-orange-500" : isAnxious ? "text-purple-400" : "text-blue-500"
                },
                // 模拟权力动态
                powerDynamic: {
                    userScore: isToxic ? 30 : isAnxious ? 40 : 45, // 用户地位
                    otherScore: isToxic ? 70 : isAnxious ? 60 : 55, // 对方地位
                    status: isToxic ? "低位 (Low Ground)" : isAnxious ? "恳求位 (Pleading)" : "均势 (Balanced)"
                },
                // 模拟风险标签
                flags: isToxic
                    ? ["绝对化概括", "情绪发泄", "潜在的PUA"]
                    : isGuilt
                        ? ["情感勒索", "受害者扮演"]
                        : isAnxious
                            ? ["焦虑依恋", "过度索取"]
                            : ["回避沟通"],
                // 模拟建议
                advice: {
                    soft: isAnxious ? "我们可以先冷静一下吗？我听到你的不安了，但我现在状态也不好。" : "我理解你的失望，但我现在感到压力很大，我们可以换个时间平静地谈谈吗？",
                    firm: isAnxious ? "你的感受很重要，但请不要用指责的方式表达。我们可以一起解决问题，而不是互相攻击。" : "请不要用这种概括性的词语评价我。我们可以讨论具体的问题，但我不接受这种指责。"
                }
            });
        }, 2000); // 模拟 2秒 分析时间
    });
};
