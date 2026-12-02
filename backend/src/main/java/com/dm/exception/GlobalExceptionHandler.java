package com.dm.exception;

import com.dm.dto.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器：统一把后端异常转成标准 JSON 返回，
 * 避免堆栈信息直接暴露到前端。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务运行时异常：返回异常提示信息。
     */
    @ExceptionHandler(RuntimeException.class)
    public Result handleRuntime(RuntimeException e) {
        return Result.error(500, e.getMessage() == null ? "操作失败" : e.getMessage());
    }

    /**
     * 兜底未知异常：不暴露内部细节。
     */
    @ExceptionHandler(Exception.class)
    public Result handleOther(Exception e) {
        return Result.error(500, "服务器内部错误，请稍后重试");
    }
}
