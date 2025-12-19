package com.workforce.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.workforce.entity.ThirdPartyApiLog;

public interface ThirdPartyApiLogRepository extends JpaRepository<ThirdPartyApiLog, Long> {
}
