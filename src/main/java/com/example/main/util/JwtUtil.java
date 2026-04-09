package com.example.main.util;

import java.util.Date;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Component
public class JwtUtil {

	static long EXPIRE_TIME = 1000 * 60 * 1;// one minute
	String secretKey = "hellohellohellohellohelloqwertyuiopasdfghjklzxcvbnm";

	// SecretKey secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
	public String generateTocken(String username) {

		return Jwts.builder().setSubject(username) // this is subject
				.setIssuedAt(new Date()) // created time
				.setExpiration(new Date(System.currentTimeMillis() + EXPIRE_TIME)) // expire time
				.signWith(SignatureAlgorithm.HS256, secretKey) // create a secret key
				// .signWith(secretKey)
				.compact();
	}

	// method that extract the username from the token
	public String extractUsername(String token) {
		Claims body = Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token).getBody();
		return body.getSubject();
	}

	// this method just will check the username from the token
	// and username from the userdetais (from Db) is same or not
	// and also check the token expiration

	public boolean validateToken(String username, UserDetails userdetails, String token) {
		return username.equals(userdetails.getUsername()) && !isTokenExpired(token);
	}

	//just check the token expired or not
	private boolean isTokenExpired(String token) {
		Claims body = Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token).getBody();

		return body.getExpiration().before(new Date());

	}

}
