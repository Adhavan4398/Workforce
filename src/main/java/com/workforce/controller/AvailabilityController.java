package com.workforce.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.workforce.entity.Availability;
import com.workforce.service.AvailabilityService;

@RestController
@RequestMapping("/api/availability")
public class AvailabilityController {

	@Autowired
    AvailabilityService availabilityService;

    @PostMapping
    public Availability create(@RequestBody Availability availability) {
        return availabilityService.create(availability);
    }

    @GetMapping("/employee/{employeeId}")
    public List<Availability> getByEmployee(@PathVariable Long employeeId) {
        return availabilityService.getByEmployee(employeeId);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        availabilityService.delete(id);
    }
}
