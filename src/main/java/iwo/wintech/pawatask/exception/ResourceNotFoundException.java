package iwo.wintech.pawatask.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends PawaTaskException {
    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }
}
