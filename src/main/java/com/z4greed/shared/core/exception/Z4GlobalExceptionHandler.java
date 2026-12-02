package com.z4greed.shared.core.exception;

import com.z4greed.shared.core.dto.ResponseDto;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Convierte las excepciones comunes en respuestas ResponseDto.
// Tiene la menor prioridad: si un servicio define su propio @RestControllerAdvice para un caso, el del servicio gana.
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class Z4GlobalExceptionHandler {
    private static final String INVALID_VALUE = "Invalid value";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseDto<Map<String, String>>> handleValidationException(MethodArgumentNotValidException exception) {
        Map<String, String> mapValidationErrors = new LinkedHashMap<>();
        List<FieldError> listFieldErrors = exception.getBindingResult().getFieldErrors();
        listFieldErrors.forEach(fieldError -> {
            String field = fieldError.getField();
            String defaultMessage = fieldError.getDefaultMessage();
            String message = Objects.requireNonNullElse(defaultMessage, INVALID_VALUE);
            mapValidationErrors.putIfAbsent(field, message);
        });

        String validationMessage = CoreErrorCode.VALIDATION_ERROR.getMessage();
        return toResponse(CoreErrorCode.VALIDATION_ERROR, validationMessage, mapValidationErrors);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ResponseDto<Void>> handleBusinessException(BusinessException exception) {
        ErrorCode errorCode = exception.getErrorCode();
        String message = exception.getMessage();
        return toResponse(errorCode, message, null);
    }

    private static <T> ResponseEntity<ResponseDto<T>> toResponse(ErrorCode errorCode, String message, T data) {
        HttpStatus httpStatus = errorCode.getHttpStatus();
        ResponseDto<T> responseDto = ResponseDto.<T>builder()
                .code(errorCode.name())
                .statusCode(httpStatus.value())
                .message(message)
                .data(data)
                .build();
        return ResponseEntity.status(httpStatus).body(responseDto);
    }
}
