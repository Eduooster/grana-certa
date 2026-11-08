package com.granacerta.modules.recurrence.web.controller;

import com.granacerta.modules.recurrence.application.usecase.create.CreateRecurrenceUseCase;
import com.granacerta.modules.recurrence.application.usecase.create.CreateRecurrenceCommand;
import com.granacerta.modules.recurrence.application.usecase.create.CreateRecurrenceResult;
import com.granacerta.modules.recurrence.application.usecase.cancel.CancelRecurrenceUseCase;
import com.granacerta.modules.recurrence.application.usecase.cancel.CancelRecurrenceCommand;
import com.granacerta.modules.recurrence.application.usecase.list.ListAllRecurrencesUseCase;
import com.granacerta.modules.recurrence.application.usecase.list.RecurrenceResult;
import com.granacerta.modules.recurrence.web.dto.CreateRecurrenceRequest;
import com.granacerta.modules.recurrence.web.dto.CreateRecurrenceResponse;
import com.granacerta.modules.recurrence.web.dto.RecurrenceResponse;
import com.granacerta.modules.recurrence.web.mapper.RecurrenceMapper;
import com.granacerta.security.userDetails.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recurrences")
@RequiredArgsConstructor
public class RecurrenceController {
    private final CreateRecurrenceUseCase
    createRecurrenceUseCase;

    private final ListAllRecurrencesUseCase listAllRecurrencesUseCase;
    private final CancelRecurrenceUseCase cancelRecurrenceUseCase;
    private final RecurrenceMapper recurrenceMapper;

    @PostMapping
    public ResponseEntity<CreateRecurrenceResponse> create(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CreateRecurrenceRequest request
    ) {
        CreateRecurrenceCommand command =
                recurrenceMapper.toCommand(
                        userDetails.getUserId(),
                        request
                );

        CreateRecurrenceResult result =
                createRecurrenceUseCase.execute(command);

        CreateRecurrenceResponse response =
                recurrenceMapper.toResponse(result);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @DeleteMapping("/{recurrenceId}")
    public ResponseEntity<Void> cancelRecurrence(
            @PathVariable UUID recurrenceId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        CancelRecurrenceCommand command = new CancelRecurrenceCommand(
                recurrenceId,
                userDetails.getUserId()
        );

        cancelRecurrenceUseCase.execute(command);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<RecurrenceResponse>> listAllRecurrences(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        List<RecurrenceResult> results = listAllRecurrencesUseCase
                .execute(userDetails.getUserId());

        List<RecurrenceResponse> response = recurrenceMapper.toResponse(results);

        return ResponseEntity.ok(response);
    }
}
