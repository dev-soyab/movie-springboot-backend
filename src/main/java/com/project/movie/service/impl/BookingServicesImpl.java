package com.project.movie.service.impl;

import com.project.movie.dto.BookingRequestDto;
import com.project.movie.dto.BookingResponseDto;
import com.project.movie.entity.Booking;
import com.project.movie.entity.Showtime;
import com.project.movie.entity.User;
import com.project.movie.exceptions.ResourceNotFoundException;
import com.project.movie.repository.BookingRepository;
import com.project.movie.repository.ShowtimeRepository;
import com.project.movie.repository.UserRepository;
import com.project.movie.service.BookingServices;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;


@Service
public class BookingServicesImpl implements BookingServices {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ShowtimeRepository showtimeRepository;

    public BookingServicesImpl(BookingRepository bookingRepository, UserRepository userRepository, ShowtimeRepository showtimeRepository){
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.showtimeRepository = showtimeRepository;
    }

	@Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::toBookingResponse)
                .toList();
    }

	@Override
    @Transactional(readOnly = true)
    public BookingResponseDto getBookingById(int id, String username, boolean isAdmin) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
        ensureCanAccess(booking, username, isAdmin);
        return toBookingResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getAllBookingsByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
        return bookingRepository.findAllByUser_UserId(user.getUserId()).stream()
                .map(this::toBookingResponse)
                .toList();
    }

    @Override
    @Transactional
    public BookingResponseDto saveBooking(BookingRequestDto request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

		Showtime showtime = showtimeRepository.findByIdForUpdate(request.showtimeId()).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Showtime not found with id: "
                                + request.showtimeId()
                ));
        if (showtime.getSeatsLeft() < request.numberOfTickets()) {
            throw new IllegalStateException("Not enough seats available");
        }

        showtime.setSeatsLeft(showtime.getSeatsLeft() - request.numberOfTickets());
        showtimeRepository.save(showtime);
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShowtime(showtime);
        booking.setBookingDate(LocalDate.now());
        booking.setNumberOfTickets(request.numberOfTickets());
        booking.setTotalPrice(request.numberOfTickets() * 500);
        return toBookingResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public void deleteBooking(int id, String username, boolean isAdmin) {
        Booking booking = bookingRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
        ensureCanAccess(booking, username, isAdmin);
        Showtime showtime = showtimeRepository.findByIdForUpdate(booking.getShowtimeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Showtime not found with id: " + booking.getShowtimeId()));
        showtime.setSeatsLeft(showtime.getSeatsLeft() + booking.getNumberOfTickets());
        showtimeRepository.save(showtime);
        bookingRepository.delete(booking);
    }

    private void ensureCanAccess(Booking booking, String username, boolean isAdmin) {
        if (!isAdmin && (booking.getUser() == null
                || !Objects.equals(username, booking.getUser().getUsername()))) {
            throw new AccessDeniedException("You do not have access to this booking");
        }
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
    
}
