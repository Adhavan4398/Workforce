package com.workforce.repository;

import java.time.DayOfWeek;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.workforce.entity.Availability;
import com.workforce.entity.Employee;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {

    List<Availability> findByEmployeeId(Long employeeId);
    
    List<Availability> findByEmployeeAndDayOfWeek(
            Employee employee,
            DayOfWeek dayOfWeek
    );
}
