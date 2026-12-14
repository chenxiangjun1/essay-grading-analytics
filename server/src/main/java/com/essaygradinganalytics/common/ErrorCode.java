package com.essaygradinganalytics.common;

import org.springframework.http.HttpStatus;

/**
 * 业务错误码。前四位与 HTTP 状态码对齐，1000 以后是本系统自定义的。
 */
public enum ErrorCode {

	OK(0, "成功", HttpStatus.OK),
	BAD_REQUEST(400, "请求参数有误", HttpStatus.BAD_REQUEST),
	UNAUTHORIZED(401, "未登录", HttpStatus.UNAUTHORIZED),
	FORBIDDEN(403, "没有权限执行该操作", HttpStatus.FORBIDDEN),
	NOT_FOUND(404, "资源不存在", HttpStatus.NOT_FOUND),

	AI_CALL_FAILED(1001, "大模型调用失败", HttpStatus.BAD_GATEWAY),
	AI_OUTPUT_INVALID(1002, "大模型返回的结果不合法", HttpStatus.BAD_GATEWAY),
	OCR_UNAVAILABLE(1003, "文字识别服务不可用", HttpStatus.SERVICE_UNAVAILABLE),

	INTERNAL_ERROR(500, "服务器内部错误", HttpStatus.INTERNAL_SERVER_ERROR);

	private final int code;

	private final String message;

	private final HttpStatus httpStatus;

	ErrorCode(int code, String message, HttpStatus httpStatus) {
		this.code = code;
		this.message = message;
		this.httpStatus = httpStatus;
	}

	public int getCode() {
		return this.code;
	}

	public String getMessage() {
		return this.message;
	}

	public HttpStatus getHttpStatus() {
		return this.httpStatus;
	}

}
