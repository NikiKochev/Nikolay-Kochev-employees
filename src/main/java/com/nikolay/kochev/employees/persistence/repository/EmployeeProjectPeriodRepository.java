package com.nikolay.kochev.employees.persistence.repository;

import com.nikolay.kochev.employees.persistence.entity.EmployeeProjectPeriod;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeProjectPeriodRepository extends JpaRepository<EmployeeProjectPeriod, Long> {
}
