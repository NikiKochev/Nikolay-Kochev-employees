package com.nikolay.kochev.employees.controller;

import com.nikolay.kochev.employees.config.RestApiRoutes;
import com.nikolay.kochev.employees.dto.file.UploadCSVFileInput;
import com.nikolay.kochev.employees.dto.file.UploadCSVFileResponse;
import com.nikolay.kochev.employees.service.FileProcessor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class FileController {

    private final FileProcessor fileProcessor;

    @PostMapping(
            value = RestApiRoutes.FILES_UPLOAD,
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(summary = "Upload a file")
    public ResponseEntity<UploadCSVFileResponse> upload(
            @Parameter(
                    description = "CSV file to upload",
                    required = true,
                    schema = @Schema(type = "string", format = "binary")
            )
            @RequestPart("file") MultipartFile file
    ) {
        var result = fileProcessor.processFile(UploadCSVFileInput.builder().file(file).build());
        return ResponseEntity.ok(
                UploadCSVFileResponse.builder().importedRecords(result.getImportedRecords())
                        .build()
        );
    }
}

