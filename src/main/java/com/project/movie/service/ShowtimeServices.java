package com.project.movie.service;

import com.project.movie.entity.Showtime;

import java.util.List;


public interface ShowtimeServices {

	void deleteShowtime(Integer id);

	Showtime updateShowtime(Integer id, Showtime showtimeDetails);

	Showtime saveShowtime(Showtime showtime);

	Showtime getShowtimeById(Integer id);

	List<Showtime> getAllShowtimes();

}
