package com.example.main.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.main.entity.Role;
import com.example.main.entity.User;
import com.example.main.repo.UserRepo;
import com.example.main.service.UserService;

@RestController
@RequestMapping("/user")
public class UserController {

    private final PasswordEncoder encoder;
    private final UserRepo userRepo;
	
	@Autowired
	private UserService service;

    UserController(UserRepo userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }
	
	@PostMapping("/create")
	//@PreAuthorize("hasAuthority('WEATHER_WRITE')")
	public User createUser(@RequestBody User user) {
		user.setRole(Role.ADMIN);
		return service.createUser(user);
	}
	
	@PostMapping("/getUser")
	@PostAuthorize("returnObject.username == authentication.name")
	public User getByName(@RequestBody String username) {
		System.out.println(username);
		return service.findUserByname(username);
	}
	
	@GetMapping("/test")
	@PreAuthorize("hasAnyRole('ADMIN','USER')")
	public String testingApi() {
		return "working well - user, admin";
	}
	
	@DeleteMapping("/delete")
	@PreAuthorize("hasRole('ADMIN')")
	public String testdelete() {
		return "deleted something from admin only";
	}
}
