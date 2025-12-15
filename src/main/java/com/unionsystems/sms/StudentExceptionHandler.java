package com.unionsystems.sms;

import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.sql.SQLIntegrityConstraintViolationException;

@ControllerAdvice
public class StudentExceptionHandler {

    @ExceptionHandler
    public ResponseEntity integrityException(SQLIntegrityConstraintViolationException exception){
        AdviceDto adviceDto = new AdviceDto();
        adviceDto.setMessage(exception.getMessage());
        adviceDto.setErrorCode(HttpStatusCode.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()));
        return ResponseEntity.ok(adviceDto);

    }


}

@Data
class AdviceDto{
    String message;
    HttpStatusCode errorCode;
}
