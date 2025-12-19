package com.workforce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.workforce.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}