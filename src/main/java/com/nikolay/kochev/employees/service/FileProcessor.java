package com.nikolay.kochev.employees.service;

import com.nikolay.kochev.employees.dto.file.UploadCSVFileInput;
import com.nikolay.kochev.employees.dto.file.UploadCSVFileResult;

public interface FileProcessor {

    UploadCSVFileResult processFile(UploadCSVFileInput input);
}
