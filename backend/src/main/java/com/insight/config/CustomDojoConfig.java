package com.insight.config;

import com.insight.entity.CustomDojoRole;
import com.insight.entity.CustomDojoScenario;
import com.insight.mapper.CustomDojoRoleMapper;
import com.insight.mapper.CustomDojoScenarioMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CustomDojoConfig {

    private static final Map<String, List<String>> STYLE_TRAITS = Map.of(
            "控制型", List.of("强势推进", "压迫感", "边界测试"),
            "回避型", List.of("情绪抽离", "模糊回应", "话题偏转"),
            "讨好型", List.of("过度配合", "回避冲突", "压抑真实需求"),
            "自恋型", List.of("自我中心", "寻求关注", "贬低他人"),
            "被动攻击型", List.of("阴阳怪气", "延迟反击", "情绪暗流")
    );

    private final CustomDojoRoleMapper customDojoRoleMapper;
    private final CustomDojoScenarioMapper customDojoScenarioMapper;

    public CustomDojoRole saveCustomRole(Long userId, String name, String description, String behaviorStyle, String difficulty) {
        CustomDojoRole role = new CustomDojoRole();
        role.setId("custom-role-" + UUID.randomUUID().toString().replace("-", ""));
        role.setUserId(userId);
        role.setName(name);
        role.setDescription(description);
        role.setBehaviorStyle(behaviorStyle);
        role.setDifficulty(difficulty);
        role.setOpening(buildRoleOpening(name, behaviorStyle, description));
        customDojoRoleMapper.insert(role);
        return role;
    }

    public CustomDojoScenario saveCustomScenario(Long userId, String name, String description, String objective,
                                                 String possibleReactions) {
        CustomDojoScenario scenario = new CustomDojoScenario();
        scenario.setId("custom-scenario-" + UUID.randomUUID().toString().replace("-", ""));
        scenario.setUserId(userId);
        scenario.setName(name);
        scenario.setDescription(description);
        scenario.setObjective(objective);
        scenario.setPossibleReactions(possibleReactions);
        scenario.setOpening(buildScenarioOpening(possibleReactions));
        customDojoScenarioMapper.insert(scenario);
        return scenario;
    }

    public List<Map<String, Object>> getCustomRoleViews(Long userId) {
        if (userId == null || userId <= 0) {
            return List.of();
        }

        return customDojoRoleMapper.selectByUserId(userId).stream()
                .map(this::toRoleView)
                .toList();
    }

    public List<Map<String, Object>> getCustomScenarioViews(Long userId) {
        if (userId == null || userId <= 0) {
            return List.of();
        }

        return customDojoScenarioMapper.selectByUserId(userId).stream()
                .map(this::toScenarioView)
                .toList();
    }

    public Map<String, Object> buildCharactersView(Map<String, DojoConfig.Character> defaults, Long userId) {
        Map<String, Object> result = new LinkedHashMap<>();
        defaults.forEach((key, value) -> result.put(key, toDefaultCharacterView(value)));

        if (userId != null && userId > 0) {
            customDojoRoleMapper.selectByUserId(userId)
                    .forEach(role -> result.put(role.getId(), toRoleView(role)));
        }

        return result;
    }

    public Map<String, Object> buildScenariosView(Map<String, DojoConfig.Scenario> defaults, Long userId) {
        Map<String, Object> result = new LinkedHashMap<>();
        defaults.forEach((key, value) -> result.put(key, toDefaultScenarioView(value)));

        if (userId != null && userId > 0) {
            customDojoScenarioMapper.selectByUserId(userId)
                    .forEach(scenario -> result.put(scenario.getId(), toScenarioView(scenario)));
        }

        return result;
    }

    public DojoConfig.Character getCustomCharacter(Long userId, String roleId) {
        if (userId == null || userId <= 0 || roleId == null || roleId.isBlank()) {
            return null;
        }

        CustomDojoRole role = customDojoRoleMapper.selectByUserIdAndId(userId, roleId);
        if (role == null) {
            return null;
        }

        return new DojoConfig.Character(
                role.getId(),
                role.getName(),
                role.getDescription(),
                buildTraits(role.getBehaviorStyle(), role.getDescription()),
                role.getOpening()
        );
    }

    public CustomDojoScenario getCustomScenario(Long userId, String scenarioId) {
        if (userId == null || userId <= 0 || scenarioId == null || scenarioId.isBlank()) {
            return null;
        }

        return customDojoScenarioMapper.selectByUserIdAndId(userId, scenarioId);
    }

    public DojoConfig.Character buildScenarioOpponent(CustomDojoScenario scenario) {
        if (scenario == null) {
            return null;
        }

        return new DojoConfig.Character(
                scenario.getId() + "-opponent",
                scenario.getName() + " · 场景对手",
                defaultText(scenario.getPossibleReactions(), scenario.getDescription()),
                List.of("情境驱动", "动态试探", "目标牵引"),
                scenario.getOpening()
        );
    }

    public String buildScenarioPrompt(CustomDojoScenario scenario) {
        if (scenario == null) {
            return "";
        }

        return String.format(
                "\n当前剧本：【%s】\n场景描述：%s\n你的目标：%s\n对方可能反应：%s\n",
                scenario.getName(),
                scenario.getDescription(),
                scenario.getObjective(),
                scenario.getPossibleReactions()
        );
    }

    public Map<String, Object> toRoleView(CustomDojoRole role) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", role.getId());
        view.put("name", role.getName());
        view.put("description", role.getDescription());
        view.put("traits", buildTraits(role.getBehaviorStyle(), role.getDescription()));
        view.put("opening", role.getOpening());
        view.put("difficulty", role.getDifficulty());
        view.put("behaviorStyle", role.getBehaviorStyle());
        view.put("custom", true);
        return view;
    }

    public Map<String, Object> toScenarioView(CustomDojoScenario scenario) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", scenario.getId());
        view.put("name", scenario.getName());
        view.put("description", buildScenarioSummary(scenario));
        view.put("opening", scenario.getOpening());
        view.put("objective", scenario.getObjective());
        view.put("possibleReactions", scenario.getPossibleReactions());
        view.put("custom", true);
        return view;
    }

    private Map<String, Object> toDefaultCharacterView(DojoConfig.Character character) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", character.getId());
        view.put("name", character.getName());
        view.put("description", character.getDescription());
        view.put("traits", character.getTraits());
        view.put("opening", character.getOpening());
        view.put("custom", false);
        return view;
    }

    private Map<String, Object> toDefaultScenarioView(DojoConfig.Scenario scenario) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", scenario.getId());
        view.put("name", scenario.getName());
        view.put("description", scenario.getDescription());
        view.put("difficulty", scenario.getDifficulty());
        view.put("characterBase", scenario.getCharacterBase());
        view.put("opening", scenario.getOpening());
        view.put("custom", false);
        return view;
    }

    private List<String> buildTraits(String behaviorStyle, String description) {
        List<String> traits = new ArrayList<>(STYLE_TRAITS.getOrDefault(behaviorStyle, List.of("情绪压力", "边界测试")));
        if (description != null && !description.isBlank()) {
            Arrays.stream(description
                            .replace('，', ' ')
                            .replace('、', ' ')
                            .replace('。', ' ')
                            .split("\\s+"))
                    .map(String::trim)
                    .filter(part -> !part.isBlank() && part.length() <= 8)
                    .limit(2)
                    .forEach(traits::add);
        }
        return traits.stream().distinct().limit(5).toList();
    }

    private String buildRoleOpening(String name, String behaviorStyle, String description) {
        String safeName = defaultText(name, "这个角色");
        String safeDescription = defaultText(description, "我可不会轻易顺着你的节奏走。");

        return switch (defaultText(behaviorStyle, "").toLowerCase(Locale.ROOT)) {
            case "控制型" -> "先按我的节奏来。" + safeDescription;
            case "回避型" -> "这个话题先放一放吧，我现在不想正面回应。";
            case "讨好型" -> "你想怎么安排都行，我尽量配合，不过你别让我太为难。";
            case "自恋型" -> "说真的，先听我讲完。关于" + safeName + "，重点应该放在我身上。";
            case "被动攻击型" -> "你当然可以这么理解，我只是觉得有些话不用说得太明白。";
            default -> safeName + "已经在观察你的反应了，你最好认真回答。";
        };
    }

    private String buildScenarioOpening(String possibleReactions) {
        String source = defaultText(possibleReactions, "我不会轻易接受你的第一反应，你需要给出更有说服力的回应。");
        String normalized = source.replace('\n', ' ').trim();
        if (normalized.length() <= 80) {
            return normalized;
        }
        return normalized.substring(0, 80) + "...";
    }

    private String buildScenarioSummary(CustomDojoScenario scenario) {
        return String.format("%s 目标：%s",
                defaultText(scenario.getDescription(), "你设计了一段新的高压互动情境。"),
                defaultText(scenario.getObjective(), "稳住局面并拿回主动权"));
    }

    private String defaultText(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
