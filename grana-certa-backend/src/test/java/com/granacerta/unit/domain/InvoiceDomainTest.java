package com.granacerta.unit.domain;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialConnection.application.gateway.ExternalInvoice;
import com.granacerta.modules.invoice.application.usecase.CreateInvoiceCommand;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceDomainTest {

    @Test
    void createsInvoiceWithValidCycleDates() {
        Invoice invoice = Invoice.create(command(
                LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5)));

        assertEquals(InvoiceStatus.OPEN, invoice.getStatus());
        assertEquals(YearMonth.of(2026, 11), invoice.getReferenceMonth());
    }

    @Test
    void accumulatesPurchaseAmountsWithoutChangingTheInitialZero() {
        Invoice invoice = Invoice.create(command(LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5), BigDecimal.ZERO));

        assertEquals(BigDecimal.ZERO, invoice.getTotalAmount());
        invoice.addPurchaseAmount(new BigDecimal("100.00"));
        invoice.addPurchaseAmount(new BigDecimal("50.25"));

        assertEquals(new BigDecimal("150.25"), invoice.getTotalAmount());
    }

    @Test
    void rejectsInvalidPurchaseAmounts() {
        Invoice invoice = Invoice.create(command(LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5), BigDecimal.ZERO));

        assertThrows(IllegalArgumentException.class, () -> invoice.addPurchaseAmount(null));
        assertThrows(IllegalArgumentException.class, () -> invoice.addPurchaseAmount(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> invoice.addPurchaseAmount(new BigDecimal("-1.00")));
        assertEquals(BigDecimal.ZERO, invoice.getTotalAmount());
    }

    @Test
    void allowsImportedInvoiceWithoutCycleDates() {
        FinancialAccount account = new FinancialAccount();
        account.setId(UUID.randomUUID());
        ExternalInvoice external = new ExternalInvoice(
                "external-1", LocalDateTime.of(2026, 11, 5, 0, 0),
                new BigDecimal("410.00"), "BRL", null, null);

        Invoice invoice = Invoice.createFromConnection(account, external);

        assertNull(invoice.getOpeningDate());
        assertNull(invoice.getClosingDate());
        assertEquals(LocalDate.of(2026, 11, 5), invoice.getDueDate());
        assertEquals(YearMonth.of(2026, 11), invoice.getReferenceMonth());
        assertEquals(InvoiceStatus.OPEN, invoice.getStatus());
    }

    @Test
    void allowsOpenClosedPaidAndOverduePaidTransitions() {
        Invoice paidBeforeDue = Invoice.create(command(LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5)));
        paidBeforeDue.transitionStatus(InvoiceStatus.CLOSED);
        paidBeforeDue.transitionStatus(InvoiceStatus.PAID);
        assertEquals(InvoiceStatus.PAID, paidBeforeDue.getStatus());

        Invoice overdue = Invoice.create(command(LocalDate.of(2020, 1, 1),
                LocalDate.of(2020, 1, 31), LocalDate.of(2020, 2, 10)));
        overdue.transitionStatus(InvoiceStatus.CLOSED);
        overdue.transitionStatus(InvoiceStatus.OVERDUE);
        overdue.transitionStatus(InvoiceStatus.PAID);
        assertEquals(InvoiceStatus.PAID, overdue.getStatus());
    }

    @Test
    void allowsRequestingTheCurrentStatusAgain() {
        Invoice invoice = Invoice.create(command(LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5)));

        assertDoesNotThrow(() -> invoice.transitionStatus(InvoiceStatus.OPEN));
        invoice.transitionStatus(InvoiceStatus.CLOSED);
        assertDoesNotThrow(() -> invoice.transitionStatus(InvoiceStatus.CLOSED));
    }

    @Test
    void rejectsInvalidLifecycleTransitions() {
        Invoice open = Invoice.create(command(LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5)));
        assertThrows(IllegalStateException.class, () -> open.transitionStatus(InvoiceStatus.PAID));
        assertThrows(IllegalStateException.class, () -> open.transitionStatus(InvoiceStatus.OVERDUE));

        Invoice closed = Invoice.create(command(LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5)));
        closed.transitionStatus(InvoiceStatus.CLOSED);
        assertThrows(IllegalStateException.class, () -> closed.transitionStatus(InvoiceStatus.OPEN));
        assertThrows(IllegalStateException.class, () -> closed.transitionStatus(InvoiceStatus.OVERDUE));

        Invoice paid = Invoice.create(command(LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5)));
        paid.transitionStatus(InvoiceStatus.CLOSED);
        paid.transitionStatus(InvoiceStatus.PAID);
        assertThrows(IllegalStateException.class, () -> paid.transitionStatus(InvoiceStatus.OPEN));
        assertThrows(IllegalStateException.class, () -> paid.transitionStatus(InvoiceStatus.CLOSED));
        assertThrows(IllegalStateException.class, () -> paid.transitionStatus(InvoiceStatus.OVERDUE));

        assertThrows(IllegalArgumentException.class, () -> open.transitionStatus(null));
    }

    @Test
    void overdueTransitionRequiresTheDueDateToHavePassed() {
        Invoice invoice = Invoice.create(command(LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5)));
        invoice.transitionStatus(InvoiceStatus.CLOSED);

        assertThrows(IllegalStateException.class, () -> invoice.transitionStatus(InvoiceStatus.OVERDUE));
        assertEquals(InvoiceStatus.CLOSED, invoice.getStatus());
    }

    @Test
    void nonOpenInvoicesCannotReceivePurchases() {
        Invoice invoice = Invoice.create(command(LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5)));
        invoice.transitionStatus(InvoiceStatus.CLOSED);

        assertThrows(IllegalStateException.class,
                () -> invoice.addPurchaseAmount(new BigDecimal("5.00")));
    }

    @Test
    void rejectsOnlyOneCycleBoundary() {
        assertThrows(IllegalArgumentException.class, () -> Invoice.create(command(
                LocalDate.of(2026, 9, 26), null,
                LocalDate.of(2026, 11, 5))));
    }

    @Test
    void rejectsOpeningAfterClosing() {
        assertThrows(IllegalArgumentException.class, () -> Invoice.create(command(
                LocalDate.of(2026, 10, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5))));
    }

    @Test
    void rejectsDueDateOnOrBeforeClosingDate() {
        assertThrows(IllegalArgumentException.class, () -> Invoice.create(command(
                LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 10, 25))));
    }

    @Test
    void rejectsMissingRequiredInvoiceData() {
        assertThrows(IllegalArgumentException.class, () -> Invoice.create(
                new CreateInvoiceCommand(UUID.randomUUID(), UUID.randomUUID(),
                        null, null, LocalDate.of(2026, 11, 5), BigDecimal.ZERO)));
        assertThrows(IllegalArgumentException.class, () -> Invoice.create(command(
                null, null, LocalDate.of(2026, 11, 5), null)));
    }

    @Test
    void rejectsExternalInvoiceWithoutDueDate() {
        FinancialAccount account = new FinancialAccount();
        account.setId(UUID.randomUUID());
        ExternalInvoice external = new ExternalInvoice("external-1", null,
                BigDecimal.ZERO, "BRL", null, null);

        assertThrows(IllegalArgumentException.class,
                () -> Invoice.createFromConnection(account, external));
    }

    private CreateInvoiceCommand command(LocalDate opening, LocalDate closing, LocalDate due) {
        return command(opening, closing, due, new BigDecimal("410.00"));
    }

    private CreateInvoiceCommand command(LocalDate opening,
                                         LocalDate closing, LocalDate due, BigDecimal total) {
        return new CreateInvoiceCommand(UUID.randomUUID(), UUID.randomUUID(),
                opening, closing, due, total);
    }
}
