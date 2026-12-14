package com.essaygradinganalytics.common;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 连通性检查：前端框架先用它验证「页面 → Vite 代理 → 后端」这条链路是通的。
 */
@RestController
@RequestMapping("/api")
public class PingController {

	private final Environment environment;

	public PingController(Environment environment) {
		this.environment = environment;
	}

	@GetMapping("/ping")
	public ApiResponse<Map<String, Object>> ping() {
		// 没显式指定配置档时.getActiveProfiles() 为空，此时生效的是默认配置档
		String[] profiles = this.environment.getActiveProfiles();
		if (profiles.length == 0) {
			profiles = this.environment.getDefaultProfiles();
		}
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("service", "essay-grading-analytics-server");
		data.put("profile", String.join(",", profiles));
		data.put("time", Instant.now().toString());
		return ApiResponse.ok(data);
	}

}
