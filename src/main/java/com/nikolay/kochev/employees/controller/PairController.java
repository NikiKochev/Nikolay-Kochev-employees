package com.nikolay.kochev.employees.controller;

import com.nikolay.kochev.employees.config.RestApiRoutes;
import com.nikolay.kochev.employees.dto.pair.PairsResponse;
import com.nikolay.kochev.employees.service.EmployeePairProcessor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class PairController {

    private final EmployeePairProcessor employeePairProcessor;

    @GetMapping(RestApiRoutes.PAIRS_BEST)
    @Operation(summary = "Get best pair")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Success",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PairsResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<?> getBestPair() {
        var result = employeePairProcessor.getBestPair();
        return ResponseEntity.ok(PairsResponse.builder()
                .projectId(result.getProjectId())
                .firstEmployeeId(result.getFirstEmployeeId())
                .secondEmployeeId(result.getSecondEmployeeId())
                .daysWorked(result.getTotalDaysWorked())
                .build());
    }
}

