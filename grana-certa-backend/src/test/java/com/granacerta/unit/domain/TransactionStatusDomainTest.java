package com.granacerta.unit.domain;

import com.granacerta.modules.transaction.application.usecase.CreateTransactionCommand;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TransactionStatusDomainTest {

    @Test
    void creditCardPurchaseStartsPosted() {
        Transaction transaction = Transaction.createInvoiceTransaction(
                UUID.randomUUID(), UUID.randomUUID(), null, TransactionType.EXPENSE,
                new BigDecimal("100.00"), LocalDate.of(2026, 10, 24),
                "Card purchase", UUID.randomUUID(),null,null);

        assertEquals(TransactionStatus.POSTED, transaction.getStatus());
        assertEquals(TransactionPurpose.STANDARD, transaction.getPurpose());
    }

    @Test
    void manualExpenseAndIncomeKeepTheirCommandStatus() {
        Transaction expense = Transaction.createManualTransaction(command(
                TransactionType.EXPENSE, TransactionStatus.POSTED));
        Transaction income = Transaction.createManualTransaction(command(
                TransactionType.INCOME, TransactionStatus.POSTED));

        assertEquals(TransactionStatus.POSTED, expense.getStatus());
        assertEquals(TransactionStatus.POSTED, income.getStatus());
        assertEquals(TransactionPurpose.STANDARD, expense.getPurpose());
        assertEquals(TransactionPurpose.STANDARD, income.getPurpose());
    }

    @Test
    void transferKeepsItsExistingUnsetStatusBehavior() {
        Transaction transaction = Transaction.createTransferTransaction(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), TransactionType.EXPENSE,
                new BigDecimal("25.00"), LocalDate.of(2026, 10, 24), "Transfer");

        assertNull(transaction.getStatus());
        assertEquals(TransactionPurpose.STANDARD, transaction.getPurpose());
    }

    @Test
    void recurrenceAndProviderTransactionsHaveStandardPurpose() {
        LocalDate date = LocalDate.of(2026, 10, 24);
        UUID recurrenceId = UUID.randomUUID();
        Transaction recurrence = Transaction.createRecurrenceTransaction(
                UUID.randomUUID(), UUID.randomUUID(), null, TransactionType.EXPENSE,
                new BigDecimal("25.00"), date, "Recurring", recurrenceId, date);
        Transaction provider = Transaction.createFromProvider(
                UUID.randomUUID(), UUID.randomUUID(), "external", TransactionType.EXPENSE,
                new BigDecimal("25.00"), date, "Imported", null, null, TransactionStatus.POSTED);

        assertEquals(TransactionPurpose.STANDARD, recurrence.getPurpose());
        assertEquals(TransactionPurpose.STANDARD, provider.getPurpose());
    }

    @Test
    void invoicePaymentIsAnExpenseWithInvoicePaymentPurpose() {
        FinancialAccount account = FinancialAccount.createDefaultWallet(UUID.randomUUID());
        account.setId(UUID.randomUUID());
        Invoice invoice = new Invoice();
        invoice.setId(UUID.randomUUID());
        invoice.setTotalAmount(new BigDecimal("90.00"));

        Transaction payment = Transaction.createInvoicePayment(account, invoice,
                LocalDate.of(2026, 10, 24));

        assertEquals(TransactionType.EXPENSE, payment.getType());
        assertEquals(TransactionPurpose.INVOICE_PAYMENT, payment.getPurpose());
        assertEquals(TransactionStatus.POSTED, payment.getStatus());
        assertEquals(invoice.getId(), payment.getInvoiceId());
    }

    @ParameterizedTest
    @CsvSource({"true,false", "false,true", "false,false"})
    void recurrenceFactoryRejectsMissingRecurrenceDataWithIllegalArgument(boolean hasId, boolean hasDate) {
        LocalDate date = LocalDate.of(2026, 9, 22);
        UUID recurrenceId = hasId ? UUID.randomUUID() : null;
        LocalDate occurrenceDate = hasDate ? date : null;
        assertThrows(IllegalArgumentException.class, () -> Transaction.createRecurrenceTransaction(
                UUID.randomUUID(), UUID.randomUUID(), null, TransactionType.EXPENSE,
                new BigDecimal("25.00"), date, "Recurring", recurrenceId, occurrenceDate));
    }

    @Test
    void recurrenceFactoryStillRejectsMismatchedDates() {
        LocalDate date = LocalDate.of(2026, 9, 22);
        assertThrows(IllegalArgumentException.class, () -> Transaction.createRecurrenceTransaction(
                UUID.randomUUID(), UUID.randomUUID(), null, TransactionType.EXPENSE,
                new BigDecimal("25.00"), date, "Recurring", UUID.randomUUID(), date.minusDays(1)));
    }

    private CreateTransactionCommand command(TransactionType type, TransactionStatus status) {
        return new CreateTransactionCommand(
                UUID.randomUUID(), UUID.randomUUID(), null, type, new BigDecimal("10.00"),
                LocalDate.of(2026, 10, 24), "Manual", null, null, status, null);
    }
}
