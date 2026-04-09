package iwo.wintech.pawatask.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class PawaTaskException extends RuntimeException {
    private final HttpStatus status;
    private final String errorCode;

    protected PawaTaskException(final String message, final HttpStatus status, final String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }
}
