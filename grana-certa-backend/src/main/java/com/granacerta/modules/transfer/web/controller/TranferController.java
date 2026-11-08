package com.granacerta.modules.transfer.web.controller;

import com.granacerta.modules.transfer.application.usecase.*;
import com.granacerta.modules.transfer.web.dto.CreateTransferRequest;
import com.granacerta.modules.transfer.web.dto.CreateTransferResponse;
import com.granacerta.modules.transfer.web.dto.UpdateTransferRequest;
import com.granacerta.modules.transfer.web.mapper.TransferWebMapper;
import com.granacerta.security.userDetails.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class TranferController {

    private final CreateTransferUseCase createTransferUseCase;
    private final UpdateTransferUseCase updateTransferUseCase;
    private final DeleteTransferUseCase deleteTransferUseCase;
    private final TransferWebMapper transferWebMapper;

    @PostMapping
    public ResponseEntity<CreateTransferResponse> create(
            @Valid @RequestBody CreateTransferRequest request, @AuthenticationPrincipal CustomUserDetails  userDetails
            ) {
        CreateTransferCommand command = transferWebMapper.toCommand(request,userDetails.getUserId());

        CreateTransferResult result = createTransferUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(transferWebMapper.toResponse(result));
    }
    @PatchMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @RequestBody UpdateTransferRequest request, @AuthenticationPrincipal CustomUserDetails  userDetails
    ) {
        UpdateTransferCommand command = transferWebMapper.toCommand(
                userDetails.getUserId(),

                request,id
        );

        updateTransferUseCase.execute(command);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{transferId}")
    public ResponseEntity<Void> deleteTransfer(
            @PathVariable UUID transferId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        DeleteTransferCommand command = new DeleteTransferCommand(
                transferId,
                userDetails.getUserId()
        );

        deleteTransferUseCase.execute(command);

        return ResponseEntity.noContent().build();
    }



}
