package com.example.demo.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.Booking;

import com.example.demo.repository.UserRepository;
import com.example.demo.service.BookingService;
import com.example.demo.service.EmailService;

import java.util.List;
import java.util.Arrays;

@Controller
public class AppController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private BookingService bookingService;
    @Autowired
    private EmailService emailService;

    
    private String currentMovieName;
    private String currentTime;
    private String currentDate;
    private String currentUserName;
    private String currentUserEmail;
    private String currentUserMobile;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("pageTitle", "Home - Movie Booking");
        return "home";
    }

    @GetMapping("/home")
    public String homePage(Model model) {
        model.addAttribute("pageTitle", "Home - Movie Booking");
        return "home";
    }

  

    
    @GetMapping("/movies")
    public String showMovies(Model model) {
        List<String> movies = Arrays.asList("MERSAL", "NAISEKER", "LEGENT");
        model.addAttribute("movies", movies);
        model.addAttribute("pageTitle", "Movies - Movie Booking");
        return "movies";
    }

    @GetMapping("/movie-details")
    public String showMovieDetails(@RequestParam String movie, Model model) {
        model.addAttribute("movie", movie);
        model.addAttribute("pageTitle", movie + " - Movie Details");
        
        return switch (movie.toUpperCase()) {
            case "LEGENT" -> "legentDTLS";
            case "NAISEKER" -> "naaisekarDTLS";
            case "MERSAL" -> "merasalDTLS";
            default -> "movies";
        };
    }

    @GetMapping("/book-now")
    public String showBookingForm(@RequestParam(required = false) String movie, Model model) {
        List<String> movies = Arrays.asList("MERSAL", "NAISEKER", "LEGENT");
        List<String> showtimes = Arrays.asList("10:00 AM", "1:00 PM", "4:00 PM", "7:00 PM");
        
        model.addAttribute("movies", movies);
        model.addAttribute("showtimes", showtimes);
        model.addAttribute("pageTitle", "Book Tickets - Movie Booking");
        
        if (movie != null && !movie.trim().isEmpty()) {
            model.addAttribute("selectedMovie", movie);
        }
        
        return "booking"; // Make sure this matches your HTML file name
    }
    @PostMapping("/booking-details")
    public String processBookingDetails(@RequestParam String movie,
                                      @RequestParam String showtime,
                                      @RequestParam String showDate,
                                      @RequestParam String name,
                                      @RequestParam String email,
                                      @RequestParam String phone,
                                      Model model) {
        
        this.currentMovieName = movie;
        this.currentTime = showtime;
        this.currentDate = showDate;
        this.currentUserName = name;
        this.currentUserEmail = email;
        this.currentUserMobile = phone;

        List<String> bookedSeats = bookingService.getBookedSeats(movie, showDate, showtime);
        
        List<String> rows = Arrays.asList("A", "B", "C", "D", "E");
        
        model.addAttribute("movieName", movie);
        model.addAttribute("time", showtime);
        model.addAttribute("date", showDate);
        model.addAttribute("bookedSeats", bookedSeats);
        model.addAttribute("rows", rows);
        model.addAttribute("pageTitle", "Select Seats - " + movie);
        
        return "seatselection";
    }
 
    @PostMapping("/confirm-booking")
    public String confirmBooking(@RequestParam String selectedSeats, Model model) {
        if (selectedSeats == null || selectedSeats.trim().isEmpty()) {
            model.addAttribute("error", "Please select at least one seat!");
            return "seatselection";
        }
        
        int pricePerSeat = 150;
        int totalPrice = calculateTotalPrice(selectedSeats, pricePerSeat);
        int seatCount = selectedSeats.split(",").length;
        
        Booking booking = new Booking(
            currentUserName, 
            currentUserEmail, 
            selectedSeats, 
            totalPrice,
            currentUserMobile, 
            currentTime, 
            currentDate, 
            currentMovieName
        );
        
        Booking savedBooking = bookingService.saveBooking(booking);

        // Email sending with detailed error handling
        boolean emailSent = false;
        String emailError = null;
        
        try {
            System.out.println("=== Starting Email Process ===");
            System.out.println("To: " + currentUserEmail);
            System.out.println("Movie: " + currentMovieName);
            
            emailService.sendBookingConfirmationEmail(
                currentUserEmail,
                currentUserName,
                currentMovieName,
                selectedSeats,
                currentTime,
                currentDate,
                totalPrice,
                seatCount
            );
            emailSent = true;
            System.out.println("=== Email Process Completed Successfully ===");
            
        } catch (Exception e) {
            emailSent = false;
            emailError = "Email failed: " + e.getMessage();
            System.err.println("=== Email Process Failed ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }

        // Prepare confirmation data
        model.addAttribute("booking", savedBooking);
        model.addAttribute("movieName", currentMovieName);
        model.addAttribute("seats", selectedSeats);
        model.addAttribute("seatCount", seatCount); 
        model.addAttribute("time", currentTime);
        model.addAttribute("date", currentDate);
        model.addAttribute("price", totalPrice);
        model.addAttribute("customerName", currentUserName);
        model.addAttribute("customerEmail", currentUserEmail);
        model.addAttribute("emailSent", emailSent);
        model.addAttribute("emailError", emailError);
        model.addAttribute("pageTitle", "Booking Confirmed");
        
        return "BookingSuccess";
    }
    // ===== BOOKING MANAGEMENT =====
    @GetMapping("/bookings")
    public String showAllBookings(Model model) {
        List<Booking> allBookings = bookingService.getAllBookings();
        
        model.addAttribute("allBookings", allBookings);
        model.addAttribute("totalBookings", allBookings.size());
        
        int total = 0;
        for (Booking booking : allBookings) {
            total += booking.getRupees();
        }
        model.addAttribute("totalRevenue", total);
        
        model.addAttribute("pageTitle", "Booking History");
        return "BookingHistory";
    }

    @PostMapping("/bookings/{id}/delete")
    public String deleteBooking(@PathVariable Integer id) {
        bookingService.deleteBooking(id);
        return "redirect:/bookings";
    }

 


    private int calculateTotalPrice(String selectedSeats, int pricePerSeat) {
        if (selectedSeats != null && !selectedSeats.trim().isEmpty()) {
            String[] seatsArray = selectedSeats.split(",");
            return seatsArray.length * pricePerSeat;
        }
        return 0;
    }
}