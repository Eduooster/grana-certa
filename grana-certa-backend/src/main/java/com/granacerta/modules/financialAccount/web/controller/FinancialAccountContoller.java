package com.granacerta.modules.financialAccount.web.controller;

import com.granacerta.modules.financialAccount.application.usecase.*;
import com.granacerta.modules.financialAccount.web.dto.CreateFinancialAccountRequest;
import com.granacerta.modules.financialAccount.web.dto.CreateFinancialAccountResponse;
import com.granacerta.modules.financialAccount.web.dto.ListFinancialAccountsResponse;
import com.granacerta.modules.financialAccount.web.mapper.FinancialAccountWebMapper;
import com.granacerta.security.userDetails.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RequestMapping("/api/v1/financial-account")
@RestController
public class FinancialAccountContoller {

    private final CreateFinancialAccountUseCase createFinancialAccountUseCase;
    private final ListFinancialAccountsUserUseCase listFinancialAccountsUserUseCase;
    private final FinancialAccountWebMapper financialAccountWebMapper;

    @PostMapping
    public ResponseEntity<CreateFinancialAccountResponse> create(

            @Valid
            @RequestBody CreateFinancialAccountRequest request,@AuthenticationPrincipal CustomUserDetails customUserDetails
    ) {
        CreateFinancialAccountCommand command = financialAccountWebMapper.toCommand(request,customUserDetails.getUserId());

        CreateFinancialAccountResult result = createFinancialAccountUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(financialAccountWebMapper.toResponse(result));
    }


    @GetMapping
    public ResponseEntity<ListFinancialAccountsResponse> listAccounts(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ListFinancialAccountsResult result =
                listFinancialAccountsUserUseCase.execute(userDetails.getUserId());

        return ResponseEntity.ok(
                financialAccountWebMapper.toResponse(result)
        );
    }


}
