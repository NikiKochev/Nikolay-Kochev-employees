package com.nikolay.kochev.employees.dto.file;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadCSVFileInput {
    private MultipartFile file;
}
