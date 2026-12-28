package com.pragma.users.domain.usecase;

import com.pragma.users.domain.exception.ExternalServiceException;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserUseCaseTest {

    private static final ZoneId BOGOTA_ZONE = ZoneId.of(DomainConstants.TIME_ZONE_ID);
    private static final String RAW_PASSWORD = "SecurePassword123";
    private static final String ENCODED_PASSWORD = "$2a$10$encodedBcryptPasswordHash";
    private static final Long RESTAURANT_ID = 3L;
    private static final Long OWNER_ID = 8L;
    private static final Long OTHER_USER_ID = 99L;
    private static final Long EMPLOYEE_ID = 15L;


    @Mock
    private IUserPersistencePort userPersistencePort;

    @Mock
    private IRolePersistencePort rolePersistencePort;

    @Mock
    private IPasswordEncoderPort passwordEncoderPort;

    @Mock
    private IRestaurantExternalPort restaurantExternalPort;

    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

    @InjectMocks
    private UserUseCase userUseCase;

    private User validUser;
    private Role ownerRole;

    @BeforeEach
    void setUp(){

        ownerRole = new Role(2L, RoleName.OWNER.name(), "Restaurant owner");

        validUser = new User();
        validUser.setFirstName("Jann");
        validUser.setLastName("Ortiz");
        validUser.setDocumentNumber("1094045411");
        validUser.setPhone("+573118864781");
        validUser.setBirthDate(LocalDate.now(BOGOTA_ZONE).minusYears(22));
        validUser.setEmail("jannpierre00@gmail.com");
        validUser.setPassword(RAW_PASSWORD);
    }

    @Test
    void shouldCreateOwnerSuccessfullyWhenDataIsValid() {

        when(userPersistencePort.existsByEmail(validUser.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(validUser.getDocumentNumber())).thenReturn(false);
        when(rolePersistencePort.findByName(RoleName.OWNER.name())).thenReturn(Optional.of(ownerRole));
        when(passwordEncoderPort.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(userPersistencePort.saveUser(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User createdOwner = userUseCase.createOwner(validUser);

        assertNotNull(createdOwner);
        assertEquals(RoleName.OWNER.name(), createdOwner.getRole().getName());
        assertEquals(ENCODED_PASSWORD, createdOwner.getPassword());
        verify(passwordEncoderPort, times(1)).encode(RAW_PASSWORD);
        verify(userPersistencePort, times(1)).saveUser(validUser);
    }

    @Test
    void shouldCreateOwnerSuccessfullyWhenOwnerTurnsEighteenToday(){

        validUser.setBirthDate(LocalDate.now(BOGOTA_ZONE).minusYears(DomainConstants.LEGAL_AGE_YEARS));
        when(userPersistencePort.existsByEmail(validUser.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(validUser.getDocumentNumber())).thenReturn(false);
        when(rolePersistencePort.findByName(RoleName.OWNER.name())).thenReturn(Optional.of(ownerRole));
        when(passwordEncoderPort.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(userPersistencePort.saveUser(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User createdOwner = userUseCase.createOwner(validUser);

        assertNotNull(createdOwner);
        verify(userPersistencePort, times(1)).saveUser(validUser);
    }

    @ParameterizedTest
    @ValueSource(strings = {"+573005698325", "3005698325", "1234567890123"})
    void shouldCreateOwnerSuccessfullyWhenPhoneFormatIsValid(String validPhone){

        validUser.setPhone(validPhone);
        when(userPersistencePort.existsByEmail(validUser.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(validUser.getDocumentNumber())).thenReturn(false);
        when(rolePersistencePort.findByName(RoleName.OWNER.name())).thenReturn(Optional.of(ownerRole));
        when(passwordEncoderPort.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(userPersistencePort.saveUser(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User createdOwner = userUseCase.createOwner(validUser);

        assertEquals(validPhone, createdOwner.getPhone());
        verify(userPersistencePort, times(1)).saveUser(validUser);
    }

    @Test
    void shouldThrowInvalidUserDataExceptionWhenUserIsNull() {
        assertThrows(InvalidUserDataException.class, () -> userUseCase.createOwner(null));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldThrowInvalidUserDataExceptionWhenFirstNameIsBlank(String invalidFirstName) {
        validUser.setFirstName(invalidFirstName);

        assertThrows(InvalidUserDataException.class, () -> userUseCase.createOwner(validUser));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldThrowInvalidUserDataExceptionWhenLastNameIsBlank(String invalidLastName) {
        validUser.setLastName(invalidLastName);

        assertThrows(InvalidUserDataException.class, () -> userUseCase.createOwner(validUser));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldThrowInvalidUserDataExceptionWhenPasswordIsBlank(String invalidPassword) {
        validUser.setPassword(invalidPassword);

        assertThrows(InvalidUserDataException.class, () -> userUseCase.createOwner(validUser));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "12345abc", "123.45", "-102030", "+102030"})
    void shouldThrowInvalidUserDataExceptionWhenDocumentNumberIsInvalid(String invalidDocument) {
        validUser.setDocumentNumber(invalidDocument);

        assertThrows(InvalidUserDataException.class, () -> userUseCase.createOwner(validUser));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "+", "+5730056983251", "12345678901234", "300-569-8325", "57+3005698325", "300abc1234"})
    void shouldThrowInvalidUserDataExceptionWhenPhoneIsInvalid(String invalidPhone) {
        validUser.setPhone(invalidPhone);

        assertThrows(InvalidUserDataException.class, () -> userUseCase.createOwner(validUser));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @Test
    void shouldThrowInvalidUserDataExceptionWhenBirthDateIsNull() {
        validUser.setBirthDate(null);

        assertThrows(InvalidUserDataException.class, () -> userUseCase.createOwner(validUser));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @Test
    void shouldThrowInvalidUserDataExceptionWhenBirthDateIsInTheFuture() {
        validUser.setBirthDate(LocalDate.now(BOGOTA_ZONE).plusDays(1));

        assertThrows(InvalidUserDataException.class, () -> userUseCase.createOwner(validUser));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @Test
    void shouldThrowUnderageUserExceptionWhenOwnerIsUnderEighteen() {
        validUser.setBirthDate(LocalDate.now(BOGOTA_ZONE).minusYears(DomainConstants.LEGAL_AGE_YEARS).plusDays(1));

        assertThrows(UnderageUserException.class, () -> userUseCase.createOwner(validUser));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "invalid-email", "user@", "@domain.com", "user@domain", "user@domain.c", "user name@domain.com"})
    void shouldThrowInvalidUserDataExceptionWhenEmailIsInvalid(String invalidEmail) {
        validUser.setEmail(invalidEmail);

        assertThrows(InvalidUserDataException.class, () -> userUseCase.createOwner(validUser));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @Test
    void shouldThrowUserAlreadyExistsExceptionWhenEmailExists() {
        when(userPersistencePort.existsByEmail(validUser.getEmail())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> userUseCase.createOwner(validUser));
        verify(userPersistencePort, never()).existsByDocumentNumber(any());
        verify(userPersistencePort, never()).saveUser(any());
    }

    @Test
    void shouldThrowUserAlreadyExistsExceptionWhenDocumentNumberExists() {
        when(userPersistencePort.existsByEmail(validUser.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(validUser.getDocumentNumber())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> userUseCase.createOwner(validUser));
        verify(userPersistencePort, never()).saveUser(any());
    }

    @Test
    void shouldThrowRoleNotFoundExceptionWhenOwnerRoleDoesNotExist() {
        when(userPersistencePort.existsByEmail(validUser.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(validUser.getDocumentNumber())).thenReturn(false);
        when(rolePersistencePort.findByName(RoleName.OWNER.name())).thenReturn(Optional.empty());

        assertThrows(RoleNotFoundException.class, () -> userUseCase.createOwner(validUser));
        verify(passwordEncoderPort, never()).encode(any());
        verify(userPersistencePort, never()).saveUser(any());
    }

    @Test
    void shouldFindUserWhenUserExist(){

        validUser.setId(1L);
        validUser.setRole(ownerRole);

        when(userPersistencePort.findById(1L)).thenReturn(Optional.of(validUser));

        User foundUser = userUseCase.findUserById(1L);

        assertNotNull(foundUser);
        assertEquals(1L, foundUser.getId());
        assertEquals(RoleName.OWNER.name(), foundUser.getRole().getName());
        verify(userPersistencePort, times(1)).findById(1L);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void shouldThrowInvalidUserDataExceptionWhenUserIdIsNullOrNonPositive(Long invalidId){

        assertThrows(InvalidUserDataException.class, () -> userUseCase.findUserById(invalidId));
        verifyNoInteractions(userPersistencePort);
    }

    @Test
    void shouldThrowUserNotFoundExceptionWhenUserIdDoesNotExist(){

        when(userPersistencePort.findById(99L)).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userUseCase.findUserById(99L)
        );

        assertEquals("User with id 99 was not found", exception.getMessage());
        verify(userPersistencePort, times(1)).findById(99L);
    }

    @Test
    void shouldThrowInvalidUserDataExceptionWhenFirstNameExceedsMaxLength() {
        validUser.setFirstName("a".repeat(DomainConstants.MAX_NAME_LENGTH + 1));

        InvalidUserDataException exception = assertThrows(
                InvalidUserDataException.class,
                () -> userUseCase.createOwner(validUser)
        );

        assertEquals("First name must have at most 100 characters", exception.getMessage());
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @Test
    void shouldThrowInvalidUserDataExceptionWhenDocumentExceedsMaxLength() {
        validUser.setDocumentNumber("1".repeat(DomainConstants.MAX_DOCUMENT_LENGTH + 1));

        assertThrows(InvalidUserDataException.class, () -> userUseCase.createOwner(validUser));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @Test
    void shouldThrowInvalidUserDataExceptionWhenPasswordExceedsMaxLength() {
        validUser.setPassword("a".repeat(DomainConstants.MAX_PASSWORD_LENGTH + 1));

        InvalidUserDataException exception = assertThrows(
                InvalidUserDataException.class,
                () -> userUseCase.createOwner(validUser)
        );

        assertEquals("Password must have at most 64 characters", exception.getMessage());
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @Test
    void shouldCreateOwnerWhenPasswordHasExactlyMaxLength() {
        validUser.setPassword("a".repeat(DomainConstants.MAX_PASSWORD_LENGTH));
        when(rolePersistencePort.findByName(RoleName.OWNER.name())).thenReturn(Optional.of(ownerRole));
        when(userPersistencePort.saveUser(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User createdOwner = userUseCase.createOwner(validUser);

        assertNotNull(createdOwner);
        verify(passwordEncoderPort, times(1)).encode("a".repeat(DomainConstants.MAX_PASSWORD_LENGTH));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Contraseña123", "Clave\u00e1123", "Pass\uD83D\uDE00word", "Tab\tPassword"})
    void shouldThrowInvalidUserDataExceptionWhenPasswordHasNotAllowedCharacters(String invalidPassword) {
        validUser.setPassword(invalidPassword);

        InvalidUserDataException exception = assertThrows(
                InvalidUserDataException.class,
                () -> userUseCase.createOwner(validUser)
        );

        assertEquals("Password can only contain letters without accents, numbers and standard symbols",
                exception.getMessage());
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @Test
    void shouldCreateEmployeeAndAssignItToTheRestaurantWhenOwnerOwnsIt() {

        User employee = buildEmployee();
        Role employeeRole = new Role(3L, RoleName.EMPLOYEE.name(), "Restaurant employee");
        when(restaurantExternalPort.findOwnerIdByRestaurantId(RESTAURANT_ID)).thenReturn(Optional.of(OWNER_ID));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OWNER_ID);
        when(rolePersistencePort.findByName(RoleName.EMPLOYEE.name())).thenReturn(Optional.of(employeeRole));
        when(passwordEncoderPort.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(userPersistencePort.saveUser(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(EMPLOYEE_ID);
            return savedUser;
        });

        User createdEmployee = userUseCase.createEmployee(employee, RESTAURANT_ID);

        assertEquals(RoleName.EMPLOYEE.name(), createdEmployee.getRole().getName());
        assertEquals(ENCODED_PASSWORD, createdEmployee.getPassword());
        InOrder inOrder = inOrder(userPersistencePort, restaurantExternalPort);
        inOrder.verify(userPersistencePort).saveUser(employee);
        inOrder.verify(restaurantExternalPort).assignEmployee(RESTAURANT_ID, EMPLOYEE_ID);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void shouldRejectEmployeeWhenRestaurantIdIsNotPositive(Long invalidRestaurantId) {

        User employee = buildEmployee();

        InvalidUserDataException exception = assertThrows(InvalidUserDataException.class,
                () -> userUseCase.createEmployee(employee, invalidRestaurantId));

        assertEquals("Restaurant id must be a positive number", exception.getMessage());
        verifyNoInteractions(restaurantExternalPort, userPersistencePort);
    }

    @Test
    void shouldRejectEmployeeWhenRestaurantDoesNotExist() {

        User employee = buildEmployee();
        when(restaurantExternalPort.findOwnerIdByRestaurantId(RESTAURANT_ID)).thenReturn(Optional.empty());

        RestaurantNotFoundException exception = assertThrows(RestaurantNotFoundException.class,
                () -> userUseCase.createEmployee(employee, RESTAURANT_ID));

        assertEquals("Restaurant with id 3 was not found", exception.getMessage());
        verify(userPersistencePort, never()).saveUser(any(User.class));
        verify(restaurantExternalPort, never()).assignEmployee(any(Long.class), any(Long.class));
    }

    @Test
    void shouldRejectEmployeeWhenAuthenticatedUserDoesNotOwnTheRestaurant() {

        User employee = buildEmployee();
        when(restaurantExternalPort.findOwnerIdByRestaurantId(RESTAURANT_ID)).thenReturn(Optional.of(OWNER_ID));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OTHER_USER_ID);

        NotRestaurantOwnerException exception = assertThrows(NotRestaurantOwnerException.class,
                () -> userUseCase.createEmployee(employee, RESTAURANT_ID));

        assertEquals(DomainMessages.NOT_RESTAURANT_OWNER, exception.getMessage());
        verifyNoInteractions(userPersistencePort);
    }

    @Test
    void shouldNotSaveEmployeeWhenFoodCourtServiceFails() {

        User employee = buildEmployee();
        when(restaurantExternalPort.findOwnerIdByRestaurantId(RESTAURANT_ID))
                .thenThrow(new ExternalServiceException("Error communicating with food court service"));

        assertThrows(ExternalServiceException.class, () -> userUseCase.createEmployee(employee, RESTAURANT_ID));
        verifyNoInteractions(userPersistencePort);
    }

    @Test
    void shouldPropagateFailureWhenEmployeeCannotBeAssignedToTheRestaurant() {

        User employee = buildEmployee();
        Role employeeRole = new Role(3L, RoleName.EMPLOYEE.name(), "Restaurant employee");
        when(restaurantExternalPort.findOwnerIdByRestaurantId(RESTAURANT_ID)).thenReturn(Optional.of(OWNER_ID));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OWNER_ID);
        when(rolePersistencePort.findByName(RoleName.EMPLOYEE.name())).thenReturn(Optional.of(employeeRole));
        when(passwordEncoderPort.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(userPersistencePort.saveUser(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(EMPLOYEE_ID);
            return savedUser;
        });
        doThrow(new ExternalServiceException("Error communicating with food court service"))
                .when(restaurantExternalPort).assignEmployee(RESTAURANT_ID, EMPLOYEE_ID);

        assertThrows(ExternalServiceException.class, () -> userUseCase.createEmployee(employee, RESTAURANT_ID));
    }

    @Test
    void shouldRejectEmployeeWhenEmailAlreadyExists() {

        User employee = buildEmployee();
        when(restaurantExternalPort.findOwnerIdByRestaurantId(RESTAURANT_ID)).thenReturn(Optional.of(OWNER_ID));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OWNER_ID);
        when(userPersistencePort.existsByEmail(employee.getEmail())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> userUseCase.createEmployee(employee, RESTAURANT_ID));
        verify(userPersistencePort, never()).saveUser(any(User.class));
        verify(restaurantExternalPort, never()).assignEmployee(any(Long.class), any(Long.class));
    }

    @Test
    void shouldCreateClientWithClientRoleAndEncodedPassword() {

        User client = buildClient();
        Role clientRole = new Role(4L, RoleName.CLIENT.name(), "Food court client");
        when(userPersistencePort.existsByEmail(client.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(client.getDocumentNumber())).thenReturn(false);
        when(rolePersistencePort.findByName(RoleName.CLIENT.name())).thenReturn(Optional.of(clientRole));
        when(passwordEncoderPort.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(userPersistencePort.saveUser(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User createdClient = userUseCase.createClient(client);

        assertEquals(RoleName.CLIENT.name(), createdClient.getRole().getName());
        assertEquals(ENCODED_PASSWORD, createdClient.getPassword());
        verify(userPersistencePort, times(1)).saveUser(client);
        verifyNoInteractions(restaurantExternalPort, authenticatedUserPort);
    }

    @Test
    void shouldThrowInvalidUserDataExceptionWhenClientIsNull() {

        InvalidUserDataException exception = assertThrows(InvalidUserDataException.class,
                () -> userUseCase.createClient(null));

        assertEquals("User data must not be null", exception.getMessage());
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @ParameterizedTest
    @ValueSource(strings = {"correo-sin-arroba", "cliente@", "@dominio.com"})
    void shouldRejectClientWhenEmailFormatIsInvalid(String invalidEmail) {

        User client = buildClient();
        client.setEmail(invalidEmail);

        assertThrows(InvalidUserDataException.class, () -> userUseCase.createClient(client));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @ParameterizedTest
    @ValueSource(strings = {"30011122334455", "+5730011122334", "300-111-2233"})
    void shouldRejectClientWhenPhoneIsInvalid(String invalidPhone) {

        User client = buildClient();
        client.setPhone(invalidPhone);

        assertThrows(InvalidUserDataException.class, () -> userUseCase.createClient(client));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @ParameterizedTest
    @ValueSource(strings = {"10940A5411", "1094.045.411", "-1094045411"})
    void shouldRejectClientWhenDocumentNumberIsNotNumeric(String invalidDocument) {

        User client = buildClient();
        client.setDocumentNumber(invalidDocument);

        assertThrows(InvalidUserDataException.class, () -> userUseCase.createClient(client));
        verifyNoInteractions(userPersistencePort, rolePersistencePort, passwordEncoderPort);
    }

    @Test
    void shouldRejectClientWhenEmailAlreadyExists() {

        User client = buildClient();
        when(userPersistencePort.existsByEmail(client.getEmail())).thenReturn(true);

        UserAlreadyExistsException exception = assertThrows(UserAlreadyExistsException.class,
                () -> userUseCase.createClient(client));

        assertEquals(DomainMessages.EMAIL_ALREADY_EXISTS, exception.getMessage());
        verify(userPersistencePort, never()).saveUser(any(User.class));
    }

    @Test
    void shouldRejectClientWhenDocumentNumberAlreadyExists() {

        User client = buildClient();
        when(userPersistencePort.existsByEmail(client.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(client.getDocumentNumber())).thenReturn(true);

        UserAlreadyExistsException exception = assertThrows(UserAlreadyExistsException.class,
                () -> userUseCase.createClient(client));

        assertEquals(DomainMessages.DOCUMENT_NUMBER_ALREADY_EXISTS, exception.getMessage());
        verify(userPersistencePort, never()).saveUser(any(User.class));
    }

    @Test
    void shouldThrowRoleNotFoundExceptionWhenClientRoleDoesNotExist() {

        User client = buildClient();
        when(userPersistencePort.existsByEmail(client.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(client.getDocumentNumber())).thenReturn(false);
        when(rolePersistencePort.findByName(RoleName.CLIENT.name())).thenReturn(Optional.empty());

        assertThrows(RoleNotFoundException.class, () -> userUseCase.createClient(client));
        verify(userPersistencePort, never()).saveUser(any(User.class));
    }

    private User buildClient() {

        validUser.setBirthDate(null);
        return validUser;
    }

    private User buildEmployee() {

        validUser.setBirthDate(null);
        return validUser;
    }
}