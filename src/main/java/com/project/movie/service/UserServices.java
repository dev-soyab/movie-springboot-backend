package com.project.movie.service;

import com.project.movie.dto.AdminResetPasswordDto;
import com.project.movie.dto.UserLoginDto;
import com.project.movie.dto.UserRegistrationDto;
import com.project.movie.dto.UserUpdateDto;
import com.project.movie.dto.UserBookingsResponseDto;
import com.project.movie.entity.User;

import java.util.List;

public interface UserServices {

	UserBookingsResponseDto getUserByUsername(String username);

	User getUserByUsernameEntity(String username);

	User registerUser(UserRegistrationDto userRegistrationDto);

	User loginUser(UserLoginDto userLoginDto);

	User getUserById(Integer id);

	User updateUser(int id, UserUpdateDto userUpdate);

	void deleteUser(int id);

	List<User> getAllUsers();

    void updatePassword(String username, String currentPassword, String newPassword);

    void updateUserPasswordByAdmin(int userId, AdminResetPasswordDto adminResetPasswordDto);

	void forgotPassword(String username);

	void resetPassword(
			String token,
			String newPassword
	);
}
