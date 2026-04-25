package com.nikolay.kochev.employees.unit.service;

import com.nikolay.kochev.employees.dto.file.UploadCSVFileInput;
import com.nikolay.kochev.employees.dto.file.UploadCSVFileResult;
import com.nikolay.kochev.employees.persistence.entity.EmployeeProjectPeriod;
import com.nikolay.kochev.employees.persistence.repository.EmployeeProjectPeriodRepository;
import com.nikolay.kochev.employees.service.impl.FileProcessorCore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class FileProcessorCoreTest {

    @Mock
    private EmployeeProjectPeriodRepository repository;

    @InjectMocks
    private FileProcessorCore fileProcessor;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldProcessValidFile() throws Exception {
        String csvContent = """
                emp_id,project_id,date_from,date_to
                1,100,2020-01-01,2020-01-10
                2,100,2020-01-03,2020-01-08
                """;
        MockMultipartFile file = new MockMultipartFile("file", new ByteArrayInputStream(csvContent.getBytes()));

        when(repository.saveAll(anyList())).thenReturn(List.of(new EmployeeProjectPeriod(), new EmployeeProjectPeriod()));

        UploadCSVFileInput input = UploadCSVFileInput.builder().file(file).build();
        UploadCSVFileResult result = fileProcessor.processFile(input);

        assertThat(result.getImportedRecords()).isEqualTo(2);
        verify(repository, times(1)).saveAll(anyList());
    }

    @Test
    void shouldHandleMissingDateTo() throws Exception {
        String csvContent = """
                emp_id,project_id,date_from,date_to
                1,100,2020-01-01,NULL
                """;
        MockMultipartFile file = new MockMultipartFile("file", new ByteArrayInputStream(csvContent.getBytes()));

        when(repository.saveAll(anyList())).thenReturn(List.of(new EmployeeProjectPeriod()));

        UploadCSVFileInput input = UploadCSVFileInput.builder().file(file).build();
        UploadCSVFileResult result = fileProcessor.processFile(input);

        assertThat(result.getImportedRecords()).isEqualTo(1);
        verify(repository, times(1)).saveAll(anyList());
    }

    @Test
    void shouldSkipHeaderRow() throws Exception {
        String csvContent = """
                emp_id,project_id,date_from,date_to
                """;
        MockMultipartFile file = new MockMultipartFile("file", new ByteArrayInputStream(csvContent.getBytes()));

        UploadCSVFileInput input = UploadCSVFileInput.builder().file(file).build();
        UploadCSVFileResult result = fileProcessor.processFile(input);

        assertThat(result.getImportedRecords()).isZero();
        verify(repository, times(1)).saveAll(anyList());
    }
}
