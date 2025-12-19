package com.workforce.controller;


import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.workforce.entity.Shift;
import com.workforce.service.SchedulingService;

@RestController
@RequestMapping("/api/schedule")
public class SchedulingController {

	private static final Logger logger = LoggerFactory.getLogger(SchedulingController.class);

	@Autowired
	SchedulingService schedulingService;

	@PostMapping("/assign")
	public ResponseEntity<Shift> assignShiftToEmployee(@RequestParam Long shiftId, @RequestParam Long employeeId) {

		logger.info("Manual shift assignment requested. Shift={}, Employee={}", shiftId, employeeId);

		Shift shift = schedulingService.assignShiftToEmployee(shiftId, employeeId);
		return ResponseEntity.ok(shift);
	}
	
	@PostMapping("/manual")
	public ResponseEntity<List<Shift>> schedule() {

		logger.info("Manual scheduling triggered via API");

		return ResponseEntity.ok(schedulingService.scheduleShifts());
	}
}