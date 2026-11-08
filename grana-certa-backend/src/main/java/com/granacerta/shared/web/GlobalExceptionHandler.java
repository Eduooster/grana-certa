package com.granacerta.shared.web;

import com.granacerta.modules.transfer.domain.exception.InvalidTransferException;
import com.granacerta.modules.transfer.domain.exception.TransferNotFoundException;
import com.granacerta.modules.transfer.web.controller.TranferController;
import lombok.extern.slf4j.Slf4j;
import com.granacerta.modules.recurrence.web.controller.RecurrenceController;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import com.granacerta.modules.recurrence.domain.exception.InvalidRecurrenceConfigurationException;
import com.granacerta.modules.recurrence.domain.exception.InvalidRecurrenceStateException;
import com.granacerta.modules.recurrence.domain.exception.RecurrenceNotFoundException;
import com.granacerta.modules.transaction.domain.exception.TransactionNotFoundException;
import com.granacerta.modules.transaction.domain.exception.TransactionUpdateNotAllowedException;
import com.granacerta.modules.transaction.domain.exception.TransactionOperationNotAllowedException;
import com.granacerta.modules.transaction.domain.exception.InvalidIdempotencyKeyException;
import com.granacerta.modules.transaction.domain.exception.MissingRecurrenceDataException;
import com.granacerta.modules.transaction.domain.exception.IdempotencyConflictException;
import com.granacerta.modules.transaction.domain.exception.InvalidRecurrenceOccurrenceException;
import com.granacerta.modules.transaction.domain.exception.UnsupportedTransactionAccountException;
import com.granacerta.modules.transaction.domain.exception.InvalidTransactionAmountException;
import com.granacerta.modules.transaction.domain.exception.TransactionIntegrityException;
import com.granacerta.modules.financialAccount.domain.exception.FinancialAccountNotFoundException;
import com.granacerta.modules.category.domain.exception.CategoryNotFoundException;
import com.granacerta.modules.transaction.web.controller.TransactionController;
import org.springframework.web.bind.MethodArgumentNotValidException;
import com.granacerta.modules.authentication.domain.exception.InvalidCredentialsException;
import com.granacerta.modules.authentication.web.controller.AuthController;
import com.granacerta.modules.financialAccount.domain.exception.InsufficientBalanceException;
import com.granacerta.modules.financialAccount.domain.exception.InsufficientCreditLimitException;
import com.granacerta.modules.financialAccount.domain.exception.InconsistentCreditLimitException;
import com.granacerta.modules.financialAccount.domain.exception.InvalidFinancialAccountConfigurationException;
import com.granacerta.modules.financialAccount.domain.exception.UnpostedTransactionBalanceException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
@Order(0)
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidTransferException.class)
    public ProblemDetail handleInvalidTransfer(InvalidTransferException exception) {
        return problem(HttpStatus.UNPROCESSABLE_ENTITY, "INVALID_TRANSFER",
                "A transferência exige contas distintas do tipo banco ou carteira e valor maior que zero.");
    }

    @ExceptionHandler(TransferNotFoundException.class)
    public ProblemDetail handleTransferNotFound(TransferNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "TRANSFER_NOT_FOUND",
                "Transferência não encontrada.");
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ProblemDetail handleInvalidCredentials(InvalidCredentialsException exception) {
        return problem(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS",
                "E-mail ou senha inválidos.");
    }

    @ExceptionHandler(InvalidFinancialAccountConfigurationException.class)
    public ProblemDetail handleInvalidFinancialAccountConfiguration(InvalidFinancialAccountConfigurationException exception) {
        return problem(HttpStatus.UNPROCESSABLE_ENTITY, "INVALID_FINANCIAL_ACCOUNT_CONFIGURATION",
                "Limite de crédito ou dia de fechamento/vencimento inválido.");
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ProblemDetail handleInsufficientBalance(InsufficientBalanceException exception) {
        return problem(HttpStatus.CONFLICT, "INSUFFICIENT_BALANCE",
                "Saldo insuficiente para realizar a operação.");
    }

    @ExceptionHandler(InsufficientCreditLimitException.class)
    public ProblemDetail handleInsufficientCreditLimit(InsufficientCreditLimitException exception) {
        return problem(HttpStatus.CONFLICT, "INSUFFICIENT_CREDIT_LIMIT",
                "Limite de crédito insuficiente para realizar a operação.");
    }

    @ExceptionHandler(UnpostedTransactionBalanceException.class)
    public ProblemDetail handleUnpostedTransaction(UnpostedTransactionBalanceException exception) {
        return problem(HttpStatus.CONFLICT, "UNPOSTED_TRANSACTION_BALANCE",
                "Somente transações contabilizadas podem movimentar o saldo.");
    }

    @ExceptionHandler(InconsistentCreditLimitException.class)
    public ProblemDetail handleInconsistentCreditLimit(InconsistentCreditLimitException exception) {
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                "Não foi possível concluir a operação.");
    }

    @ExceptionHandler(TransactionNotFoundException.class)
    public ProblemDetail handleTransactionNotFound(TransactionNotFoundException exception) {
        return problem(HttpStatus.valueOf(404), "TRANSACTION_NOT_FOUND",
                "Transação não encontrada.");
    }

    @ExceptionHandler(TransactionUpdateNotAllowedException.class)
    public ProblemDetail handleTransactionUpdateNotAllowed(TransactionUpdateNotAllowedException exception) {
        return problem(HttpStatus.valueOf(409), "TRANSACTION_UPDATE_NOT_ALLOWED",
                "Esta transação não permite edição.");
    }

    @ExceptionHandler(TransactionOperationNotAllowedException.class)
    public ProblemDetail handleTransactionOperationNotAllowed(TransactionOperationNotAllowedException exception) {
        return problem(HttpStatus.valueOf(409), "TRANSACTION_OPERATION_NOT_ALLOWED",
                "A operação não é permitida no estado atual da transação ou da conta.");
    }

    @ExceptionHandler(InvalidIdempotencyKeyException.class)
    public ProblemDetail handleInvalidIdempotencyKey(InvalidIdempotencyKeyException exception) {
        return problem(HttpStatus.valueOf(400), "INVALID_IDEMPOTENCY_KEY",
                "A chave de idempotência é obrigatória para esta operação.");
    }

    @ExceptionHandler(MissingRecurrenceDataException.class)
    public ProblemDetail handleMissingRecurrenceData(MissingRecurrenceDataException exception) {
        return problem(HttpStatus.valueOf(400), "MISSING_RECURRENCE_DATA",
                "Os dados de recorrência são obrigatórios.");
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    public ProblemDetail handleIdempotencyConflict(IdempotencyConflictException exception) {
        return problem(HttpStatus.valueOf(409), "IDEMPOTENCY_CONFLICT",
                "A chave de idempotência já foi utilizada com dados diferentes.");
    }

    @ExceptionHandler(InvalidRecurrenceOccurrenceException.class)
    public ProblemDetail handleInvalidRecurrenceOccurrence(InvalidRecurrenceOccurrenceException exception) {
        return problem(HttpStatus.valueOf(422), "INVALID_RECURRENCE_OCCURRENCE",
                "Data ou status inicial da ocorrência inválido.");
    }

    @ExceptionHandler(UnsupportedTransactionAccountException.class)
    public ProblemDetail handleUnsupportedTransactionAccount(UnsupportedTransactionAccountException exception) {
        return problem(HttpStatus.valueOf(422), "UNSUPPORTED_TRANSACTION_ACCOUNT",
                "O tipo de conta não é compatível com esta operação.");
    }

    @ExceptionHandler(InvalidTransactionAmountException.class)
    public ProblemDetail handleInvalidTransactionAmount(InvalidTransactionAmountException exception) {
        return problem(HttpStatus.valueOf(422), "INVALID_TRANSACTION_AMOUNT",
                "O valor da transação deve ser maior que zero.");
    }

    @ExceptionHandler(TransactionIntegrityException.class)
    public ProblemDetail handleTransactionIntegrity(TransactionIntegrityException exception) {
        return problem(HttpStatus.valueOf(500), "INTERNAL_ERROR",
                "Não foi possível concluir a operação.");
    }

    @ExceptionHandler(FinancialAccountNotFoundException.class)
    public ProblemDetail handleFinancialAccountNotFound(FinancialAccountNotFoundException exception) {
        return problem(HttpStatus.valueOf(404), "FINANCIAL_ACCOUNT_NOT_FOUND",
                "Conta financeira não encontrada.");
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    public ProblemDetail handleCategoryNotFound(CategoryNotFoundException exception) {
        return problem(HttpStatus.valueOf(404), "CATEGORY_NOT_FOUND",
                "Categoria não encontrada.");
    }

    @ExceptionHandler(InvalidRecurrenceConfigurationException.class)
    public ProblemDetail handleInvalidRecurrenceConfiguration(InvalidRecurrenceConfigurationException exception) {
        return problem(HttpStatus.valueOf(422), "INVALID_RECURRENCE_CONFIGURATION",
                "Configuração da recorrência inválida.");
    }

    @ExceptionHandler(InvalidRecurrenceStateException.class)
    public ProblemDetail handleInvalidRecurrenceState(InvalidRecurrenceStateException exception) {
        return problem(HttpStatus.CONFLICT, "INVALID_RECURRENCE_STATE",
                "A recorrência não permite cancelamento no estado atual.");
    }

    @ExceptionHandler(RecurrenceNotFoundException.class)
    public ProblemDetail handleRecurrenceNotFound(RecurrenceNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "RECURRENCE_NOT_FOUND",
                "Recorrência não encontrada.");
    }

    private static ProblemDetail problem(HttpStatus status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("code", code);
        return problem;
    }

    
    @Slf4j
    @RestControllerAdvice(assignableTypes = TranferController.class)
    @Order(1)
    public static class TransferExceptionHandler {
        @ExceptionHandler({MethodArgumentNotValidException.class,
                HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
        public ProblemDetail handleInvalidRequest(Exception exception) {
            return problem(HttpStatus.BAD_REQUEST, "INVALID_TRANSFER_REQUEST",
                    "Campos obrigatórios ausentes ou formato da requisição inválido.");
        }

        @ExceptionHandler(RuntimeException.class)
        public ProblemDetail handleInternalFailure(RuntimeException exception) {
            log.error("Falha ao processar transferência", exception);
            return problem(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                    "Não foi possível concluir a operação.");
        }
    }

    @RestControllerAdvice(assignableTypes = AuthController.class)
    @Order(1)
    public static class AuthenticationInternalExceptionHandler extends ResponseEntityExceptionHandler {
        @ExceptionHandler(RuntimeException.class)
        public ProblemDetail handleInternalFailure(RuntimeException exception) {
            return problem(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                    "Não foi possível concluir a operação.");
        }
    }

    @RestControllerAdvice(assignableTypes = TransactionController.class)
    @Order(1)
    public static class TransactionValidationExceptionHandler {
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ProblemDetail handleInvalidRequest(MethodArgumentNotValidException exception) {
            return problem(HttpStatus.BAD_REQUEST, "INVALID_TRANSACTION_REQUEST",
                    "Parâmetros da requisição inválidos.");
        }
    }

    @RestControllerAdvice(assignableTypes = RecurrenceController.class)
    @Order(1)
    public static class RecurrenceValidationExceptionHandler {
        @ExceptionHandler({MethodArgumentNotValidException.class,
                HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
        public ProblemDetail handleInvalidRequest(Exception exception) {
            return problem(HttpStatus.BAD_REQUEST, "INVALID_RECURRENCE_REQUEST",
                    "Campos obrigatórios ausentes ou formato da requisição inválido.");
        }
    }
}
