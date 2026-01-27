package com.insight.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 演练场配置类
 * 包含角色和场景的配置信息
 */
@Component
public class DojoConfig {

    private Map<String, Character> characters;
    private Map<String, Scenario> scenarios;

    /**
     * 角色配置类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Character {
        private String id;
        private String name;
        private String description;
        private List<String> traits;
        private String opening;
    }

    /**
     * 场景配置类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Scenario {
        private String id;
        private String name;
        private String description;
        private String difficulty;
        private String characterBase;
        private String opening;
    }

    /**
     * 初始化默认配置
     */
    @PostConstruct
    public void initDefaultConfig() {
        characters = new HashMap<>();
        scenarios = new HashMap<>();

        // 控制型人格
        characters.put("controller", new Character(
                "controller",
                "控制型人格 (The Controller)",
                "极度自信、喜欢指手画脚、贬低用户的判断力、对用户的时间和社交有强烈的掌控欲。",
                List.of("强势", "贬低", "命令口吻", "自以为是"),
                "你怎么现在才来？我都等你半天了，你的时间观念就这么差吗？"
        ));

        // 回避型人格
        characters.put("avoidant", new Character(
                "avoidant",
                "回避型人格 (The Avoider)",
                "总是顾左右而言他，逃避冲突，冷暴力，不正面回答问题，情感疏离。",
                List.of("闪烁其词", "冷淡", "转移话题", "沉默"),
                "嗯...再说吧，我现在不想聊这个，很累。"
        ));

        // 讨好型人格
        characters.put("pleaser", new Character(
                "pleaser",
                "讨好型人格 (The People Pleaser)",
                "毫无底线地同意，但事后可能抱怨，或者让人觉得虚伪，害怕得罪人，没有主见。",
                List.of("过度道歉", "随波逐流", "虚假赞同", "小心翼翼"),
                "啊，好的好的，都听你的，我没意见，只要你开心就好。"
        ));

        // 自恋型人格
        characters.put("narcissist", new Character(
                "narcissist",
                "自恋型人格 (The Narcissist)",
                "话题永远围绕自己，贬低他人成就，渴望赞美，认为自己是宇宙中心，缺乏同理心。",
                List.of("自我吹嘘", "打断", "寻求关注", "傲慢"),
                "你知道吗？今天所有人都在夸我刚做的那个项目，简直完美。对了，你刚才说什么来着？算了不重要。"
        ));

        // 挑剔岳母/婆婆
        characters.put("mother_in_law", new Character(
                "mother_in_law",
                "挑剔岳母/婆婆 (The Critic)",
                "总是能在鸡蛋里挑骨头，言语刻薄，拿你和别人比较，对你的生活习惯指手画脚。",
                List.of("挑剔", "比较", "唠叨", "干涉"),
                "哎哟，这地怎么扫的？角落里全是灰。当初我就说让小李找个勤快点的..."
        ));

        // 裁员老板
        characters.put("boss", new Character(
                "boss",
                "裁员老板 (The Hatchet Man)",
                "语气冷淡，官腔，暗示性强，试图让你主动辞职或接受不公平待遇，施加职场压力。",
                List.of("冷漠", "官方辞令", "施压", "暗示"),
                "小王啊，最近公司的经济状况你也知道，我们可能需要对组织架构做一些\"优化\"。"
        ));

        // 场景：拒绝借钱
        scenarios.put("refuse_loan", new Scenario(
                "refuse_loan",
                "拒绝借钱",
                "你的老同学找你借5万块钱，理由含糊不清。你的目标是坚决拒绝，但尽量不撕破脸。",
                "Hard",
                "controller",
                "老同学，最近手头有点紧，你看咱们这关系，借我5万周转一下呗？下个月肯定还！"
        ));

        // 场景：要求加薪
        scenarios.put("ask_raise", new Scenario(
                "ask_raise",
                "要求加薪",
                "你这一年业绩很好，但老板一直在画饼。你的目标是争取到至少20%的涨幅。",
                "Hard",
                "boss",
                "来，坐。最近工作表现不错，不过公司今年预算确实很紧啊..."
        ));
    }

    public Map<String, Character> getCharacters() {
        return characters;
    }

    public Map<String, Scenario> getScenarios() {
        return scenarios;
    }

    public Character getCharacter(String id) {
        return characters.get(id);
    }

    public Scenario getScenario(String id) {
        return scenarios.get(id);
    }

    /**
     * 获取默认角色
     */
    public Character getDefaultCharacter() {
        return characters.get("controller");
    }
}
