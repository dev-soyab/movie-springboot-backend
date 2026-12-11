package com.project.movie.controller;

import com.project.movie.dto.BookingRequestDto;
import com.project.movie.dto.BookingResponseDto;
import com.project.movie.service.BookingServices;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;


@RestController
@RequestMapping(path="/api/bookings")
public class BookingController {

    private final BookingServices bookingService;

    public BookingController(BookingServices bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public List<BookingResponseDto> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @GetMapping("/userbookings")
    public ResponseEntity<List<BookingResponseDto>> getAllBookingByUser(Authentication authentication){
        String username = authentication.getName();
        return ResponseEntity.ok(bookingService.getAllBookingsByUsername(username));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDto> getBookingById(
            @PathVariable int id,
            Authentication authentication) {
        BookingResponseDto booking = bookingService.getBookingById(
                id,
                authentication.getName(),
                isAdmin(authentication));
        return ResponseEntity.ok(booking);
    }

    @PostMapping
    public ResponseEntity<BookingResponseDto> createBooking(
            @Valid @RequestBody BookingRequestDto request,
            Authentication authentication) {
        BookingResponseDto savedBooking =
                bookingService.saveBooking(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBooking);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBooking(
            @PathVariable int id,
            Authentication authentication) {
        bookingService.deleteBooking(
                id,
                authentication.getName(),
                isAdmin(authentication));
        return new ResponseEntity<String>("Booking with ID: " + id + " Deleted!",HttpStatus.OK);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }
    
}
