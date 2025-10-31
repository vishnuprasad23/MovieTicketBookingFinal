package com.example.demo.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.model.Booking;
import com.example.demo.repository.BookingRepository;

import java.util.List;
import java.util.ArrayList;

@Service
public class BookingService {
    
    @Autowired
    private BookingRepository bookingRepository;
    
    public List<Booking> getSameBookings(String movie, String date, String time) {
        return bookingRepository.findByMovieNameAndDateAndTime(movie, date, time);
    }
    
    public List<String> getBookedSeats(String movieName, String date, String time) {
        List<Booking> bookings = bookingRepository.findByMovieNameAndDateAndTime(movieName, date, time);
        List<String> bookedSeats = new ArrayList<>();
        
        for (Booking booking : bookings) {
            if (booking.getSeats() != null && !booking.getSeats().isEmpty()) {
                // Split comma-separated seats and add to list
                String[] seatsArray = booking.getSeats().split(",");
                for (String seat : seatsArray) {
                    bookedSeats.add(seat.trim());
                }
            }
        }
        return bookedSeats;
    }
    public Booking saveBooking(Booking booking) {
        return bookingRepository.save(booking);
    }
    
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
    
    public void deleteBooking(Integer id) {
        bookingRepository.deleteById(id);
    }
}
