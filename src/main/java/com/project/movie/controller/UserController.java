package com.project.movie.controller;

import com.project.movie.dto.*;
import com.project.movie.entity.User;
import com.project.movie.security.JwtService;
import com.project.movie.service.UserServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class UserController {
	
	private final AuthenticationManager authenticationManager;
    private final UserServices userService;
    private final JwtService jwtService;

    public UserController( UserServices userService, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }
	

	@PostMapping("/register")
    public ResponseEntity<String> registerUser(
            @Valid @RequestBody UserRegistrationDto userRegistrationDTO) {
        userService.registerUser(userRegistrationDTO);
        return new ResponseEntity<>("User registered successfully", HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @RequestBody UserLoginDto userLoginDto) {

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    userLoginDto.getUsernameOrEmail(),
                                    userLoginDto.getPassword()
                            )
                    );

            String username = authentication.getName();

            String jwtToken = jwtService.generateToken((UserDetails) authentication.getPrincipal());

            User user = userService.getUserByUsernameEntity(username);

            Map<String, String> response = new HashMap<>();

            response.put("token", jwtToken);

            if (user.getRole().replaceFirst("(?i)^ROLE_", "").equalsIgnoreCase("ADMIN")) {
                response.put("redirectUrl", "/admin-dashboard");
            } else {
                response.put("redirectUrl", "/user-dashboard");
            }

            response.put("userId", String.valueOf(user.getUserId()));
            response.put("username", user.getUsername());
            response.put("firstName", user.getFirstName());
            response.put("lastName", user.getLastName());

            return ResponseEntity.ok(response);

        } catch (AuthenticationException e) {

            Map<String, String> response = new HashMap<>();
            response.put("error", "Invalid username or password");

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(response);
        }
    }

    @PatchMapping("/password")
    public ResponseEntity<String> changePassword(@Valid @RequestBody ChangePasswordDto changePasswordDto, Authentication authentication){
        String username = authentication.getName();

        userService.updatePassword(username, changePasswordDto.getCurrentPassword(), changePasswordDto.getNewPassword());

        return ResponseEntity.ok("Password has been updated!");
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @Valid @RequestBody ForgotPasswordDto forgotPasswordDto) {

        userService.forgotPassword(
                forgotPasswordDto.getUsername()
        );

        return ResponseEntity.ok(
                "If an account exists for this username, " +
                        "a password reset link has been sent."
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @Valid @RequestBody ResetPasswordDto resetPasswordDto) {

        userService.resetPassword(
                resetPasswordDto.getToken(),
                resetPasswordDto.getNewPassword()
        );

        return ResponseEntity.ok(
                "Password has been reset successfully."
        );
    }


    @PatchMapping("/admin/users/{userId}/password")
    public ResponseEntity<String> resetUserPasswordByAdmin(@Valid @RequestBody AdminResetPasswordDto adminResetPasswordDto, @PathVariable int userId){
        userService.updateUserPasswordByAdmin(userId, adminResetPasswordDto);

        return ResponseEntity.ok("Password has been updated!");
    }
	
    @GetMapping("/all")
    public ResponseEntity<List<User>> getAllUser(){
    	return ResponseEntity.ok(userService.getAllUsers());
    }
    
    @GetMapping("/username/{username}")
    public ResponseEntity<UserBookingsResponseDto> getUserByUsername(@PathVariable String username, Authentication authentication) {
        String loggedInUsername = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream().anyMatch( authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        if(!isAdmin && !loggedInUsername.equals(username) ) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        UserBookingsResponseDto user = userService.getUserByUsername(username);
        return ResponseEntity.status(HttpStatus.OK).body(user);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<User> getUserById(@PathVariable int id) {
        User user = userService.getUserById(id);
        return user != null ? ResponseEntity.ok(user) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(
            @PathVariable int id,
            @Valid @RequestBody UserUpdateDto userUpdate) {
        userService.updateUser(id, userUpdate);
        return ResponseEntity.ok("User Updated with ID: " + id);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable int id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("User Deleted with ID: " + id);
    }
}
