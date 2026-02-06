package com.example.scmcore.exception;
import com.example.scmcore.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ScmBusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleScmBusinessException(ScmBusinessException e) {
        log.error("ScmBusinessException: {}", e.getMessage());
        return ResponseEntity.status(e.getHttpStatus())
            .body(ApiResponse.error(e.getErrorCode(), e.getMessage()));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleException(Exception e) {
        log.error("Unhandled exception", e);
        return ResponseEntity.status(500)
            .body(ApiResponse.error("SCM-500", "Internal server error"));
    }
}
