package com.project.movie.service;

import com.project.movie.dto.BookingRequestDto;
import com.project.movie.dto.BookingResponseDto;

import java.util.List;

public interface BookingServices {

	List<BookingResponseDto> getAllBookings();

	BookingResponseDto getBookingById(int id, String username, boolean isAdmin);

	List<BookingResponseDto> getAllBookingsByUsername(String username);

	BookingResponseDto saveBooking(BookingRequestDto request, String username);

	void deleteBooking(int id, String username, boolean isAdmin);

}
