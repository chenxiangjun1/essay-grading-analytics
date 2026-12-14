package com.essaygradinganalytics.modules.ai.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/**
 * 一次批改的结果。这是 AI 初步批改的原始结果，须经教师复核后才能发布给学生。
 *
 * @param totalScore 总分
 * @param dimensions 各评分维度的得分
 * @param comments 逐条批注
 * @param overallComment 总评
 */
public record GradingResult(@JsonPropertyDescription("作文总分") int totalScore,
		@JsonPropertyDescription("各评分维度的得分明细") List<ScoreDimension> dimensions,
		@JsonPropertyDescription("逐条批注，每条的 quote 必须能在原文中找到") List<EssayComment> comments,
		@JsonPropertyDescription("总评：先肯定优点，再指出最需要改进的一到两个问题") String overallComment) {
}
