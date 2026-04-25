package com.nikolay.kochev.employees.dto.pair;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetBestEmployeePairResult {

    private String projectId;
    private String firstEmployeeId;
    private String secondEmployeeId;
    private long totalDaysWorked;

}
