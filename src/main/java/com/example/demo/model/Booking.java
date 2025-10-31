package com.example.demo.model;



import jakarta.persistence.*;

@Entity
@Table(name = "bookings")
public class Booking {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Column(name = "email", nullable = false, length = 100)
    private String email;
    
    @Column(name = "seats", nullable = false, length = 255)
    private String seats;
    
    @Column(name = "rupees", nullable = false)
    private Integer rupees;
    
    @Column(name = "mobile", nullable = false, length = 15)
    private String mobile;
    
    @Column(name = "time", nullable = false, length = 20)
    private String time;
    
    @Column(name = "date", nullable = false, length = 20)
    private String date;
    
    @Column(name = "movie_name", nullable = false, length = 100)
    private String movieName;

    // Constructors
    public Booking() {}

    public Booking(String name, String email, String seats, Integer rupees, 
                  String mobile, String time, String date, String movieName) {
        this.name = name;
        this.email = email;
        this.seats = seats;
        this.rupees = rupees;
        this.mobile = mobile;
        this.time = time;
        this.date = date;
        this.movieName = movieName;
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getSeats() { return seats; }
    public void setSeats(String seats) { this.seats = seats; }
    
    public Integer getRupees() { return rupees; }
    public void setRupees(Integer rupees) { this.rupees = rupees; }
    
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    
    public String getMovieName() { return movieName; }
    public void setMovieName(String movieName) { this.movieName = movieName; }

    @Override
    public String toString() {
        return "Booking{id=" + id + ", movie='" + movieName + "', seats='" + seats + "', amount=" + rupees + "}";
    }
}