package com.nikolay.kochev.employees.service.impl;


import com.nikolay.kochev.employees.dto.pair.GetBestEmployeePairResult;
import com.nikolay.kochev.employees.persistence.entity.EmployeeProjectPeriod;
import com.nikolay.kochev.employees.persistence.repository.EmployeeProjectPeriodRepository;
import com.nikolay.kochev.employees.service.EmployeePairProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmployeePairProcessorCore implements EmployeePairProcessor {

    private final EmployeeProjectPeriodRepository projectPeriodRepository;

    @Override
    public GetBestEmployeePairResult getBestPair() {

        List<EmployeeProjectPeriod> records = projectPeriodRepository.findAll();
        if (records.isEmpty()) {
            return GetBestEmployeePairResult.builder().build();
        }
        Map<String, Map<String, Long>> projectPairDays = new HashMap<>();

        records.stream()
                .flatMap(r1 -> records.stream()
                        .filter(r2 ->
                                r1 != r2 &&
                                        r1.getProjectId().equals(r2.getProjectId()) &&
                                        r1.getEmpId().compareTo(r2.getEmpId()) < 0
                        )
                        .map(r2 -> new Pair(r1, r2))
                )
                .forEach(pair -> {

                    long overlap = calculateOverlap(pair.r1, pair.r2);
                    if (overlap <= 0) return;

                    String projectId = pair.r1.getProjectId();
                    String pairKey = buildPairKey(pair.r1.getEmpId(), pair.r2.getEmpId());

                    projectPairDays
                            .computeIfAbsent(projectId, k -> new HashMap<>())
                            .merge(pairKey, overlap, Long::sum);
                });

        List<BestPairByProject> bestPairsByProject = projectPairDays.entrySet().stream()
                .map(entry -> {

                    BestPairByProject best = new BestPairByProject(entry.getKey());

                    entry.getValue().forEach((pair, days) -> {
                        if (days > best.totalDays) {
                            String[] ids = pair.split("-");
                            best.empOne = ids[0];
                            best.empTwo = ids[1];
                            best.totalDays = days;
                        }
                    });

                    return best;
                })
                .toList();

        return bestPairsByProject.stream()
                .max(Comparator.comparingLong(b -> b.totalDays))
                .map(b -> new GetBestEmployeePairResult(
                        b.projectId,
                        b.empOne,
                        b.empTwo,
                        b.totalDays
                ))
                .orElse(null);
    }

    private long calculateOverlap(EmployeeProjectPeriod a, EmployeeProjectPeriod b) {

        LocalDate start = a.getDateFrom().isAfter(b.getDateFrom())
                ? a.getDateFrom()
                : b.getDateFrom();

        LocalDate endA = a.getDateTo() == null ? LocalDate.now() : a.getDateTo();
        LocalDate endB = b.getDateTo() == null ? LocalDate.now() : b.getDateTo();

        LocalDate end = endA.isBefore(endB) ? endA : endB;

        if (start.isAfter(end)) return 0;

        return ChronoUnit.DAYS.between(start, end);
    }

    private String buildPairKey(String e1, String e2) {
        return e1.compareTo(e2) < 0 ? e1 + "-" + e2 : e2 + "-" + e1;
    }

    private static class Pair {
        EmployeeProjectPeriod r1;
        EmployeeProjectPeriod r2;

        Pair(EmployeeProjectPeriod r1, EmployeeProjectPeriod r2) {
            this.r1 = r1;
            this.r2 = r2;
        }
    }

    private static class BestPairByProject {
        String projectId;
        String empOne;
        String empTwo;
        long totalDays;

        BestPairByProject(String projectId) {
            this.projectId = projectId;
        }
    }
}
