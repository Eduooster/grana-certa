package com.granacerta.modules.transaction.web.mapper;

import com.granacerta.modules.transaction.application.usecase.create.CreateTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.create.CreateTransactionResult;
import com.granacerta.modules.transaction.application.usecase.update.UpdateTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.get.GetTransactionResult;
import com.granacerta.modules.transaction.application.usecase.list.GetTransactionsCommand;
import com.granacerta.modules.transaction.application.usecase.list.GetTransactionsResult;
import com.granacerta.modules.transaction.web.dto.request.UpdateTransactionRequest;
import com.granacerta.modules.transaction.orchestrator.CreateTransactionOperationCommand;
import com.granacerta.modules.transaction.web.dto.request.CreateTransactionRequest;
import com.granacerta.modules.transaction.web.dto.response.CreateTransactionResponse;
import com.granacerta.modules.transaction.web.dto.response.GetTransactionResponse;
import com.granacerta.modules.transaction.web.dto.request.GetTransactionsRequest;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface TransactionWebMapper {


    CreateTransactionCommand toCreateCommand(CreateTransactionRequest request, UUID userId);
    CreateTransactionOperationCommand toCreateOperationCommand(CreateTransactionRequest request, UUID userId);

    CreateTransactionResponse toResponse(CreateTransactionResult result);
    GetTransactionsCommand toCommand(GetTransactionsRequest request, UUID userId);
    UpdateTransactionCommand toCommand(UpdateTransactionRequest request, UUID userId);
    GetTransactionResponse toResponse(GetTransactionResult result);




    GetTransactionResponse toResponse(
            GetTransactionsResult result
    );

    default Page<GetTransactionResponse> toResponse(
            Page<GetTransactionsResult> result
    ) {
        return result.map(this::toResponse);
    }


    UpdateTransactionCommand toCommand(UUID userId, UpdateTransactionRequest request, UUID transactionId);
}
