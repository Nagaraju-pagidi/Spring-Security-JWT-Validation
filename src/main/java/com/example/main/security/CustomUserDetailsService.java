package com.example.main.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import com.example.main.repo.UserRepo;

@Component
public class CustomUserDetailsService  implements UserDetailsService{
	
	@Autowired
	private UserRepo repo;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		return  repo.findByUsername(username).orElseThrow( ()-> new UsernameNotFoundException("user not found"));
		
//		return org.springframework.security.core.userdetails.User
//				.builder()
//				.username(dbUser.getUsername())
//				.password(dbUser.getPassword())
//				.authorities(dbUser.getRole())
//				.build();
	}

}
