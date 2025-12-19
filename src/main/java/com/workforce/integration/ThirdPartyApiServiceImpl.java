package com.workforce.integration;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.workforce.entity.Shift;
import com.workforce.entity.ThirdPartyApiLog;
import com.workforce.repository.ThirdPartyApiLogRepository;

import java.time.LocalDateTime;

@Service
public class ThirdPartyApiServiceImpl implements ThirdPartyApiService {

    private static final Logger logger =
            LoggerFactory.getLogger(ThirdPartyApiServiceImpl.class);
    
    private final RestTemplate restTemplate;
    private final ThirdPartyApiLogRepository logRepository;

    public ThirdPartyApiServiceImpl(ThirdPartyApiLogRepository logRepository) {
        this.restTemplate = new RestTemplate();
        this.logRepository = logRepository;
    }

    @Override
    public void notifyShiftAssignment(Shift shift) {
		try {
			ThirdPartyApiLog log = new ThirdPartyApiLog();
			log.setApiName("HR_SYSTEM");
			log.setEndpoint("https://mock-hr-system/api/notify-shift");
			log.setStartTime(LocalDateTime.now());

			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_JSON);

				String requestPayload = "{ \"shiftId\": " + shift.getId() + ", \"employeeId\": "
						+ shift.getAssignedEmployee().getId() + " }";

				HttpEntity<String> entity = new HttpEntity<>(requestPayload, headers);

				ResponseEntity<String> response = restTemplate.postForEntity("https://mock-hr-system/api/notify-shift",
						entity, String.class);

				log.setRequestPayload(requestPayload);
				log.setResponsePayload(response.getBody());
				log.setHttpStatus(response.getStatusCodeValue());
				log.setSuccess(true);

			} catch (Exception ex) {

				log.setSuccess(false);
				log.setErrorMessage(ex.getMessage());

			} finally {

				log.setEndTime(LocalDateTime.now());
				log.setDurationMs(java.time.Duration.between(log.getStartTime(), log.getEndTime()).toMillis());

				logRepository.save(log);
			}
		}catch (Exception e) {
			logger.error("Exception While storing Third party Log {}"+e);
		}
    }
}
