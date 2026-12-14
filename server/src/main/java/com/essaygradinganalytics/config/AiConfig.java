package com.essaygradinganalytics.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 大模型相关的 Bean。业务模块不要直接注入 ChatClient，统一通过 GradingEngine 接口使用，
 * 这样换模型厂商或改成调用独立服务时只动 ai 模块。
 */
@Configuration(proxyBeanMethods = false)
public class AiConfig {

	@Bean
	public ChatClient gradingChatClient(ChatClient.Builder builder) {
		return builder.build();
	}

}
