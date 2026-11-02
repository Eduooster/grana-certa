package com.granacerta.modules.transaction.web.controller;

import com.granacerta.modules.transaction.application.usecase.confirm.ConfirmPendingTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.create.CreateTransactionResult;
import com.granacerta.modules.transaction.application.usecase.update.UpdateTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.update.UpdateTransactionUseCase;
import com.granacerta.modules.transaction.application.usecase.delete.DeleteTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.delete.DeleteTransactionUseCase;
import com.granacerta.modules.transaction.application.usecase.get.GetTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.get.GetTransactionUseCase;
import com.granacerta.modules.transaction.application.usecase.get.GetTransactionResult;
import com.granacerta.modules.transaction.application.usecase.list.GetTransactionsCommand;
import com.granacerta.modules.transaction.application.usecase.list.GetTransactionsUseCase;
import com.granacerta.modules.transaction.application.usecase.list.GetTransactionsResult;
import com.granacerta.modules.transaction.application.usecase.confirm.ConfirmPendingTransactionUseCase;
import com.granacerta.modules.transaction.application.usecase.confirm.ConfirmPendingTransactionResult;
import com.granacerta.modules.transaction.web.dto.request.GetTransactionsRequest;
import com.granacerta.modules.transaction.web.dto.request.UpdateTransactionRequest;
import com.granacerta.modules.transaction.orchestrator.CreateTransactionOperationCommand;
import com.granacerta.modules.transaction.orchestrator.CreateTransactionOrchestrator;
import com.granacerta.modules.transaction.web.dto.request.CreateTransactionRequest;
import com.granacerta.modules.transaction.web.dto.response.ConfirmPendingTransactionResponse;
import com.granacerta.modules.transaction.web.dto.response.CreateTransactionResponse;
import com.granacerta.modules.transaction.web.dto.response.GetTransactionResponse;
import com.granacerta.modules.transaction.web.mapper.TransactionWebMapper;
import com.granacerta.security.userDetails.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final CreateTransactionOrchestrator createTransactionOrchestrator;
    private final GetTransactionsUseCase getTransactionsUseCase;
    private final UpdateTransactionUseCase updateTransactionUseCase;
    private final ConfirmPendingTransactionUseCase confirmPendingTransactionUseCase;

    private final GetTransactionUseCase getTransactionUseCase;
    private final DeleteTransactionUseCase deleteTransactionUseCase;
    private final TransactionWebMapper transactionWebMapper;

    @PostMapping
    public ResponseEntity<CreateTransactionResponse> create(
            @Valid @RequestBody CreateTransactionRequest request, @AuthenticationPrincipal CustomUserDetails customUserDetails
    ) {

        UUID userId = customUserDetails.getUserId();

        CreateTransactionOperationCommand command =
                transactionWebMapper.toCreateOperationCommand(request, userId);

        CreateTransactionResult result =
                createTransactionOrchestrator.execute(command);

        CreateTransactionResponse response =
                transactionWebMapper.toResponse(result);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<Page<GetTransactionResponse>> getTransactions(
            @Valid @ModelAttribute GetTransactionsRequest request,
            @AuthenticationPrincipal CustomUserDetails customUserDetails
    ) {
        UUID userId =customUserDetails.getUserId() ;

        GetTransactionsCommand command = transactionWebMapper.toCommand(
                request,
                userId
        );

        Page<GetTransactionsResult> result =
                getTransactionsUseCase.execute(command);

        Page<GetTransactionResponse> response =
                result.map(transactionWebMapper::toResponse)
                ;

        return ResponseEntity.ok(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<GetTransactionResponse> getById(
            @PathVariable UUID id,@AuthenticationPrincipal CustomUserDetails customUserDetails
    ) {
        UUID userId = customUserDetails.getUserId();

        GetTransactionCommand command =
                new GetTransactionCommand(id, userId);

        GetTransactionResult result =
                getTransactionUseCase.execute(command);

        GetTransactionResponse response =
                transactionWebMapper.toResponse(result);

        return ResponseEntity.ok(response);
    }


    @PatchMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @RequestBody UpdateTransactionRequest request, @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        UpdateTransactionCommand command = transactionWebMapper.toCommand(
                userDetails.getUserId(),
                request,
                id
        );

        updateTransactionUseCase.execute(command);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,@AuthenticationPrincipal  CustomUserDetails customUserDetails
    ) {
        UUID userId =  customUserDetails.getUserId();

        DeleteTransactionCommand command =
                new DeleteTransactionCommand(id, userId);

        deleteTransactionUseCase.execute(command);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{transactionId}/confirm")
    public ResponseEntity<ConfirmPendingTransactionResponse> confirm(
            @PathVariable UUID transactionId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {

        ConfirmPendingTransactionResult result =
                confirmPendingTransactionUseCase.execute(
                        new ConfirmPendingTransactionCommand(
                                transactionId,
                                userDetails.getUserId()
                        )
                );

        return ResponseEntity.ok(
                new ConfirmPendingTransactionResponse(
                        result.transactionId(),
                        result.status()
                )
        );
    }


}