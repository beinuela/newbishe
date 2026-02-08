package com.bishe.emergency.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.stream.Collectors;

/**
 * 鍏ㄥ眬寮傚父澶勭悊鍣?
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final ObjectMapper objectMapper;

    /**
     * 涓氬姟寮傚父
     */
    @ExceptionHandler(BizException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleBizException(BizException e) {
        log.warn("涓氬姟寮傚父: code={}, message={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 鍙傛暟鏍￠獙寮傚父
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleValidException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("鍙傛暟鏍￠獙澶辫触: {}", message);
        return Result.error(ErrorCode.BIZ_4004, message);
    }

    /**
     * 缁戝畾寮傚父
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleBindException(BindException e) {
        String message = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("鍙傛暟缁戝畾澶辫触: {}", message);
        return Result.error(ErrorCode.BIZ_4004, message);
    }

    /**
     * 璁よ瘉寮傚父
     */
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<?> handleAuthenticationException(AuthenticationException e) {
        log.warn("璁よ瘉澶辫触: {}", e.getMessage());
        return Result.error(ErrorCode.AUTH_401);
    }

    /**
     * 鏉冮檺寮傚父
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<?> handleAccessDeniedException(AccessDeniedException e) {
        log.warn("鏉冮檺涓嶈冻: {}", e.getMessage());
        return Result.error(ErrorCode.AUTH_403);
    }

    /**
     * 鍏朵粬寮傚父
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> handleException(Exception e) {
        log.error("绯荤粺寮傚父", e);
        return Result.error(ErrorCode.SYS_500, "绯荤粺绻佸繖锛岃绋嶅悗閲嶈瘯");
    }

    /**
     * 鍐欏叆JSON鍝嶅簲锛堜緵Security浣跨敤锛?
     */
    public static void writeJsonResponse(HttpServletResponse response, int status, Result<?> result)
            throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        ObjectMapper mapper = new ObjectMapper();
        mapper.findAndRegisterModules();
        response.getWriter().write(mapper.writeValueAsString(result));
    }
}
