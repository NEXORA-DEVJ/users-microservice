package com.pragma.users.domain.usecase;

import com.pragma.users.domain.api.IUserServicePort;
import com.pragma.users.domain.exception.InvalidUserDataException;
import com.pragma.users.domain.exception.NotRestaurantOwnerException;
import com.pragma.users.domain.exception.RestaurantNotFoundException;
import com.pragma.users.domain.exception.RoleNotFoundException;
import com.pragma.users.domain.exception.UnderageUserException;
import com.pragma.users.domain.exception.UserAlreadyExistsException;
import com.pragma.users.domain.exception.UserNotFoundException;
import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.model.RoleName;
import com.pragma.users.domain.model.User;
import com.pragma.users.domain.spi.IAuthenticatedUserPort;
import com.pragma.users.domain.spi.IPasswordEncoderPort;
import com.pragma.users.domain.spi.IRestaurantExternalPort;
import com.pragma.users.domain.spi.IRolePersistencePort;
import com.pragma.users.domain.spi.IUserPersistencePort;
import com.pragma.users.domain.util.DomainConstants;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;

public class UserUseCase implements IUserServicePort {

    private final IUserPersistencePort userPersistencePort;
    private final IRolePersistencePort rolePersistencePort;
    private final IPasswordEncoderPort passwordEncoderPort;
    private final IRestaurantExternalPort restaurantExternalPort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public UserUseCase(IUserPersistencePort userPersistencePort,
                       IRolePersistencePort rolePersistencePort,
                       IPasswordEncoderPort passwordEncoderPort,
                       IRestaurantExternalPort restaurantExternalPort,
                       IAuthenticatedUserPort authenticatedUserPort
    ) {
        this.userPersistencePort = userPersistencePort;
        this.rolePersistencePort = rolePersistencePort;
        this.passwordEncoderPort = passwordEncoderPort;
        this.restaurantExternalPort = restaurantExternalPort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public User createOwner(User user) {

        validateOwnerFields(user);
        validateUserUniqueness(user);

        return registerWithRole(user, RoleName.OWNER);
    }

    @Override
    public User createEmployee(User user) {

        validateEmployeeFields(user);
        validateRestaurantOwnership(user.getRestaurantId());
        validateUserUniqueness(user);

        return registerWithRole(user, RoleName.EMPLOYEE);
    }

    @Override
    public User findUserById(Long id){

        if (id == null || id <= 0){

            throw new InvalidUserDataException("User id must be a positive number");
        }

        return userPersistencePort.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with id " + id + " was not found"));
    }

    private void validateOwnerFields(User user) {

        validatePersonalFields(user);
        validateBirthDate(user.getBirthDate());
    }

    private void validateEmployeeFields(User user) {

        validatePersonalFields(user);
        validateRestaurantId(user.getRestaurantId());
    }

    private void validatePersonalFields(User user) {

        if (user == null){

            throw new InvalidUserDataException("User data must not be null");
        }

        validateRequiredText(user.getFirstName(), "First name is required");
        validateMaxLength(user.getFirstName(), DomainConstants.MAX_NAME_LENGTH, "First name");
        validateRequiredText(user.getLastName(), "Last name is required");
        validateMaxLength(user.getLastName(), DomainConstants.MAX_NAME_LENGTH, "Last name");
        validateDocumentNumber(user.getDocumentNumber());
        validatePhone(user.getPhone());
        validateEmail(user.getEmail());
        validateRequiredText(user.getPassword(), "Password is required");
        validatePassword(user.getPassword());
    }

    private void validateRestaurantId(Long restaurantId) {

        if (restaurantId == null || restaurantId <= 0){

            throw new InvalidUserDataException("Restaurant id must be a positive number");
        }
    }

    private void validateRestaurantOwnership(Long restaurantId) {

        Long ownerId = restaurantExternalPort.findOwnerIdByRestaurantId(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant with id " + restaurantId + " was not found"));

        if (!authenticatedUserPort.getAuthenticatedUserId().equals(ownerId)) {

            throw new NotRestaurantOwnerException(DomainConstants.NOT_RESTAURANT_OWNER_MESSAGE);
        }
    }

    private User registerWithRole(User user, RoleName roleName) {

        Role role = rolePersistencePort.findByName(roleName.name())
                .orElseThrow(() -> new RoleNotFoundException("Role " + roleName.name() + " was not found"));

        user.setRole(role);
        user.setPassword(passwordEncoderPort.encode(user.getPassword()));

        return userPersistencePort.saveUser(user);
    }

    private void validateRequiredText(String value, String errorMessage) {

        if (value == null || value.isBlank()){

            throw new InvalidUserDataException(errorMessage);
        }
    }

    private void validateDocumentNumber(String documentNumber) {

        validateRequiredText(documentNumber, "Document is required");
        validateMaxLength(documentNumber, DomainConstants.MAX_DOCUMENT_LENGTH, "Document");

        if (!documentNumber.matches(DomainConstants.NUMERIC_REGEX)){

            throw new InvalidUserDataException("Document number must contain only digits");
        }
    }

    private void validatePhone(String phone) {

        validateRequiredText(phone, "Phone is required");
        boolean isInvalidLength = phone.length() > DomainConstants.MAX_PHONE_LENGTH;
        boolean isInvalidFormat = !phone.matches(DomainConstants.PHONE_REGEX);

        if (isInvalidLength || isInvalidFormat){

            throw new InvalidUserDataException("Phone must have at most 13 characters, digits only and optional leading '+'");
        }
    }

    private void validateBirthDate(LocalDate birthDate) {

        if (birthDate == null){

            throw new InvalidUserDataException("Birth date is required");
        }

        LocalDate currentDate = LocalDate.now(ZoneId.of(DomainConstants.TIME_ZONE_ID));

        if (birthDate.isAfter(currentDate)) {

            throw new InvalidUserDataException("Birth date cannot be in the future");
        }

        int age = Period.between(birthDate, currentDate).getYears();

        if (age < DomainConstants.LEGAL_AGE_YEARS){

            throw new UnderageUserException("Owner must be at least 18 years old");
        }
    }

    private void validateEmail(String email) {

        validateRequiredText(email, "Email is required");
        validateMaxLength(email, DomainConstants.MAX_EMAIL_LENGTH, "Email");

        if (!email.matches(DomainConstants.EMAIL_REGEX)) {

            throw new InvalidUserDataException("Email format is invalid");
        }
    }

    private void validateUserUniqueness(User user) {

        if (userPersistencePort.existsByEmail(user.getEmail())) {

            throw new UserAlreadyExistsException("A user with this email already exists");
        }

        if (userPersistencePort.existsByDocumentNumber(user.getDocumentNumber())) {

            throw new UserAlreadyExistsException("A user with this document number already exists");
        }
    }

    private void validateMaxLength(String value, int maxLength, String fieldName){

        if (value.length() > maxLength){

            throw new InvalidUserDataException(fieldName + " must have at most " + maxLength + " characters");
        }
    }

    private void validatePassword(String password){

        validateMaxLength(password, DomainConstants.MAX_PASSWORD_LENGTH, "Password");

        if (!password.matches(DomainConstants.PASSWORD_REGEX)){

            throw new InvalidUserDataException("Password can only contain letters without accents, numbers and standard symbols");
        }
    }
}