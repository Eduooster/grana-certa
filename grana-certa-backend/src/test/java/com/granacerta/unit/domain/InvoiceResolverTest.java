package com.granacerta.unit.domain;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.application.usecase.CreateInvoiceCommand;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import com.granacerta.modules.invoice.domain.resolve.InvoiceResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceResolverTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    private InvoiceResolver resolver;

    @BeforeEach
    void setUp() {
        resolver = new InvoiceResolver(invoiceRepository);
    }

    @Test
    void resolvesInvoiceByAccountAndCalculatedCycleWhenSeveralCyclesExist() {
        UUID accountId = UUID.randomUUID();
        FinancialAccount account = creditAccount(accountId, 25, 5);
        Invoice expected = mock(Invoice.class);
        when(invoiceRepository.findByAccountIdAndPeriod(accountId,
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25)))
                .thenReturn(Optional.of(expected));

        assertSame(expected, resolver.resolve(account, LocalDate.of(2026, 10, 25)));
        verify(invoiceRepository).findByAccountIdAndPeriod(accountId,
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25));
        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void createsCycleInvoiceWhenMissingAndScopesLookupToCardAccount() {
        UUID accountId = UUID.randomUUID();
        FinancialAccount account = creditAccount(accountId, 25, 5);
        when(invoiceRepository.findByAccountIdAndPeriod(eq(accountId), any(), any()))
                .thenReturn(Optional.empty());
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Invoice invoice = resolver.resolve(account, LocalDate.of(2026, 10, 25));

        assertEquals(accountId, invoice.getAccountId());
        assertEquals(LocalDate.of(2026, 9, 26), invoice.getOpeningDate());
        assertEquals(LocalDate.of(2026, 10, 25), invoice.getClosingDate());
        assertEquals(LocalDate.of(2026, 11, 5), invoice.getDueDate());
        assertEquals(YearMonth.of(2026, 11), invoice.getReferenceMonth());
        assertEquals(0, BigDecimal.ZERO.compareTo(invoice.getTotalAmount()));
        verify(invoiceRepository).findByAccountIdAndPeriod(accountId,
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25));
        verify(invoiceRepository).save(same(invoice));
    }

    @Test
    void importedInvoiceWithoutPeriodIsNotInferred() {
        UUID accountId = UUID.randomUUID();
        FinancialAccount account = creditAccount(accountId, 25, 5);
        when(invoiceRepository.findByAccountIdAndPeriod(eq(accountId), any(), any()))
                .thenReturn(Optional.empty());
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Invoice invoice = resolver.resolve(account, LocalDate.of(2026, 10, 24));

        assertEquals(LocalDate.of(2026, 9, 26), invoice.getOpeningDate());
        assertEquals(LocalDate.of(2026, 10, 25), invoice.getClosingDate());
    }

    @Test
    void purchasesInSameCycleReuseExistingInvoice() {
        UUID accountId = UUID.randomUUID();
        FinancialAccount account = creditAccount(accountId, 25, 5);
        Invoice existing = mock(Invoice.class);
        when(invoiceRepository.findByAccountIdAndPeriod(accountId,
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25)))
                .thenReturn(Optional.of(existing));

        assertSame(existing, resolver.resolve(account, LocalDate.of(2026, 10, 24)));
        assertSame(existing, resolver.resolve(account, LocalDate.of(2026, 10, 25)));
        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void purchasesInDifferentCyclesUseDifferentKeys() {
        UUID accountId = UUID.randomUUID();
        FinancialAccount account = creditAccount(accountId, 25, 5);
        when(invoiceRepository.findByAccountIdAndPeriod(eq(accountId), any(), any()))
                .thenReturn(Optional.empty());
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Invoice october = resolver.resolve(account, LocalDate.of(2026, 10, 25));
        Invoice november = resolver.resolve(account, LocalDate.of(2026, 10, 26));

        assertEquals(LocalDate.of(2026, 10, 25), october.getClosingDate());
        assertEquals(LocalDate.of(2026, 11, 25), november.getClosingDate());
        verify(invoiceRepository).findByAccountIdAndPeriod(accountId,
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25));
        verify(invoiceRepository).findByAccountIdAndPeriod(accountId,
                LocalDate.of(2026, 10, 26), LocalDate.of(2026, 11, 25));
    }

    @ParameterizedTest
    @EnumSource(value = FinancialAccountType.class, names = "CREDIT", mode = EnumSource.Mode.EXCLUDE)
    void nonCreditAccountDoesNotQueryInvoices(FinancialAccountType type) {
        FinancialAccount account = creditAccount(UUID.randomUUID(), 25, 5);
        account.setType(type);

        assertNull(resolver.resolve(account, LocalDate.of(2026, 10, 24)));
        verifyNoInteractions(invoiceRepository);
    }

    @Test
    void createdInvoiceForAnotherAccountCannotBeReused() {
        UUID accountId = UUID.randomUUID();
        FinancialAccount account = creditAccount(accountId, 25, 5);
        when(invoiceRepository.findByAccountIdAndPeriod(eq(accountId), any(), any()))
                .thenReturn(Optional.empty());
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Invoice invoice = resolver.resolve(account, LocalDate.of(2026, 10, 24));

        assertEquals(accountId, invoice.getAccountId());
        verify(invoiceRepository).findByAccountIdAndPeriod(eq(accountId), any(), any());
    }

    @Test
    void secondCallReusesInvoiceSavedByFirstCall() {
        UUID accountId = UUID.randomUUID();
        FinancialAccount account = creditAccount(accountId, 25, 5);
        Invoice saved = Invoice.create(new CreateInvoiceCommand(
                account.getUserId(), accountId, LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5), BigDecimal.ZERO));
        saved.setId(UUID.randomUUID());
        when(invoiceRepository.findByAccountIdAndPeriod(accountId,
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25)))
                .thenReturn(Optional.empty(), Optional.of(saved));
        when(invoiceRepository.save(any(Invoice.class))).thenReturn(saved);

        assertSame(saved, resolver.resolve(account, LocalDate.of(2026, 10, 24)));
        assertSame(saved, resolver.resolve(account, LocalDate.of(2026, 10, 25)));

        verify(invoiceRepository, times(2)).findByAccountIdAndPeriod(accountId,
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25));
        verify(invoiceRepository).save(any(Invoice.class));
        verifyNoMoreInteractions(invoiceRepository);
    }

    @ParameterizedTest
    @CsvSource(value = {"null,5", "25,null", "0,5", "-1,5", "32,5",
            "25,0", "25,-1", "25,32"}, nullValues = "null")
    void creditAccountWithInvalidCycleConfigurationFailsBeforeLookup(Integer closingDay, Integer dueDay) {
        // The real setters reject out-of-range values before the resolver can inspect them.
        FinancialAccount account = mock(FinancialAccount.class);
        when(account.getType()).thenReturn(FinancialAccountType.CREDIT);
        when(account.getClosingDay()).thenReturn(closingDay);
        when(account.getDueDay()).thenReturn(dueDay);

        assertThrows(IllegalArgumentException.class,
                () -> resolver.resolve(account, LocalDate.of(2026, 10, 24)));
        verifyNoInteractions(invoiceRepository);
    }

    @Test
    void nullAccountFailsBeforeLookup() {
        assertThrows(NullPointerException.class,
                () -> resolver.resolve(null, LocalDate.of(2026, 10, 24)));
        verifyNoInteractions(invoiceRepository);
    }

    @Test
    void missingPurchaseDateFailsBeforeLookupForCreditAccount() {
        FinancialAccount account = creditAccount(UUID.randomUUID(), 25, 5);

        assertThrows(IllegalArgumentException.class, () -> resolver.resolve(account, null));
        verifyNoInteractions(invoiceRepository);
    }

    private FinancialAccount creditAccount(UUID id, Integer closingDay, Integer dueDay) {
        FinancialAccount account = new FinancialAccount();
        account.setId(id);
        account.setUserId(UUID.randomUUID());
        account.setType(FinancialAccountType.CREDIT);
        account.setClosingDay(closingDay);
        account.setDueDay(dueDay);
        return account;
    }
}
