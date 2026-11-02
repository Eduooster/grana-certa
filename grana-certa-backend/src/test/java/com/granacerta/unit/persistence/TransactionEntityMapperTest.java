package com.granacerta.unit.persistence;

import com.granacerta.modules.transaction.application.usecase.CreateTransactionCommand;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.infra.persistence.mapper.TransactionEntityMapperImpl;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionEntityMapperTest {

    @Test
    void domainEntityDomainRoundTripPreservesPurpose() {
        Transaction transaction = Transaction.createManualTransaction(new CreateTransactionCommand(
                UUID.randomUUID(), UUID.randomUUID(), null, TransactionType.EXPENSE,
                new BigDecimal("12.00"), LocalDate.of(2026, 10, 24), "Test",
                null, null, TransactionStatus.POSTED));

        TransactionEntityMapperImpl mapper = new TransactionEntityMapperImpl();
        Transaction restored = mapper.toDomain(mapper.toEntity(transaction));

        assertEquals(TransactionPurpose.STANDARD, restored.getPurpose());
    }
}
