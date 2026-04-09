package iwo.wintech.pawatask.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends PawaTaskException {
    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
    }
}
