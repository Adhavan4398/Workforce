package com.workforce.service;

import java.util.List;

import com.workforce.entity.Shift;

public interface SchedulingService {

	List<Shift> scheduleShifts(); // cron-based

	Shift assignShiftToEmployee(Long shiftId, Long employeeId); // manual
}