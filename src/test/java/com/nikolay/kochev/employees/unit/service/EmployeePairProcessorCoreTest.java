package com.nikolay.kochev.employees.unit.service;

import com.nikolay.kochev.employees.dto.pair.GetBestEmployeePairResult;
import com.nikolay.kochev.employees.persistence.entity.EmployeeProjectPeriod;
import com.nikolay.kochev.employees.persistence.repository.EmployeeProjectPeriodRepository;
import com.nikolay.kochev.employees.service.impl.EmployeePairProcessorCore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeePairProcessorCoreTest {

    @Mock
    private EmployeeProjectPeriodRepository repository;

    @InjectMocks
    private EmployeePairProcessorCore processor;

    private EmployeeProjectPeriod buildPeriod(Long id, String empId, String projectId,
                                              LocalDate from, LocalDate to) {
        return new EmployeeProjectPeriod(id, empId, projectId, from, to);
    }

    @Test
    void getBestPair_returnsObjectWithNullFieldsWhenNoRecords() {
        when(repository.findAll()).thenReturn(List.of());

        GetBestEmployeePairResult result = processor.getBestPair();

        assertNotNull(result);
        assertNull(result.getProjectId());
        assertNull(result.getFirstEmployeeId());
        assertNull(result.getSecondEmployeeId());
        assertEquals(0L, result.getTotalDaysWorked());
    }

    @Test
    void getBestPair_returnsNullWhenNoOverlap() {
        var emp1 = buildPeriod(1L, "E1", "P1",
                LocalDate.of(2023, 1, 1), LocalDate.of(2023, 2, 28));
        var emp2 = buildPeriod(2L, "E2", "P1",
                LocalDate.of(2023, 3, 1), LocalDate.of(2023, 4, 30));
        when(repository.findAll()).thenReturn(List.of(emp1, emp2));
        assertNull(processor.getBestPair());
    }

    @Test
    void getBestPair_correctlyCalculatesOverlap() {
        var emp1 = buildPeriod(1L, "E1", "P1",
                LocalDate.of(2023, 1, 1), LocalDate.of(2023, 1, 20));
        var emp2 = buildPeriod(2L, "E2", "P1",
                LocalDate.of(2023, 1, 10), LocalDate.of(2023, 2, 28));
        when(repository.findAll()).thenReturn(List.of(emp1, emp2));

        GetBestEmployeePairResult result = processor.getBestPair();

        assertNotNull(result);
        assertEquals("P1", result.getProjectId());
        assertTrue(result.getFirstEmployeeId().equals("E1") || result.getFirstEmployeeId().equals("E2"));
        assertTrue(result.getSecondEmployeeId().equals("E1") || result.getSecondEmployeeId().equals("E2"));
        assertNotEquals(result.getFirstEmployeeId(), result.getSecondEmployeeId());
        assertEquals(10L, result.getTotalDaysWorked());
    }

    @Test
    void getBestPair_picksPairWithMostDays() {
        var e1p1 = buildPeriod(1L, "E1", "P1",
                LocalDate.of(2023, 1, 1), LocalDate.of(2023, 1, 10));
        var e2p1 = buildPeriod(2L, "E2", "P1",
                LocalDate.of(2023, 1, 5), LocalDate.of(2023, 1, 31));

        var e1p2 = buildPeriod(3L, "E1", "P2",
                LocalDate.of(2023, 2, 1), LocalDate.of(2023, 3, 31));
        var e3p2 = buildPeriod(4L, "E3", "P2",
                LocalDate.of(2023, 2, 1), LocalDate.of(2023, 3, 31));

        when(repository.findAll()).thenReturn(List.of(e1p1, e2p1, e1p2, e3p2));

        GetBestEmployeePairResult result = processor.getBestPair();

        assertNotNull(result);
        assertEquals("P2", result.getProjectId());
    }

    @Test
    void getBestPair_handlesNullDateTo() {
        var emp1 = buildPeriod(1L, "E1", "P1",
                LocalDate.of(2023, 1, 1), null);
        var emp2 = buildPeriod(2L, "E2", "P1",
                LocalDate.of(2023, 1, 1), LocalDate.of(2023, 12, 31));
        when(repository.findAll()).thenReturn(List.of(emp1, emp2));

        GetBestEmployeePairResult result = processor.getBestPair();

        assertNotNull(result);
        assertTrue(result.getTotalDaysWorked() > 0);
    }
}
