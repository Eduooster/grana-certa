package com.granacerta.unit.recurrence;

import com.granacerta.modules.category.domain.repository.CategoryRepository;
import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.recurrence.application.usecase.cancel.CancelRecurrenceUseCase;
import com.granacerta.modules.recurrence.application.usecase.create.CreateRecurrenceCommand;
import com.granacerta.modules.recurrence.application.usecase.create.CreateRecurrenceUseCase;
import com.granacerta.modules.recurrence.domain.entity.Recurrence;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceFrequency;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceCreationMode;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceStatus;
import com.granacerta.modules.recurrence.domain.repository.RecurrenceRepository;
import com.granacerta.modules.recurrence.web.controller.RecurrenceController;
import com.granacerta.modules.recurrence.web.mapper.RecurrenceMapperImpl;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.user.domain.enums.UserRole;
import com.granacerta.security.userDetails.CustomUserDetails;
import com.granacerta.shared.web.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.bind.support.WebDataBinderFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class RecurrenceEndpointsTest {
    private final UUID owner = UUID.randomUUID();
    private final UUID accountId = UUID.randomUUID();
    private final UUID recurrenceId = UUID.randomUUID();
    private UUID authenticatedUser;
    private RecurrenceRepository repository;
    private FinancialAccountRepository accounts;
    private MockMvc mvc;
    private String validBody;

    @BeforeEach
    void setUp() {
        authenticatedUser = owner;
        repository = mock(RecurrenceRepository.class);
        accounts = mock(FinancialAccountRepository.class);
        var categories = mock(CategoryRepository.class);
        var account = FinancialAccount.createDefaultWallet(owner);
        account.setId(accountId);
        when(accounts.findByIdAndUserIdAndStatusForUpdate(accountId, owner, FinancialAccountStatus.ACTIVE))
                .thenReturn(Optional.of(account));
        when(repository.save(any())).thenAnswer(invocation -> {
            Recurrence recurrence = invocation.getArgument(0);
            if (recurrence.getId() == null) recurrence.setId(UUID.randomUUID());
            return recurrence;
        });
        mvc = MockMvcBuilders.standaloneSetup(new RecurrenceController(
                        new CreateRecurrenceUseCase(accounts, categories, repository), null,
                        new CancelRecurrenceUseCase(repository), new RecurrenceMapperImpl()))
                .setCustomArgumentResolvers(new HandlerMethodArgumentResolver() {
                    public boolean supportsParameter(MethodParameter parameter) {
                        return parameter.hasParameterAnnotation(AuthenticationPrincipal.class);
                    }
                    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer container,
                            NativeWebRequest request, WebDataBinderFactory factory) {
                        return new CustomUserDetails(authenticatedUser, "test@example.com", UserRole.USER);
                    }
                })
                .setControllerAdvice(new GlobalExceptionHandler(),
                        new GlobalExceptionHandler.RecurrenceValidationExceptionHandler())
                .build();
        validBody = "{\"accountId\":\"" + accountId + "\",\"type\":\"EXPENSE\",\"amount\":10,"
                + "\"startDate\":\"2026-11-02\",\"frequency\":\"MONTHLY\",\"interval\":1,"
                + "\"idempotencyKey\":\"" + UUID.randomUUID() + "\",\"description\":\"Recurring\"}";
    }

    private Recurrence stored(RecurrenceStatus status) {
        var recurrence = Recurrence.create(new CreateRecurrenceCommand(owner, accountId, null,
                TransactionType.EXPENSE, BigDecimal.TEN, "Recurring",
                RecurrenceFrequency.MONTHLY, 1, LocalDate.of(2026, 11, 2), null,
                UUID.randomUUID(), RecurrenceCreationMode.STANDALONE));
        recurrence.setId(recurrenceId);
        recurrence.setStatus(status);
        when(repository.findByIdAndUserId(recurrenceId, owner)).thenReturn(Optional.of(recurrence));
        return recurrence;
    }

    private void assertProblem(MvcResult result, int status, String code) throws Exception {
        var response = result.getResponse();
        String body = response.getContentAsString();
        assertEquals(status, response.getStatus(), body);
        assertTrue(response.getContentType().startsWith("application/problem+json"));
        assertTrue(body.contains("\"code\":\"" + code + "\""), body);
        assertFalse(body.contains("test@example.com"));
        assertFalse(body.contains("Exception"));
        assertFalse(body.contains("stackTrace"));
    }

    @Test
    void missingRecurrenceReturns404() throws Exception {
        assertProblem(mvc.perform(delete("/api/v1/recurrence/" + recurrenceId)).andReturn(),
                404, "RECURRENCE_NOT_FOUND");
        verify(repository).findByIdAndUserId(recurrenceId, owner);
        verify(repository, never()).save(any());
    }

    @Test
    void recurrenceOwnedByAnotherUserReturns404() throws Exception {
        var recurrence = stored(RecurrenceStatus.ACTIVE);
        authenticatedUser = UUID.randomUUID();
        assertProblem(mvc.perform(delete("/api/v1/recurrence/" + recurrenceId)).andReturn(),
                404, "RECURRENCE_NOT_FOUND");
        verify(repository).findByIdAndUserId(recurrenceId, authenticatedUser);
        assertEquals(RecurrenceStatus.ACTIVE, recurrence.getStatus());
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"INACTIVE", "COMPLETED"})
    void nonActiveRecurrenceReturns409(String status) throws Exception {
        var recurrence = stored(RecurrenceStatus.valueOf(status));
        assertProblem(mvc.perform(delete("/api/v1/recurrence/" + recurrenceId)).andReturn(),
                409, "INVALID_RECURRENCE_STATE");
        assertEquals(RecurrenceStatus.valueOf(status), recurrence.getStatus());
        verify(repository, never()).save(any());
    }

    @Test
    void activeRecurrenceIsCancelledAndRepeatedCancellationReturns409() throws Exception {
        var recurrence = stored(RecurrenceStatus.ACTIVE);
        assertEquals(204, mvc.perform(delete("/api/v1/recurrence/" + recurrenceId))
                .andReturn().getResponse().getStatus());
        assertEquals(RecurrenceStatus.INACTIVE, recurrence.getStatus());
        assertNull(recurrence.getNextOccurrence());
        assertProblem(mvc.perform(delete("/api/v1/recurrence/" + recurrenceId)).andReturn(),
                409, "INVALID_RECURRENCE_STATE");
        verify(repository, times(1)).save(recurrence);
    }

    @ParameterizedTest
    @ValueSource(strings = {"accountId", "type", "amount", "startDate", "frequency", "interval"})
    void missingRequiredFieldReturns400BeforeUseCase(String field) throws Exception {
        String body = validBody.replaceAll("\"" + field + "\":(?:\"[^\"]*\"|[^,}]+),", "");
        assertProblem(mvc.perform(post("/api/v1/recurrence").contentType("application/json")
                .content(body)).andReturn(), 400, "INVALID_RECURRENCE_REQUEST");
        verifyNoInteractions(accounts, repository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"accountId", "type", "amount", "startDate", "frequency", "interval"})
    void nullRequiredFieldReturns400BeforeUseCase(String field) throws Exception {
        String body = validBody.replaceAll("\"" + field + "\":(?:\"[^\"]*\"|[^,}]+),",
                "\"" + field + "\":null,");
        assertProblem(mvc.perform(post("/api/v1/recurrence").contentType("application/json")
                .content(body)).andReturn(), 400, "INVALID_RECURRENCE_REQUEST");
        verifyNoInteractions(accounts, repository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"uuid", "date", "enum", "number", "json", "frequency"})
    void invalidFormatReturns400(String format) throws Exception {
        String body = switch (format) {
            case "uuid" -> validBody.replace(accountId.toString(), "invalid-id");
            case "date" -> validBody.replace("2026-11-02", "not-a-date");
            case "enum" -> validBody.replace("EXPENSE", "INVALID");
            case "frequency" -> validBody.replace("MONTHLY", "INVALID");
            case "number" -> validBody.replace("\"amount\":10", "\"amount\":\"invalid\"");
            default -> "{";
        };
        assertProblem(mvc.perform(post("/api/v1/recurrence").contentType("application/json")
                .content(body)).andReturn(), 400, "INVALID_RECURRENCE_REQUEST");
        verifyNoInteractions(accounts, repository);
    }

    @Test
    void invalidPathUuidReturns400() throws Exception {
        assertProblem(mvc.perform(delete("/api/v1/recurrence/invalid-id")).andReturn(),
                400, "INVALID_RECURRENCE_REQUEST");
        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"zeroAmount", "negativeAmount", "zeroInterval", "negativeInterval", "period"})
    void semanticDomainFailuresRemain422(String scenario) throws Exception {
        String body = switch (scenario) {
            case "zeroAmount" -> validBody.replace("\"amount\":10", "\"amount\":0");
            case "negativeAmount" -> validBody.replace("\"amount\":10", "\"amount\":-1");
            case "zeroInterval" -> validBody.replace("\"interval\":1", "\"interval\":0");
            case "negativeInterval" -> validBody.replace("\"interval\":1", "\"interval\":-1");
            default -> validBody.replace("\"description\":\"Recurring\"", "\"endDate\":\"2026-11-01\"");
        };
        assertProblem(mvc.perform(post("/api/v1/recurrence").contentType("application/json")
                .content(body)).andReturn(), 422, "INVALID_RECURRENCE_CONFIGURATION");
        verify(repository, never()).save(any());
    }

    @Test
    void validRequestWithOptionalFieldsAbsentReturns201() throws Exception {
        assertEquals(201, mvc.perform(post("/api/v1/recurrence").contentType("application/json")
                .content(validBody)).andReturn().getResponse().getStatus());
        verify(repository).save(any());
    }

    @Test
    void blankDescriptionDoesNotIntroduceNewRestriction() throws Exception {
        assertEquals(201, mvc.perform(post("/api/v1/recurrence").contentType("application/json")
                .content(validBody.replace("Recurring", ""))).andReturn().getResponse().getStatus());
    }
}

