package com.essaygradinganalytics.modules.ai.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/**
 * 单个评分维度的得分与依据。
 *
 * @param name 维度名称，如「内容」「结构」「语言」
 * @param score 该维度得分
 * @param maxScore 该维度满分
 * @param reason 扣分或得分的依据
 */
public record ScoreDimension(@JsonPropertyDescription("维度名称，如：内容、结构、语言") String name,
		@JsonPropertyDescription("该维度得分，不能超过满分") int score,
		@JsonPropertyDescription("该维度满分") int maxScore,
		@JsonPropertyDescription("打分依据，说明扣分点") String reason) {
}
