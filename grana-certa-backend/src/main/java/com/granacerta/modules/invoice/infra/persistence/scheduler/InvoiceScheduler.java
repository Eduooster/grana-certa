package com.granacerta.modules.invoice.infra.persistence.scheduler;

import com.granacerta.modules.invoice.application.usecase.CloseDueInvoicesUseCase;
import com.granacerta.modules.invoice.application.usecase.MarkOverdueInvoicesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InvoiceScheduler {

    private final CloseDueInvoicesUseCase closeDueInvoicesUseCase;
    private final MarkOverdueInvoicesUseCase markOverdueInvoicesUseCase;

    @Scheduled(cron = "0 0 1 * * *")
    public void processInvoices() {
        closeDueInvoicesUseCase.execute();
        markOverdueInvoicesUseCase.execute();
    }
}