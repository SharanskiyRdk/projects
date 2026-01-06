package client;

import java.io.Serializable;

public enum Role implements Serializable {
    ARTIST("Художник"),
    JUDGE("Оценщик");

    private final String displayName;

    private static final long serialVersionUID = 1L;

    Role(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}