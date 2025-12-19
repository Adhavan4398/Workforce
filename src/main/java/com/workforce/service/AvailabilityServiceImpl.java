package com.workforce.service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.workforce.entity.Availability;
import com.workforce.entity.Employee;
import com.workforce.entity.Shift;
import com.workforce.repository.AvailabilityRepository;
import com.workforce.repository.EmployeeRepository;

@Service
public class AvailabilityServiceImpl implements AvailabilityService {

    private static final Logger logger =
            LoggerFactory.getLogger(AvailabilityServiceImpl.class);

    @Autowired
    AvailabilityRepository availabilityRepository;
    @Autowired
    EmployeeRepository employeeRepository;

    @Override
    public boolean isEmployeeAvailable(Employee employee, Shift shift) {

        DayOfWeek shiftDay = shift.getStartTime().getDayOfWeek();
        LocalTime shiftStart = shift.getStartTime().toLocalTime();
        LocalTime shiftEnd = shift.getEndTime().toLocalTime();

        logger.info("Checking availability for employee {} on {}",
                employee.getId(), shiftDay);

        List<Availability> availabilities =
                availabilityRepository.findByEmployeeAndDayOfWeek(employee, shiftDay);

        for (Availability availability : availabilities) {

            boolean available =
                    !shiftStart.isBefore(availability.getStartTime()) &&
                    !shiftEnd.isAfter(availability.getEndTime());

            if (available) {
                logger.info("Employee {} is available for the shift",
                        employee.getId());
                return true;
            }
        }

        logger.warn("Employee {} is NOT available for the shift",
                employee.getId());
        return false;
    }

    @Override
    public Availability create(Availability availability) {

        logger.info("Creating availability for employee {}",
                availability.getEmployee().getId());

        // Validate employee exists
        employeeRepository.findById(availability.getEmployee().getId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        return availabilityRepository.save(availability);
    }

    @Override
    public List<Availability> getByEmployee(Long employeeId) {

        logger.info("Fetching availability for employee {}", employeeId);

        // Validate employee exists
        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        return availabilityRepository.findByEmployeeId(employeeId);
    }

    @Override
    public void delete(Long id) {

        logger.info("Deleting availability {}", id);

        Availability availability = availabilityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Availability not found"));

        availabilityRepository.delete(availability);
    }
}

