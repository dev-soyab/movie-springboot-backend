package com.project.movie.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BookingRequestDto(
        @NotNull @Positive Integer showtimeId,
        @NotNull @Positive Integer numberOfTickets) {
}
