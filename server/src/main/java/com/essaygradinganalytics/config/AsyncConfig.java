package com.essaygradinganalytics.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 批改任务线程池。大模型一次调用要几十秒，必须放在独立线程里跑，不能占用页面请求线程。
 */
@Configuration(proxyBeanMethods = false)
@EnableAsync
@EnableConfigurationProperties(AsyncConfig.GradingExecutorProperties.class)
public class AsyncConfig {

	/** 线程池大小可在 application.yml 的 app.async.grading 下调整 */
	@Bean("gradingTaskExecutor")
	public ThreadPoolTaskExecutor gradingTaskExecutor(GradingExecutorProperties properties) {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setThreadNamePrefix(properties.threadNamePrefix());
		executor.setCorePoolSize(properties.corePoolSize());
		executor.setMaxPoolSize(properties.maxPoolSize());
		executor.setQueueCapacity(properties.queueCapacity());
		executor.setWaitForTasksToCompleteOnShutdown(true);
		executor.setAwaitTerminationSeconds(properties.awaitTerminationSeconds());
		return executor;
	}

	@ConfigurationProperties(prefix = "app.async.grading")
	public record GradingExecutorProperties(@DefaultValue("4") int corePoolSize,
			@DefaultValue("8") int maxPoolSize, @DefaultValue("200") int queueCapacity,
			@DefaultValue("grading-") String threadNamePrefix, @DefaultValue("30") int awaitTerminationSeconds) {

	}

}
