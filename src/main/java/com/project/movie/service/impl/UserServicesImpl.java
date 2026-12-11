package com.project.movie.service.impl;


import com.project.movie.dto.*;
import com.project.movie.entity.Booking;
import com.project.movie.entity.User;
import com.project.movie.repository.BookingRepository;
import com.project.movie.exceptions.ResourceNotFoundException;
import com.project.movie.repository.UserRepository;
import com.project.movie.service.UserServices;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.project.movie.entity.PasswordResetToken;
import com.project.movie.repository.PasswordResetTokenRepository;
import com.project.movie.service.EmailService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

import java.util.List;
import java.util.Optional;

@Service
public class UserServicesImpl implements UserServices {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;

    public UserServicesImpl(
            UserRepository userRepository,
            BookingRepository bookingRepository,
            PasswordEncoder passwordEncoder,
            PasswordResetTokenRepository passwordResetTokenRepository,
            EmailService emailService) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.emailService = emailService;
    }

    @Override
    public User registerUser(UserRegistrationDto userRegistrationDto) {
        // Check if the user already exists
        if (userRepository.findByUsernameOrEmail(userRegistrationDto.getUsername(), userRegistrationDto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("User with this email or username already exists");
        }

        // Create a new User entity and populate its fields
        User user = new User();

        // Set and encode the password
        if (userRegistrationDto.getPassword() != null && !userRegistrationDto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userRegistrationDto.getPassword()));
        } else {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        user.setUsername(userRegistrationDto.getUsername());
        user.setFirstName(userRegistrationDto.getFirstName());
        user.setEmail(userRegistrationDto.getEmail());
        user.setRole("USER");
        user.setLastName(userRegistrationDto.getLastName());

        return userRepository.save(user);
    }


    @Override
    public User loginUser(UserLoginDto userLoginDto) {
        Optional<User> userOpt = userRepository.findByUsernameOrEmail(userLoginDto.getUsernameOrEmail(), userLoginDto.getUsernameOrEmail());

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            if (passwordEncoder.matches(userLoginDto.getPassword(), user.getPassword())) {
                return user; // Login successful
            } else {
                throw new RuntimeException("Invalid credentials");
            }
        } 
        else {
            throw new RuntimeException("User not found with username or email: " + userLoginDto.getUsernameOrEmail());
        }
    }

    @Override
    public List<User> getAllUsers(){
    	return userRepository.findAll();
    }

    @Override
    public void updatePassword(String username, String currentPassword, String newPassword) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not Found!"));

        if (!passwordEncoder.matches(
                currentPassword,
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Current password is incorrect");
        }

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);
    }

    @Override
    public void updateUserPasswordByAdmin(int userId, AdminResetPasswordDto adminResetPasswordDto) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User with ID: " + userId + " doesn't exist!"));
        user.setPassword(passwordEncoder.encode(adminResetPasswordDto.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void forgotPassword(String username) {

        Optional<User> userOptional =
                userRepository.findByUsername(username);

        /*
         * Do not reveal whether the username exists.
         */
        if (userOptional.isEmpty()) {
            return;
        }

        User user = userOptional.get();

        /*
         * Remove previously generated reset tokens
         * for this user.
         */
        passwordResetTokenRepository.deleteAllByUser(user);

        /*
         * Generate a secure random token.
         */
        byte[] randomBytes = new byte[32];

        new SecureRandom().nextBytes(randomBytes);

        String resetToken =
                Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(randomBytes);

        String tokenHash = hashToken(resetToken);

        PasswordResetToken passwordResetToken =
                new PasswordResetToken(
                        tokenHash,
                        user,
                        LocalDateTime.now().plusMinutes(15)
                );

        passwordResetTokenRepository.save(passwordResetToken);

        emailService.sendPasswordResetEmail(
                user.getEmail(),
                user.getUsername(),
                resetToken
        );
    }

    @Override
    @Transactional
    public void resetPassword(
            String token,
            String newPassword) {

        String tokenHash = hashToken(token);

        PasswordResetToken resetToken =
                passwordResetTokenRepository
                        .findByTokenHashAndUsedFalse(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid or expired reset token"
                                )
                        );

        if (resetToken.getExpiryTime()
                .isBefore(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Invalid or expired reset token"
            );
        }

        User user = resetToken.getUser();

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);

        /*
         * Make the token unusable after successful reset.
         */
        resetToken.setUsed(true);

        passwordResetTokenRepository.save(resetToken);
    }

    @Override
    @Transactional(readOnly = true)
    public UserBookingsResponseDto getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        List<BookingResponseDto> bookings = bookingRepository.findAllByUser_UserId(user.getUserId())
                .stream()
                .map(this::toBookingResponse)
                .toList();

        return new UserBookingsResponseDto(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                bookings);
    }

    @Override
    public User getUserByUsernameEntity(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with username: " + username));
    }

    private BookingResponseDto toBookingResponse(Booking booking) {
        return new BookingResponseDto(
                booking.getBookingId(),
                booking.getBookingDate(),
                booking.getNumberOfTickets(),
                booking.getTotalPrice(),
                booking.getShowtimeId(),
                booking.getUserId());
    }

    @Override
    public User getUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Override
    public User updateUser(int id, UserUpdateDto userUpdate) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        existingUser.setUsername(userUpdate.username().trim());
        existingUser.setEmail(userUpdate.email().trim());
        existingUser.setRole(userUpdate.role().replaceFirst("(?i)^ROLE_", "").toUpperCase(java.util.Locale.ROOT));
        existingUser.setFirstName(userUpdate.firstName().trim());
        existingUser.setLastName(userUpdate.lastName().trim());

        return userRepository.save(existingUser);
    }

    @Override
    public void deleteUser(int id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        userRepository.deleteById(id);
    }

    private String hashToken(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash =
                    digest.digest(
                            token.getBytes(StandardCharsets.UTF_8)
                    );

            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                hexString.append(
                        String.format("%02x", b)
                );
            }

            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "Unable to generate token hash",
                    e
            );
        }
    }
	
}
