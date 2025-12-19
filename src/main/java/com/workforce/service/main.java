package com.workforce.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class main {

	public static void main(String[] args) {
		// TODO Auto-generated method stub


		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		String encodedPassword = encoder.encode("admin123");
		System.out.println(encodedPassword);
	}

}
