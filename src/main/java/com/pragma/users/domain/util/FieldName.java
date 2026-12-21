package com.pragma.users.domain.util;

public enum FieldName {

    FIRST_NAME("First name"),
    LAST_NAME("Last name"),
    DOCUMENT_NUMBER("Document number"),
    PHONE("Phone"),
    EMAIL("Email"),
    PASSWORD("Password"),
    BIRTH_DATE("Birth date");

    private final String label;

    FieldName(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}