package com.essaygradinganalytics.modules.ai.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/**
 * 一条批注（对应纸面上的旁批）。
 *
 * @param quote 被批注的原文片段
 * @param type 批注类型，如「错别字」「病句」「好句」「标点」
 * @param comment 批注内容与修改建议
 */
public record EssayComment(@JsonPropertyDescription("被批注的原文片段，必须从作文原文中原样摘录，不得改写") String quote,
		@JsonPropertyDescription("批注类型，如：错别字、病句、好句、标点") String type,
		@JsonPropertyDescription("批注内容：指出问题并给出修改建议，用小学生能看懂的话") String comment) {
}
