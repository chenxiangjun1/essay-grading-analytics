package com.essaygradinganalytics.modules.ai.core;

import com.essaygradinganalytics.common.BusinessException;
import com.essaygradinganalytics.common.ErrorCode;
import com.essaygradinganalytics.modules.ai.api.GradingEngine;
import com.essaygradinganalytics.modules.ai.model.GradingRequest;
import com.essaygradinganalytics.modules.ai.model.GradingResult;
import com.essaygradinganalytics.modules.ai.prompt.PromptTemplates;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

/**
 * 基于大模型的批改实现：拼提示词 → 调用模型 → 得到结构化结果。
 *
 * <p>模型返回的 JSON 会直接映射为 {@link GradingResult}。失败重试由 Spring AI 的重试机制处理，
 * 这里只负责把最终失败转成统一的业务异常。
 */
@Component
public class LlmGradingEngine implements GradingEngine {

	private static final Logger log = LoggerFactory.getLogger(LlmGradingEngine.class);

	private final ChatClient gradingChatClient;

	private final PromptTemplates promptTemplates;

	public LlmGradingEngine(ChatClient gradingChatClient, PromptTemplates promptTemplates) {
		this.gradingChatClient = gradingChatClient;
		this.promptTemplates = promptTemplates;
	}

	@Override
	public GradingResult grade(GradingRequest request) {
		String userPrompt = this.promptTemplates.gradingUser(request.grade(), request.rubric(),
				request.essayText());
		long start = System.currentTimeMillis();
		try {
			GradingResult result = this.gradingChatClient.prompt()
				.system(this.promptTemplates.gradingSystem())
				.user(userPrompt)
				.call()
				.entity(GradingResult.class);
			log.info("作文 {} 批改完成，总分 {}，耗时 {} ms", request.essayId(), result.totalScore(),
					System.currentTimeMillis() - start);
			return result;
		}
		catch (BusinessException e) {
			throw e;
		}
		catch (Exception e) {
			throw new BusinessException(ErrorCode.AI_CALL_FAILED, "大模型批改失败: " + e.getMessage(), e);
		}
	}

}
