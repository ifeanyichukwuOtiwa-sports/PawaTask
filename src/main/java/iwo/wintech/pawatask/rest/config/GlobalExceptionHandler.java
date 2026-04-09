package iwo.wintech.pawatask.rest.config;

import iwo.wintech.pawatask.exception.ApiError;
import iwo.wintech.pawatask.exception.PawaTaskException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PawaTaskException.class)
    public ResponseEntity<ApiError> handlePawaTaskException(final PawaTaskException ex, final HttpServletRequest request) {
        final String traceId = getTraceId();
        log.error("[{}] Business Error: {} - Status: {}", traceId, ex.getMessage(), ex.getStatus());

        return new ResponseEntity<>(ApiError.builder()
                .traceId(traceId)
                .timestamp(LocalDateTime.now())
                .status(ex.getStatus().value())
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .build(), ex.getStatus());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(final Exception ex, final HttpServletRequest request) {
        final String traceId = getTraceId();
        log.error("[{}] Unexpected Internal Error at {}: ", traceId, request.getRequestURI(), ex);

        return ResponseEntity.internalServerError()
                .body(ApiError.builder()
                        .traceId(traceId)
                        .timestamp(LocalDateTime.now())
                        .status(500)
                        .errorCode("INTERNAL_SERVER_ERROR")
                        .message("An unexpected error occurred. Please contact support with Trace ID: " + traceId)
                        .path(request.getRequestURI())
                        .build()
                );
    }

    private String getTraceId() {
        String traceId = MDC.get("traceId");

        if (traceId == null) {
            traceId = UUID.randomUUID().toString();
        }
        return traceId;
    }
}
