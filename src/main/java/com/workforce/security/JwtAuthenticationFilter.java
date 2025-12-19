package com.workforce.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.workforce.service.CustomUserDetailsService;

import io.jsonwebtoken.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
			String header = request.getHeader("Authorization");
			if (header != null && header.startsWith("Bearer ")) {
			    String token = header.substring(7);
			    if (tokenProvider.validateToken(token)) {
			        String username = tokenProvider.getUsernameFromJWT(token);
			        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
			        UsernamePasswordAuthenticationToken auth =
			            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
			        SecurityContextHolder.getContext().setAuthentication(auth);
			    }
			}
			filterChain.doFilter(request, response);
		} catch (Exception e) {
			logger.error("Exception {}",e);
		}
    }
}
