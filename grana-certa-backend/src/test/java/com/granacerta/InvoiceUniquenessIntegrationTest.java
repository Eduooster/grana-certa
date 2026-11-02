package com.granacerta;

import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;
import com.granacerta.modules.invoice.infra.persistence.entity.InvoiceEntity;
import com.granacerta.modules.invoice.infra.persistence.repository.JpaInvoiceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class InvoiceUniquenessIntegrationTest {

    @Autowired
    private JpaInvoiceRepository invoiceRepository;

    @Test
    void databaseRejectsDuplicateManualCycleForSameAccount() {
        UUID accountId = UUID.randomUUID();
        LocalDate opening = LocalDate.of(2026, 9, 26);
        LocalDate closing = LocalDate.of(2026, 10, 25);
        invoiceRepository.saveAndFlush(invoice(accountId, opening, closing));

        DataIntegrityViolationException exception = assertThrows(DataIntegrityViolationException.class,
                () -> invoiceRepository.saveAndFlush(invoice(accountId, opening, closing)));
        // H2 may append an index suffix to the declared constraint name.
        assertTrue(exception.getMostSpecificCause().getMessage().toLowerCase(Locale.ROOT)
                .contains("uk_invoice_account_cycle"));
    }

    @Test
    void sameCycleDatesAreAllowedForDifferentAccounts() {
        LocalDate opening = LocalDate.of(2026, 9, 26);
        LocalDate closing = LocalDate.of(2026, 10, 25);

        assertDoesNotThrow(() -> invoiceRepository.saveAndFlush(invoice(UUID.randomUUID(), opening, closing)));
        assertDoesNotThrow(() -> invoiceRepository.saveAndFlush(invoice(UUID.randomUUID(), opening, closing)));
    }

    @Test
    void importedInvoicesWithoutPeriodCanCoexist() {
        UUID accountId = UUID.randomUUID();

        assertDoesNotThrow(() -> invoiceRepository.saveAndFlush(invoice(accountId, null, null)));
        assertDoesNotThrow(() -> invoiceRepository.saveAndFlush(invoice(accountId, null, null)));
    }

    @Test
    void sameAccountCanHaveDifferentCycles() {
        UUID accountId = UUID.randomUUID();
        InvoiceEntity first = invoiceRepository.saveAndFlush(invoice(accountId,
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25)));
        InvoiceEntity second = invoiceRepository.saveAndFlush(invoice(accountId,
                LocalDate.of(2026, 10, 26), LocalDate.of(2026, 11, 25)));

        assertNotEquals(first.getId(), second.getId());
        assertEquals(first.getId(), invoiceRepository.findByAccountIdAndOpeningDateAndClosingDate(
                accountId, first.getOpeningDate(), first.getClosingDate()).orElseThrow().getId());
        assertEquals(second.getId(), invoiceRepository.findByAccountIdAndOpeningDateAndClosingDate(
                accountId, second.getOpeningDate(), second.getClosingDate()).orElseThrow().getId());
    }

    private InvoiceEntity invoice(UUID accountId, LocalDate opening, LocalDate closing) {
        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setAccountId(accountId);
        invoice.setReferenceMonth(YearMonth.of(2026, 10));
        invoice.setOpeningDate(opening);
        invoice.setClosingDate(closing);
        invoice.setDueDate(closing == null ? LocalDate.of(2026, 11, 5) : closing.plusDays(11));
        invoice.setTotalAmount(BigDecimal.ZERO);
        invoice.setStatus(InvoiceStatus.OPEN);
        return invoice;
    }
}
