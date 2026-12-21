package com.pragma.users.domain.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DomainMessagesTest {

    private static final Long RESOURCE_ID = 7L;

    @Test
    void shouldBuildRequiredFieldMessageWithFieldLabel() {

        assertEquals("First name is required", DomainMessages.requiredField(FieldName.FIRST_NAME));
    }

    @Test
    void shouldBuildMaxLengthMessageWithFieldLabelAndLimit() {

        assertEquals("Password must have at most 64 characters",
                DomainMessages.maxLengthExceeded(FieldName.PASSWORD, DomainConstants.MAX_PASSWORD_LENGTH));
    }

    @Test
    void shouldBuildNotFoundMessageWithResourceLabelAndId() {

        assertEquals("User with id 7 was not found", DomainMessages.notFoundById(ResourceName.USER, RESOURCE_ID));
        assertEquals("Restaurant with id 7 was not found",
                DomainMessages.notFoundById(ResourceName.RESTAURANT, RESOURCE_ID));
    }

    @Test
    void shouldBuildInvalidIdMessageWithResourceLabel() {

        assertEquals("Restaurant id must be a positive number", DomainMessages.invalidId(ResourceName.RESTAURANT));
    }

    @Test
    void shouldBuildPhoneAndUnderageMessagesWithConfiguredLimits() {

        assertEquals("Phone must have at most 13 characters, digits only and optional leading '+'",
                DomainMessages.invalidPhone(DomainConstants.MAX_PHONE_LENGTH));
        assertEquals("Owner must be at least 18 years old", DomainMessages.underage(DomainConstants.LEGAL_AGE_YEARS));
    }
}