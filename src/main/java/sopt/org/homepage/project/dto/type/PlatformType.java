package sopt.org.homepage.project.dto.type;

import com.fasterxml.jackson.annotation.JsonValue;

public enum PlatformType {
    ANDROID("Android"),
    IOS("iOS");

    private final String value;

    PlatformType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
