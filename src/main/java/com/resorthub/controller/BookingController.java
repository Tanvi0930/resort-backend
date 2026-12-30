package com.resorthub.controller;

import com.resorthub.model.Booking;
import com.resorthub.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        try {
            List<Booking> bookings = bookingRepository.findAll();
            return new ResponseEntity<>(bookings, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping
    public ResponseEntity<Booking> createBooking(@RequestBody Booking booking) {
        try {
            Booking _booking = new Booking(
                    booking.getResortName(),
                    booking.getGuestName(),
                    booking.getDate(),
                    booking.getStatus(),
                    booking.getAmount(),
                    booking.getCategory(),
                    booking.getPeopleCount(),
                    booking.getRoomsCount(),
                    booking.getLockersCount(),
                    booking.getServiceOptions());
            _booking.setBookingType(booking.getBookingType() == null || booking.getBookingType().isBlank() ? "Online" : booking.getBookingType());
            _booking.setRazorpayOrderId(booking.getRazorpayOrderId());
            _booking.setRazorpayPaymentId(booking.getRazorpayPaymentId());
            _booking.setRazorpaySignature(booking.getRazorpaySignature());
            _booking.setPaymentMethod(booking.getPaymentMethod());
            _booking.setPaymentStatus(booking.getPaymentStatus());
            return new ResponseEntity<>(bookingRepository.save(_booking), HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Booking> updateBooking(@PathVariable("id") long id, @RequestBody Booking booking) {
        Optional<Booking> bookingData = bookingRepository.findById(id);

        if (bookingData.isPresent()) {
            Booking _booking = bookingData.get();
            _booking.setResortName(booking.getResortName());
            _booking.setGuestName(booking.getGuestName());
            _booking.setDate(booking.getDate());
            _booking.setStatus(booking.getStatus());
            _booking.setAmount(booking.getAmount());
            _booking.setCategory(booking.getCategory());
            _booking.setPeopleCount(booking.getPeopleCount());
            _booking.setRoomsCount(booking.getRoomsCount());
            _booking.setLockersCount(booking.getLockersCount());
            _booking.setServiceOptions(booking.getServiceOptions());
            if (booking.getBookingType() != null && !booking.getBookingType().isBlank()) {
                _booking.setBookingType(booking.getBookingType());
            }
            if (booking.getRazorpayOrderId() != null) _booking.setRazorpayOrderId(booking.getRazorpayOrderId());
            if (booking.getRazorpayPaymentId() != null) _booking.setRazorpayPaymentId(booking.getRazorpayPaymentId());
            if (booking.getRazorpaySignature() != null) _booking.setRazorpaySignature(booking.getRazorpaySignature());
            if (booking.getPaymentMethod() != null) _booking.setPaymentMethod(booking.getPaymentMethod());
            if (booking.getPaymentStatus() != null) _booking.setPaymentStatus(booking.getPaymentStatus());
            return new ResponseEntity<>(bookingRepository.save(_booking), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteBooking(@PathVariable("id") long id) {
        try {
            bookingRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
