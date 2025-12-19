package com.workforce.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import com.workforce.dto.LoginRequest;
import com.workforce.dto.JwtResponse;
import com.workforce.security.JwtTokenProvider;
import com.workforce.service.AvailabilityServiceImpl;

@RestController
@RequestMapping("/auth")
public class AuthController {

	 private static final Logger logger =
	            LoggerFactory.getLogger(AvailabilityServiceImpl.class);
	
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {

    	 try {
    	        Authentication authentication = authenticationManager.authenticate(
    	                new UsernamePasswordAuthenticationToken(
    	                        loginRequest.getUsername(),
    	                        loginRequest.getPassword()
    	                )
    	        );

    	        String token = jwtTokenProvider.generateToken(loginRequest.getUsername(), "ROLE_USER");
    	        return ResponseEntity.ok(new JwtResponse(token));

    	    } catch (Exception e) {
    	        e.printStackTrace(); // <-- Log full stacktrace
    	        logger.error("Exception {}",e);
    	        return ResponseEntity.status(500).body(e.getMessage());
    	    }
    }
}


