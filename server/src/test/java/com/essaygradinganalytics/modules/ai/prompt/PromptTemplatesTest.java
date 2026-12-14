package com.essaygradinganalytics.modules.ai.prompt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 不连大模型，只验证提示词模板能正确加载并填充变量。
 */
class PromptTemplatesTest {

	private final PromptTemplates promptTemplates = new PromptTemplates();

	@Test
	void gradingSystemPromptIsLoaded() {
		String system = this.promptTemplates.gradingSystem();

		assertTrue(system.contains("小学语文教师"));
		assertFalse(system.contains("{"));
	}

	@Test
	void gradingUserPromptIsRenderedWithVariables() {
		String prompt = this.promptTemplates.gradingUser(3, "内容 20 分，结构 10 分", "今天天气很好。");

		assertTrue(prompt.contains("小学3年级"));
		assertTrue(prompt.contains("内容 20 分，结构 10 分"));
		assertTrue(prompt.contains("今天天气很好。"));
		assertFalse(prompt.contains("{"));
	}

	@Test
	void bracesInsideValuesAreKeptAsIs() {
		String prompt = this.promptTemplates.gradingUser(3, "内容 {好}", "我写了一句{话}。");

		assertTrue(prompt.contains("内容 {好}"));
		assertTrue(prompt.contains("我写了一句{话}。"));
		// 两个变量各带一个左花括号，原样保留，说明变量的值不会被当成模板再解析
		assertEquals(2, prompt.chars().filter(c -> c == '{').count());
	}

}
