package com.essaygradinganalytics.modules.ai.model;

/**
 * 一次批改请求的输入。
 *
 * @param essayId 作文 ID，只用于日志追踪
 * @param grade 年级，例如 3 表示三年级
 * @param essayText 作文原文（OCR 识别并校正后的文本）
 * @param rubric 评分细则，按年级和文体检索得到
 */
public record GradingRequest(String essayId, int grade, String essayText, String rubric) {
}
