/**
 * 批改任务：异步调度、状态流转（待批改 → AI 初批 → 待复核 → 已发布）、教师复核与修正。
 *
 * <p>本模块通过 GradingEngine 接口调用智能处理层，自己不直接接触大模型。
 */
package com.essaygradinganalytics.modules.grading;
