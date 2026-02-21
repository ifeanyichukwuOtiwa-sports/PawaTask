package iwo.wintech.pawatask.entity;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum Priority {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    CRITICAL(4);

    private final int priorityValue;

    public int priorityValue() {
        return priorityValue;
    }
}
