package com.pragma.users.domain.model;

public enum RoleName {

    ADMIN("Platform administrator"),
    OWNER("Restaurant owner"),
    EMPLOYEE("Restaurant employee"),
    CLIENT("Food court client");

    private final String description;

    RoleName(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}