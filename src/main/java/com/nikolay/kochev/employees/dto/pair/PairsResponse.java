package com.nikolay.kochev.employees.dto.pair;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PairsResponse {
    private String firstEmployeeId;
    private String secondEmployeeId;
    private String projectId;
    private Long daysWorked;
}
