package com.workforce.service;

import java.util.List;

import com.workforce.entity.Availability;
import com.workforce.entity.Employee;
import com.workforce.entity.Shift;

public interface AvailabilityService {
    Availability create(Availability availability);
    List<Availability> getByEmployee(Long employeeId);
    void delete(Long id);
    boolean isEmployeeAvailable(Employee employee, Shift shift);
}

