package com.granacerta.config;

import com.granacerta.modules.authentication.application.gateway.PasswordGateway;
import com.granacerta.modules.authentication.application.gateway.TokenServiceGateway;
import com.granacerta.modules.authentication.application.usecase.LoginUseCase;
import com.granacerta.modules.authentication.application.usecase.RegisterUserLocalUseCase;
import com.granacerta.modules.authentication.domain.repository.UserCredentialRepository;
import com.granacerta.modules.category.application.usecase.CreateCategoryUseCase;
import com.granacerta.modules.category.application.usecase.ListCategoriesUseCase;
import com.granacerta.modules.category.application.usecase.ResolveTransactionCategoryUseCase;
import com.granacerta.modules.category.application.services.TransactionCategoryClassifier;
import com.granacerta.modules.category.domain.repository.CategoryRepository;
import com.granacerta.modules.dashboard.application.gateway.DashboardQueryGateway;
import com.granacerta.modules.dashboard.application.usecase.GetDashboardUseCase;
import com.granacerta.modules.financialAccount.application.usecase.CreateFinancialAccountUseCase;
import com.granacerta.modules.financialAccount.application.usecase.ListFinancialAccountsUserUseCase;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;


import com.granacerta.modules.financialInstitution.application.usecase.CreateFinancialInstitutionUseCase;
import com.granacerta.modules.financialInstitution.domain.repository.FinancialInstitutionRepository;
import com.granacerta.modules.financialProfile.application.usecase.CreateFinancialProfileUseCase;
import com.granacerta.modules.financialProfile.application.usecase.DeleteFinancialProfileUseCase;
import com.granacerta.modules.financialProfile.application.usecase.GetFinancialProfileUseCase;
import com.granacerta.modules.financialProfile.application.usecase.UpdateFinancialProfileUseCase;
import com.granacerta.modules.financialProfile.domain.repository.FinancialProfileRepository;
import com.granacerta.modules.goal.application.usecase.CreateGoalUseCase;
import com.granacerta.modules.goal.application.usecase.GetGoalProgressUseCase;
import com.granacerta.modules.goal.application.usecase.ListGoalsUseCase;
import com.granacerta.modules.goal.domain.repository.GoalRepository;
import com.granacerta.modules.invoice.application.usecase.*;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import com.granacerta.modules.invoice.domain.resolve.InvoiceResolver;
import com.granacerta.modules.recurrence.application.usecase.create.CreateRecurrenceUseCase;
import com.granacerta.modules.recurrence.application.usecase.cancel.CancelRecurrenceUseCase;
import com.granacerta.modules.recurrence.application.usecase.list.ListAllRecurrencesUseCase;
import com.granacerta.modules.recurrence.application.usecase.process.ProcessDueRecurrencesUseCase;
import com.granacerta.modules.recurrence.application.usecase.process.ProcessSingleRecurrenceUseCase;
import com.granacerta.modules.recurrence.domain.entity.Recurrence;
import com.granacerta.modules.recurrence.domain.repository.RecurrenceRepository;
import com.granacerta.modules.transaction.application.usecase.create.CreateTransactionUseCase;
import com.granacerta.modules.transaction.application.usecase.update.UpdateTransactionUseCase;
import com.granacerta.modules.transaction.application.usecase.delete.DeleteTransactionUseCase;
import com.granacerta.modules.transaction.application.usecase.get.GetTransactionUseCase;
import com.granacerta.modules.transaction.application.usecase.list.GetTransactionsUseCase;
import com.granacerta.modules.transaction.application.usecase.confirm.ConfirmPendingTransactionUseCase;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import com.granacerta.modules.transaction.orchestrator.CreateTransactionOrchestrator;
import com.granacerta.modules.transfer.application.usecase.CreateTransferUseCase;
import com.granacerta.modules.transfer.application.usecase.DeleteTransferUseCase;
import com.granacerta.modules.transfer.application.usecase.UpdateTransferUseCase;
import com.granacerta.modules.transfer.domain.repository.TransferRepository;
import com.granacerta.modules.transfer.infra.persistence.repository.TransferJpaRepository;
import com.granacerta.modules.user.domain.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

@Configuration
public class BeanConfig {

    @Bean
    public LoginUseCase loginUse (PasswordGateway passwordGateway, TokenServiceGateway tokenServiceGateway, UserCredentialRepository userCredentialRepository , UserRepository userRepository) {
        return new LoginUseCase(passwordGateway,tokenServiceGateway,userCredentialRepository,userRepository);
    }

    @Bean
    public RegisterUserLocalUseCase registerUserUseCase(UserRepository userRepository,
                                                        PasswordGateway passwordGateway,
                                                        UserCredentialRepository userCredentialRepository    ,   TokenServiceGateway tokenServiceGateway,
                                                        FinancialAccountRepository financialAccountRepository
                                                      ) {
        return new RegisterUserLocalUseCase(
                userRepository,passwordGateway,userCredentialRepository ,tokenServiceGateway,financialAccountRepository

        );}


        @Bean
        public CreateFinancialProfileUseCase createFinancialProfileUseCase(FinancialProfileRepository financialProfileRepository,UserRepository userRepository) {
        return new CreateFinancialProfileUseCase(financialProfileRepository,userRepository  );
        }
        @Bean
        public GetFinancialProfileUseCase getFinancialProfileUseCase(FinancialProfileRepository financialProfileRepository) {
            return new GetFinancialProfileUseCase(financialProfileRepository);
        }

        @Bean
        public UpdateFinancialProfileUseCase updateFinancialProfileUseCase(FinancialProfileRepository financialProfileRepository) {
            return new UpdateFinancialProfileUseCase(financialProfileRepository);
        }

        @Bean
        public DeleteFinancialProfileUseCase deleteFinancialProfileUseCase(FinancialProfileRepository financialProfileRepository) {
            return new DeleteFinancialProfileUseCase(financialProfileRepository);
        }

        @Bean
        public CreateCategoryUseCase createCategoryUseCase(CategoryRepository categoryRepository) {
        return new CreateCategoryUseCase(categoryRepository);
        }

        @Bean
        public CreateFinancialInstitutionUseCase createFinancialInstitutionUseCase(
                FinancialInstitutionRepository financialInstitutionRepository
        ) {
            return new CreateFinancialInstitutionUseCase(financialInstitutionRepository);
        }
        @Bean
        public CreateTransactionUseCase createTransactionUseCase(FinancialAccountRepository financialAccountRepository, CategoryRepository categoryRepository, TransactionRepository transactionRepository,InvoiceResolver invoiceResolver, InvoiceRepository invoiceRepository) {
        return new CreateTransactionUseCase(financialAccountRepository,categoryRepository,transactionRepository,invoiceResolver,invoiceRepository  );
        }
        @Bean
        public GetTransactionsUseCase getTransactionsUseCas (TransactionRepository transactionRepository) {
        return new GetTransactionsUseCase(transactionRepository);
        }


        @Bean
        public GetTransactionUseCase getTransactionUseCas (TransactionRepository transactionRepository){
        return new GetTransactionUseCase(transactionRepository);
        }

        @Bean
        public UpdateTransactionUseCase updateTransactionUseCase (TransactionRepository transactionRepository,CategoryRepository categoryRepository) {
        return new UpdateTransactionUseCase(transactionRepository,categoryRepository);
        }
        @Bean
        public DeleteTransactionUseCase deleteTransactionUseCase (TransactionRepository transactionRepository,FinancialAccountRepository financialAccountRepository,InvoiceRepository invoiceRepository) {
            return new DeleteTransactionUseCase(transactionRepository,financialAccountRepository,invoiceRepository  );
        }
        @Bean
        public CreateTransferUseCase createTranferUseCase (TransferRepository transferRepository,
                                                           FinancialAccountRepository financialAccountRepository, TransactionRepository transactionRepository) {
        return new CreateTransferUseCase(
                transferRepository,financialAccountRepository,transactionRepository
        );

        }

        @Bean
    
        public CreateFinancialAccountUseCase createFinancialAccountUseCase (FinancialAccountRepository financialAccountRepository) {
        return new CreateFinancialAccountUseCase(financialAccountRepository);
        }

        @Bean
        public UpdateTransferUseCase updateTransferUseCase (TransferRepository transferRepository) {
        return new UpdateTransferUseCase(transferRepository);
        }

        @Bean
        public CreateRecurrenceUseCase createRecurrenceUseCase (FinancialAccountRepository financialAccountRepository,CategoryRepository categoryRepository,RecurrenceRepository recurrenceRepository  ) {
        return new CreateRecurrenceUseCase(financialAccountRepository,categoryRepository,recurrenceRepository);
        }


    @Bean
    public CreateTransactionOrchestrator createTransactionOrchestrator(
            CreateTransactionUseCase createTransactionUseCase,
            CreateRecurrenceUseCase createRecurrenceUseCase,
            RecurrenceRepository recurrenceRepository,
            TransactionRepository transactionRepository ,
            FinancialAccountRepository financialAccountRepository
    ) {
        return new CreateTransactionOrchestrator(
                createTransactionUseCase,
                createRecurrenceUseCase,
                recurrenceRepository,
                transactionRepository,financialAccountRepository
        );
    }

    @Bean
    
public InvoiceResolver invoiceResolver(InvoiceRepository invoiceRepository) {
        return new InvoiceResolver(invoiceRepository);
    }

    @Bean
    public CloseDueInvoicesUseCase closeInvoiceUseCase(InvoiceRepository invoiceRepository) {
        return new CloseDueInvoicesUseCase(invoiceRepository);
    }

    @Bean
    public PayInvoiceUseCase payInvoiceUseCase(InvoiceRepository invoiceRepository,FinancialAccountRepository financialAccountRepository,TransactionRepository transactionRepository) {
        return new PayInvoiceUseCase(invoiceRepository,financialAccountRepository   ,transactionRepository);
    }

    @Bean
    public MarkOverdueInvoicesUseCase markOverdueInvoicesUseCase(InvoiceRepository invoiceRepository) {
        return new MarkOverdueInvoicesUseCase(invoiceRepository);
    }

    @Bean
    public ResolveTransactionCategoryUseCase resolveTransactionCategoryUseCase  (TransactionCategoryClassifier categoryClassifier, CategoryRepository categoryRepository) {
        return new ResolveTransactionCategoryUseCase(categoryClassifier, categoryRepository);
    }

    @Bean
    public TransactionCategoryClassifier transactionCategoryClassifier() {
        return new TransactionCategoryClassifier();
    }

    @Bean
    public GetDashboardUseCase getDashboardUseCase(DashboardQueryGateway dashboardQueryGateway) {
        return new GetDashboardUseCase(
                dashboardQueryGateway
        );
    }

    @Bean
    public ListFinancialAccountsUserUseCase listFinancialAccountsUseCase(
            FinancialAccountRepository   financialAccountGateway
    ) {
        return new ListFinancialAccountsUserUseCase(financialAccountGateway);
    }

    @Bean
    public ListInvoicesUseCase listInvoicesUseCase(InvoiceRepository invoiceRepository) {
        return new ListInvoicesUseCase(invoiceRepository);
    }
    @Bean
    public GetInvoiceByIdUseCase getInvoiceByIdUseCase(InvoiceRepository invoiceRepository) {
        return new GetInvoiceByIdUseCase(invoiceRepository);
    }

    @Bean
    public DeleteTransferUseCase deleteTransferUseCase(TransferRepository transferRepository,
                                                       FinancialAccountRepository financialAccountRepository,
                                                       TransactionRepository transactionRepository  ) {
        return new DeleteTransferUseCase(
                transferRepository,financialAccountRepository,transactionRepository
        );
    }
    @Bean
    public ConfirmPendingTransactionUseCase confirmPendingTransactionUseCase(
            TransactionRepository transactionRepository ,FinancialAccountRepository financialAccountRepository
    ){
        return new ConfirmPendingTransactionUseCase(transactionRepository,financialAccountRepository);
    }

    @Bean
    public ProcessSingleRecurrenceUseCase processSingleRecurrenceUseCase(RecurrenceRepository recurrenceRepository, TransactionRepository transactionRepository  , FinancialAccountRepository financialAccountRepository) {
        return new ProcessSingleRecurrenceUseCase(recurrenceRepository,
                transactionRepository,financialAccountRepository);
    }

    @Bean
    public ProcessDueRecurrencesUseCase processDueRecurrencesUseCase(RecurrenceRepository recurrenceRepository,ProcessSingleRecurrenceUseCase processSingleRecurrenceUseCase) {
        return new ProcessDueRecurrencesUseCase(recurrenceRepository,processSingleRecurrenceUseCase);
    }


    @Bean
    public CancelRecurrenceUseCase cancelRecurrenceUseCase
            (RecurrenceRepository recurrenceRepository){
        return new CancelRecurrenceUseCase(recurrenceRepository);
    }
    @Bean
    public ListAllRecurrencesUseCase listAllRecurrencesUseCase(RecurrenceRepository recurrenceRepository) {
        return new ListAllRecurrencesUseCase(recurrenceRepository);
    }

    @Bean
    public ListCategoriesUseCase listCategoriesUseCase(CategoryRepository categoryRepository) {
        return new ListCategoriesUseCase(categoryRepository);
    }


    @Bean
    public CreateGoalUseCase createGoalUseCase(GoalRepository goalRepository,CategoryRepository categoryRepository ) {
        return new CreateGoalUseCase(goalRepository,categoryRepository);
    }

    @Bean
    public GetGoalProgressUseCase goalProgressUseCase
            (GoalRepository goalRepository,TransactionRepository transactionRepository) {
        return new GetGoalProgressUseCase(goalRepository,transactionRepository);
    }

    @Bean
    public ListGoalsUseCase listGoalsUseCase(GoalRepository goalRepository,GetGoalProgressUseCase getGoalProgressUseCase    ) {
        return new ListGoalsUseCase(goalRepository,getGoalProgressUseCase);
    }


}
