package com.essaygradinganalytics.common;

/**
 * 所有接口统一的返回结构。
 *
 * @param code 业务错误码，0 表示成功
 * @param message 提示信息
 * @param data 业务数据，失败时为 null
 */
public record ApiResponse<T>(int code, String message, T data) {

	public static <T> ApiResponse<T> ok(T data) {
		return new ApiResponse<>(ErrorCode.OK.getCode(), ErrorCode.OK.getMessage(), data);
	}

	public static ApiResponse<Void> fail(ErrorCode errorCode, String message) {
		return new ApiResponse<>(errorCode.getCode(), message, null);
	}

}
