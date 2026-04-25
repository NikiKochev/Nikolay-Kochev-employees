package com.nikolay.kochev.employees.service.impl;

import com.nikolay.kochev.employees.dto.file.UploadCSVFileInput;
import com.nikolay.kochev.employees.dto.file.UploadCSVFileResult;
import com.nikolay.kochev.employees.exception.InvalidFileException;
import com.nikolay.kochev.employees.persistence.entity.EmployeeProjectPeriod;
import com.nikolay.kochev.employees.persistence.repository.EmployeeProjectPeriodRepository;
import com.nikolay.kochev.employees.service.FileProcessor;
import com.nikolay.kochev.employees.util.DateParser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileProcessorCore implements FileProcessor {

    private final EmployeeProjectPeriodRepository projectPeriodRepository;

    @Override
    public UploadCSVFileResult processFile(UploadCSVFileInput input) {
        List<EmployeeProjectPeriod> employeeProjectPeriods = new ArrayList<>();

        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(input.getFile().getInputStream()))) {
            parseEmployeeProjectPeriods(reader, employeeProjectPeriods);
        } catch (Exception e) {
            throw new InvalidFileException("File parsing error");
        }

        return new UploadCSVFileResult(projectPeriodRepository.saveAll(employeeProjectPeriods).size());
    }

    private List<EmployeeProjectPeriod> parseEmployeeProjectPeriods(BufferedReader reader, List<EmployeeProjectPeriod> employeeProjectPeriods) throws Exception {
        String line;
        boolean first = true;

        while ((line = reader.readLine()) != null) {
            if (first) {
                first = false;
                continue;
            }

            String[] parts = line.split(",");

            EmployeeProjectPeriod period = new EmployeeProjectPeriod();
            period.setEmpId(parts[0].trim());
            period.setProjectId(parts[1].trim());
            period.setDateFrom(DateParser.parse(parts[2].trim()));

            if (parts.length > 3 && !parts[3].trim().equalsIgnoreCase("NULL")) {
                period.setDateTo(DateParser.parse(parts[3].trim()));
            } else {
                period.setDateTo(LocalDate.now());
            }

            employeeProjectPeriods.add(period);
        }

        return employeeProjectPeriods;
    }

}
