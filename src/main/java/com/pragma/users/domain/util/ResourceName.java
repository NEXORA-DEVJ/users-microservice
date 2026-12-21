package com.pragma.users.domain.util;

public enum ResourceName {

    USER("User"),
    RESTAURANT("Restaurant");

    private final String label;

    ResourceName(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}