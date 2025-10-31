package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Booking;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {
    List<Booking> findByMovieNameAndDateAndTime(String movieName, String date, String time);

    List<Booking> findByEmail(String email);
    List<Booking> findByName(String name);
}