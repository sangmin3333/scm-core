package com.example.scmcore.exception;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ScmBusinessException extends RuntimeException {
    private final String errorCode;
    private final HttpStatus httpStatus;
    
    public ScmBusinessException(String errorCode, String message, HttpStatus httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
    
    public ScmBusinessException(String errorCode, String message) {
        this(errorCode, message, HttpStatus.BAD_REQUEST);
    }
    
    public static ScmBusinessException notFound(String entity, Object id) {
        return new ScmBusinessException("SCM-404", 
            String.format("%s not found: %s", entity, id), HttpStatus.NOT_FOUND);
    }
    
    public static ScmBusinessException invalidStatus(String current, String expected) {
        return new ScmBusinessException("SCM-400",
            String.format("Invalid status. Current: %s, Expected: %s", current, expected));
    }
    
    public static ScmBusinessException validationError(String message) {
        return new ScmBusinessException("SCM-400", message);
    }
}
