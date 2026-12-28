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
import com.pragma.users.domain.util.DomainMessages;
import com.pragma.users.domain.util.FieldName;
import com.pragma.users.domain.util.ResourceName;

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
    public User createEmployee(User user, Long restaurantId) {

        validatePersonalFields(user);
        validatePositiveId(restaurantId, ResourceName.RESTAURANT);
        validateRestaurantOwnership(restaurantId);
        validateUserUniqueness(user);

        User createdEmployee = registerWithRole(user, RoleName.EMPLOYEE);
        restaurantExternalPort.assignEmployee(restaurantId, createdEmployee.getId());

        return createdEmployee;
    }

    @Override
    public User createClient(User user) {

        validatePersonalFields(user);
        validateUserUniqueness(user);

        return registerWithRole(user, RoleName.CLIENT);
    }

    @Override
    public User findUserById(Long id){

        validatePositiveId(id, ResourceName.USER);

        return userPersistencePort.findById(id)
                .orElseThrow(() -> new UserNotFoundException(DomainMessages.notFoundById(ResourceName.USER, id)));
    }

    private void validateOwnerFields(User user) {

        validatePersonalFields(user);
        validateBirthDate(user.getBirthDate());
    }

    private void validatePersonalFields(User user) {

        if (user == null){

            throw new InvalidUserDataException(DomainMessages.nullData(ResourceName.USER));
        }

        validateRequiredText(user.getFirstName(), FieldName.FIRST_NAME);
        validateMaxLength(user.getFirstName(), DomainConstants.MAX_NAME_LENGTH, FieldName.FIRST_NAME);
        validateRequiredText(user.getLastName(), FieldName.LAST_NAME);
        validateMaxLength(user.getLastName(), DomainConstants.MAX_NAME_LENGTH, FieldName.LAST_NAME);
        validateDocumentNumber(user.getDocumentNumber());
        validatePhone(user.getPhone());
        validateEmail(user.getEmail());
        validatePassword(user.getPassword());
    }

    private void validatePositiveId(Long id, ResourceName resource) {

        if (id == null || id <= 0){

            throw new InvalidUserDataException(DomainMessages.invalidId(resource));
        }
    }

    private void validateRestaurantOwnership(Long restaurantId) {

        Long ownerId = restaurantExternalPort.findOwnerIdByRestaurantId(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(
                        DomainMessages.notFoundById(ResourceName.RESTAURANT, restaurantId)));

        if (!authenticatedUserPort.getAuthenticatedUserId().equals(ownerId)) {

            throw new NotRestaurantOwnerException(DomainMessages.NOT_RESTAURANT_OWNER);
        }
    }

    private User registerWithRole(User user, RoleName roleName) {

        Role role = rolePersistencePort.findByName(roleName.name())
                .orElseThrow(() -> new RoleNotFoundException(DomainMessages.roleNotFound(roleName.name())));

        user.setRole(role);
        user.setPassword(passwordEncoderPort.encode(user.getPassword()));

        return userPersistencePort.saveUser(user);
    }

    private void validateRequiredText(String value, FieldName field) {

        if (value == null || value.isBlank()){

            throw new InvalidUserDataException(DomainMessages.requiredField(field));
        }
    }

    private void validateDocumentNumber(String documentNumber) {

        validateRequiredText(documentNumber, FieldName.DOCUMENT_NUMBER);
        validateMaxLength(documentNumber, DomainConstants.MAX_DOCUMENT_LENGTH, FieldName.DOCUMENT_NUMBER);

        if (!documentNumber.matches(DomainConstants.NUMERIC_REGEX)){

            throw new InvalidUserDataException(DomainMessages.onlyDigits(FieldName.DOCUMENT_NUMBER));
        }
    }

    private void validatePhone(String phone) {

        validateRequiredText(phone, FieldName.PHONE);
        boolean isInvalidLength = phone.length() > DomainConstants.MAX_PHONE_LENGTH;
        boolean isInvalidFormat = !phone.matches(DomainConstants.PHONE_REGEX);

        if (isInvalidLength || isInvalidFormat){

            throw new InvalidUserDataException(DomainMessages.invalidPhone(DomainConstants.MAX_PHONE_LENGTH));
        }
    }

    private void validateBirthDate(LocalDate birthDate) {

        if (birthDate == null){

            throw new InvalidUserDataException(DomainMessages.requiredField(FieldName.BIRTH_DATE));
        }

        LocalDate currentDate = LocalDate.now(ZoneId.of(DomainConstants.TIME_ZONE_ID));

        if (birthDate.isAfter(currentDate)) {

            throw new InvalidUserDataException(DomainMessages.BIRTH_DATE_IN_FUTURE);
        }

        int age = Period.between(birthDate, currentDate).getYears();

        if (age < DomainConstants.LEGAL_AGE_YEARS){

            throw new UnderageUserException(DomainMessages.underage(DomainConstants.LEGAL_AGE_YEARS));
        }
    }

    private void validateEmail(String email) {

        validateRequiredText(email, FieldName.EMAIL);
        validateMaxLength(email, DomainConstants.MAX_EMAIL_LENGTH, FieldName.EMAIL);

        if (!email.matches(DomainConstants.EMAIL_REGEX)) {

            throw new InvalidUserDataException(DomainMessages.EMAIL_INVALID_FORMAT);
        }
    }

    private void validatePassword(String password){

        validateRequiredText(password, FieldName.PASSWORD);
        validateMaxLength(password, DomainConstants.MAX_PASSWORD_LENGTH, FieldName.PASSWORD);

        if (!password.matches(DomainConstants.PASSWORD_REGEX)){

            throw new InvalidUserDataException(DomainMessages.PASSWORD_INVALID_CHARACTERS);
        }
    }

    private void validateUserUniqueness(User user) {

        if (userPersistencePort.existsByEmail(user.getEmail())) {

            throw new UserAlreadyExistsException(DomainMessages.EMAIL_ALREADY_EXISTS);
        }

        if (userPersistencePort.existsByDocumentNumber(user.getDocumentNumber())) {

            throw new UserAlreadyExistsException(DomainMessages.DOCUMENT_NUMBER_ALREADY_EXISTS);
        }
    }

    private void validateMaxLength(String value, int maxLength, FieldName field){

        if (value.length() > maxLength){

            throw new InvalidUserDataException(DomainMessages.maxLengthExceeded(field, maxLength));
        }
    }
}