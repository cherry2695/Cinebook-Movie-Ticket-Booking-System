package com.cinebook.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ShowFormat {
    TWO_D("2D"),
    THREE_D("3D"),
    IMAX("IMAX");

    private final String label;

    ShowFormat(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static ShowFormat fromLabel(String value) {
        if (value == null) {
            return null;
        }
        for (ShowFormat format : values()) {
            if (format.label.equalsIgnoreCase(value) || format.name().equalsIgnoreCase(value)) {
                return format;
            }
        }
        throw new IllegalArgumentException("Unsupported show format: " + value);
    }
}
