package com.essaygradinganalytics.modules.ai.prompt;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * 提示词模板。模板文件放在 resources/prompts 下，调整提示词不需要改 Java 代码。
 *
 * <p>注意：Spring AI 2.x 的占位符是<b>单花括号</b>，写成 {变量名}。旧文档里的 {{变量名}} 不会报错，
 * 但会被错误渲染成变量名本身。模板正文里不要出现其他花括号。
 */
@Component
public class PromptTemplates {

	private static final String GRADING_SYSTEM_PATH = "prompts/grading-system.st";

	private static final String GRADING_USER_PATH = "prompts/grading-user.st";

	private final String gradingSystem;

	private final PromptTemplate gradingUser;

	public PromptTemplates() {
		this.gradingSystem = read(GRADING_SYSTEM_PATH);
		this.gradingUser = new PromptTemplate(new ClassPathResource(GRADING_USER_PATH));
	}

	/** 批改的系统提示词，没有变量 */
	public String gradingSystem() {
		return this.gradingSystem;
	}

	/** 批改的用户提示词 */
	public String gradingUser(int grade, String rubric, String essayText) {
		// 变量的值不会被再次解析，作文原文里有花括号也不受影响
		return this.gradingUser.render(Map.of("grade", grade, "rubric", rubric, "essayText", essayText));
	}

	private static String read(String path) {
		try {
			return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
		}
		catch (IOException e) {
			throw new IllegalStateException("无法读取提示词模板: " + path, e);
		}
	}

}
