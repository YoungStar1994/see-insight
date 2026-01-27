package com.insight.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DojoConfig 单元测试
 */
class DojoConfigTest {

    private DojoConfig dojoConfig;

    @BeforeEach
    void setUp() {
        dojoConfig = new DojoConfig();
        dojoConfig.initDefaultConfig();
    }

    @Test
    @DisplayName("initDefaultConfig - 应初始化 6 个角色")
    void initDefaultConfig_CreatesAllCharacters() {
        assertEquals(6, dojoConfig.getCharacters().size());
        assertTrue(dojoConfig.getCharacters().containsKey("controller"));
        assertTrue(dojoConfig.getCharacters().containsKey("avoidant"));
        assertTrue(dojoConfig.getCharacters().containsKey("pleaser"));
        assertTrue(dojoConfig.getCharacters().containsKey("narcissist"));
        assertTrue(dojoConfig.getCharacters().containsKey("mother_in_law"));
        assertTrue(dojoConfig.getCharacters().containsKey("boss"));
    }

    @Test
    @DisplayName("initDefaultConfig - 应初始化 2 个场景")
    void initDefaultConfig_CreatesAllScenarios() {
        assertEquals(2, dojoConfig.getScenarios().size());
        assertTrue(dojoConfig.getScenarios().containsKey("refuse_loan"));
        assertTrue(dojoConfig.getScenarios().containsKey("ask_raise"));
    }

    @Test
    @DisplayName("getCharacter - 应返回正确的角色")
    void getCharacter_ReturnsCorrectCharacter() {
        DojoConfig.Character controller = dojoConfig.getCharacter("controller");

        assertNotNull(controller);
        assertEquals("controller", controller.getId());
        assertEquals("控制型人格 (The Controller)", controller.getName());
        assertNotNull(controller.getDescription());
        assertFalse(controller.getTraits().isEmpty());
        assertNotNull(controller.getOpening());
    }

    @Test
    @DisplayName("getCharacter - 不存在的角色应返回 null")
    void getCharacter_NonExistent_ReturnsNull() {
        assertNull(dojoConfig.getCharacter("nonexistent"));
    }

    @Test
    @DisplayName("getScenario - 应返回正确的场景")
    void getScenario_ReturnsCorrectScenario() {
        DojoConfig.Scenario scenario = dojoConfig.getScenario("refuse_loan");

        assertNotNull(scenario);
        assertEquals("refuse_loan", scenario.getId());
        assertEquals("拒绝借钱", scenario.getName());
        assertEquals("Hard", scenario.getDifficulty());
        assertEquals("controller", scenario.getCharacterBase());
    }

    @Test
    @DisplayName("getDefaultCharacter - 应返回控制型人格")
    void getDefaultCharacter_ReturnsController() {
        DojoConfig.Character defaultChar = dojoConfig.getDefaultCharacter();

        assertNotNull(defaultChar);
        assertEquals("controller", defaultChar.getId());
    }

    @Test
    @DisplayName("角色特点 - 每个角色应有 4 个特点")
    void characterTraits_EachHasFourTraits() {
        for (DojoConfig.Character character : dojoConfig.getCharacters().values()) {
            assertEquals(4, character.getTraits().size(),
                    "Character " + character.getId() + " should have 4 traits");
        }
    }
}
