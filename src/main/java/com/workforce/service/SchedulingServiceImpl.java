package com.workforce.service;

import java.util.*;
import java.util.stream.Collectors;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.workforce.entity.Availability;
import com.workforce.entity.DayOfWeekEnum;
import com.workforce.entity.Employee;
import com.workforce.entity.Shift;
import com.workforce.integration.ThirdPartyApiService;
import com.workforce.repository.AvailabilityRepository;
import com.workforce.repository.EmployeeRepository;
import com.workforce.repository.ShiftRepository;

@Service
public class SchedulingServiceImpl implements SchedulingService {

	private static final Logger logger =
            LoggerFactory.getLogger(SchedulingServiceImpl.class);
	
	@Autowired EmployeeRepository employeeRepository;
	@Autowired ShiftRepository shiftRepository;
	@Autowired AvailabilityRepository availabilityRepository;
	@Autowired ThirdPartyApiService thirdPartyApiService;
    @Autowired AvailabilityService availabilityService;

    @Override
    public List<Shift> scheduleShifts() {
		try {
			List<Shift> shifts = shiftRepository.findAll();
			List<Employee> employees = employeeRepository.findAll();

			Map<Long, Integer> weeklyHoursMap = new HashMap<>();

			for (Shift shift : shifts) {

				if (shift.getAssignedEmployee() != null) {
					continue; // skip already assigned
				}

				for (Employee employee : employees) {

					if (!hasRequiredSkills(employee, shift))
						continue;
					if (!isAvailable(employee, shift))
						continue;
					if (isOverlapping(employee, shift))
						continue;
					if (!withinWeeklyHours(employee, shift, weeklyHoursMap))
						continue;

					// Assign shift
					shift.setAssignedEmployee(employee);
					shiftRepository.save(shift);

					// Notify third-party system
					thirdPartyApiService.notifyShiftAssignment(shift);

					int shiftHours = (int) Duration.between(shift.getStartTime(), shift.getEndTime()).toHours();

					weeklyHoursMap.merge(employee.getId(), shiftHours, Integer::sum);

					break;
				}
			}
		}catch (Exception e) {
    		logger.error("Exception while scheduling shifts {}"+e);
    	}

        return shiftRepository.findAll();
    }

    private boolean hasRequiredSkills(Employee employee, Shift shift) {
        return employee.getSkills().containsAll(shift.getRequiredSkills());
    }

    private boolean isAvailable(Employee employee, Shift shift) {

        try {
			DayOfWeekEnum shiftDay =
			        DayOfWeekEnum.valueOf(shift.getStartTime().getDayOfWeek().name());

			List<Availability> availabilities =
			        availabilityRepository.findByEmployeeId(employee.getId());

			return availabilities.stream().anyMatch(a ->
			        a.getDayOfWeek() == shiftDay &&
			        !shift.getStartTime().toLocalTime().isBefore(a.getStartTime()) &&
			        !shift.getEndTime().toLocalTime().isAfter(a.getEndTime())
			);
		} catch (Exception e) {
			logger.error("Exception validating employee availabilty {} " + e);
			return false;
		}
    }

	private boolean withinWeeklyHours(Employee employee, Shift shift, 
			Map<Long, Integer> weeklyHoursMap) {

		try {
			int assignedHours = weeklyHoursMap.getOrDefault(employee.getId(), 0);

			int shiftHours = (int) Duration.between(shift.getStartTime(), shift.getEndTime()).toHours();

			return assignedHours + shiftHours <= employee.getMaxHoursPerWeek();
		} catch (Exception e) {
			logger.error("Exception validating shift working hours {} " + e);
			return false;
		}
	}

    private boolean isOverlapping(Employee employee, Shift shift) {

        try {
			List<Shift> assignedShifts = shiftRepository.findAll().stream()
			        .filter(s -> employee.equals(s.getAssignedEmployee()))
			        .collect(Collectors.toList());

			for (Shift s : assignedShifts) {
			    if (shift.getStartTime().isBefore(s.getEndTime()) &&
			        s.getStartTime().isBefore(shift.getEndTime())) {
			        return true;
			    }
			}
		} catch (Exception e) {
			logger.error("Exception while checking Overlapping {}"+e);
		}
        return false;
    }

    @Override
    public Shift assignShiftToEmployee(Long shiftId, Long employeeId) {

        logger.info("Manual shift assignment started. Shift={}, Employee={}",
                shiftId, employeeId);

        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new RuntimeException("Shift not found"));

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // Skill validation
        if (!employee.getSkills().containsAll(shift.getRequiredSkills())) {
            throw new RuntimeException("Employee lacks required skills");
        }

        // Availability validation (FIXED)
        if (!availabilityService.isEmployeeAvailable(employee, shift)) {
            throw new RuntimeException("Employee not available for shift");
        }

        // Overlap validation
		if (shiftRepository.existsOverlappingShift(employee, shift.getStartTime(), shift.getEndTime())) {
			throw new RuntimeException("Employee has overlapping shift");
		}

        shift.setAssignedEmployee(employee);

        logger.info("Shift {} assigned to employee {}", shiftId, employeeId);

        return shiftRepository.save(shift);
    }
}
