package com.granacerta.modules.financialAccount.domain.repository;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import org.springframework.data.repository.CrudRepository;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FinancialAccountRepository  {
    FinancialAccount save(FinancialAccount financialAccount);
    Optional<FinancialAccount> findByIdAndUserIdAndActiveTrue(
            UUID accountId,
            UUID userId, FinancialAccountStatus status
            );

    Optional<FinancialAccount> findByIdAndUserIdAndStatusForUpdate(
            UUID accountId,
            UUID userId,
            FinancialAccountStatus status
    );

    List<FinancialAccount> findAllByConnectionId(UUID connectionId);

    List<FinancialAccount> findAllByConnectionIdAndFinancialAccountType(UUID connectionId, FinancialAccountType financialAccountType);

    Optional<FinancialAccount> findByExternalId(String externalId);

    List<FinancialAccount> findAllByUserId(UUID userId);

    Optional<FinancialAccount> findByIdAndUserIdForUpdate(
            UUID accountId,
            UUID userId
    );
}
