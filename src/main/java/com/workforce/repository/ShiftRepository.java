package com.workforce.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.workforce.entity.Employee;
import com.workforce.entity.Shift;

public interface ShiftRepository extends JpaRepository<Shift, Long> {
	
	@Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END " +
	           "FROM Shift s " +
	           "WHERE s.assignedEmployee = :employee " +
	           "AND s.startTime < :newEnd " +
	           "AND s.endTime > :newStart")
	    boolean existsOverlappingShift(@Param("employee") Employee employee,
	                                   @Param("newStart") LocalDateTime newStart,
	                                   @Param("newEnd") LocalDateTime newEnd);
	
}
