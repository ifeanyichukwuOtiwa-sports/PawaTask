package iwo.wintech.pawatask.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends PawaTaskException {
    public ForbiddenException(String message) {
        super(message, HttpStatus.FORBIDDEN, "FORBIDDEN");
    }
}
