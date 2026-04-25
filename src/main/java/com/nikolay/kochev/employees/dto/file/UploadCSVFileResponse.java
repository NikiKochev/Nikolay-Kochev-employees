package com.nikolay.kochev.employees.dto.file;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadCSVFileResponse {
    private Integer importedRecords;
}

