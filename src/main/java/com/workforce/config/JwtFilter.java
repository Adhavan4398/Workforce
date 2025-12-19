package com.workforce.config;

import java.util.Collections;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.*;

@Component
public class JwtFilter extends OncePerRequestFilter {

	@Autowired
    JwtUtil jwtUtil;

    
    private static final Logger logger =
            LoggerFactory.getLogger(JwtFilter.class);
    
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) {
		try {
			String authHeader = request.getHeader("Authorization");

			if (authHeader != null && authHeader.startsWith("Bearer ")) {
				String token = authHeader.substring(7);

				if (jwtUtil.validateToken(token)) {
					String username = jwtUtil.extractUsername(token);

					UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(username, null,
							Collections.emptyList());

					SecurityContextHolder.getContext().setAuthentication(auth);
				}
			}

			filterChain.doFilter(request, response);

		}catch(Exception e) {
			logger.error("Exception in JwtFilter {}",e);
		}
    }
}

