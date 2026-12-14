package com.essaygradinganalytics.modules.ai.api;

import com.essaygradinganalytics.modules.ai.model.GradingRequest;
import com.essaygradinganalytics.modules.ai.model.GradingResult;

/**
 * 智能处理层对外的唯一入口。
 *
 * <p>只接收「作文 + 评分标准」，返回「评分 + 批注 + 总评」，不读写业务表。
 * 任务状态、落库、教师复核都属于 grading 模块的职责，不要放进实现类里。
 */
public interface GradingEngine {

	/**
	 * 同步执行一次批改，耗时可到几十秒，调用方应放在异步任务线程里。
	 * @throws com.essaygradinganalytics.common.BusinessException 调用失败时抛出，错误码为 AI_CALL_FAILED
	 */
	GradingResult grade(GradingRequest request);

}
