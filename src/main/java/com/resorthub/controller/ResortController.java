package com.resorthub.controller;

import com.resorthub.model.Resort;
import com.resorthub.repository.ResortRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/resorts")
public class ResortController {

    @Autowired
    private ResortRepository resortRepository;

    @GetMapping
    public ResponseEntity<?> getAllResorts() {
        return ResponseEntity.ok(resortRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<?> createResort(@RequestBody Map<String, Object> resortRequest) {
        String name = (String) resortRequest.get("name");
        String location = (String) resortRequest.get("location");
        Integer rooms = (Integer) resortRequest.get("rooms") != null ? ((Number) resortRequest.get("rooms")).intValue()
                : null;
        Double price = resortRequest.get("price") != null ? ((Number) resortRequest.get("price")).doubleValue() : null;
        Double adultPrice = resortRequest.get("adultPrice") != null ? ((Number) resortRequest.get("adultPrice")).doubleValue() : null;
        Double childPrice = resortRequest.get("childPrice") != null ? ((Number) resortRequest.get("childPrice")).doubleValue() : null;
        if (price == null && adultPrice != null) price = adultPrice;

        String imageUrl = (String) resortRequest.get("imageUrl");
        Double rating = resortRequest.get("rating") != null ? ((Number) resortRequest.get("rating")).doubleValue()
                : 4.5;

        String contactNo = (String) resortRequest.get("contactNo");
        String email = (String) resortRequest.get("email");
        Integer lockerNo = resortRequest.get("lockerNo") != null ? ((Number) resortRequest.get("lockerNo")).intValue()
                : null;
        String serviceOption = (String) resortRequest.get("serviceOption");
        Boolean veg = resortRequest.get("veg") != null ? (Boolean) resortRequest.get("veg") : false;
        Boolean nonVeg = resortRequest.get("nonVeg") != null ? (Boolean) resortRequest.get("nonVeg") : false;
        Boolean breakfast = resortRequest.get("breakfast") != null ? (Boolean) resortRequest.get("breakfast") : false;
        Boolean breaksnacks = resortRequest.get("breaksnacks") != null ? (Boolean) resortRequest.get("breaksnacks")
                : false;
        String category = (String) resortRequest.get("category");
        String videoUrl = (String) resortRequest.get("videoUrl");

        if (name == null || location == null || rooms == null || price == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing required fields"));
        }

        Resort newResort = new Resort(name, location, rooms, price, imageUrl, rating,
                contactNo, email, lockerNo != null ? lockerNo : 0, serviceOption,
                veg, nonVeg, breakfast, breaksnacks, category);
        newResort.setVideoUrl(videoUrl);
        newResort.setAdultPrice(adultPrice != null ? adultPrice : price);
        newResort.setChildPrice(childPrice);
        Resort saved = resortRepository.save(newResort);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateResort(@PathVariable Long id, @RequestBody Map<String, Object> resortRequest) {
        String name = (String) resortRequest.get("name");
        String location = (String) resortRequest.get("location");
        Integer rooms = resortRequest.get("rooms") != null ? ((Number) resortRequest.get("rooms")).intValue() : null;
        Double price = resortRequest.get("price") != null ? ((Number) resortRequest.get("price")).doubleValue() : null;
        Double adultPrice = resortRequest.get("adultPrice") != null ? ((Number) resortRequest.get("adultPrice")).doubleValue() : null;
        Double childPrice = resortRequest.get("childPrice") != null ? ((Number) resortRequest.get("childPrice")).doubleValue() : null;
        String imageUrl = (String) resortRequest.get("imageUrl");
        Double rating = resortRequest.get("rating") != null ? ((Number) resortRequest.get("rating")).doubleValue()
                : null;

        String contactNo = (String) resortRequest.get("contactNo");
        String email = (String) resortRequest.get("email");
        Integer lockerNo = resortRequest.get("lockerNo") != null ? ((Number) resortRequest.get("lockerNo")).intValue()
                : null;
        String serviceOption = (String) resortRequest.get("serviceOption");
        Boolean veg = resortRequest.get("veg") != null ? (Boolean) resortRequest.get("veg") : null;
        Boolean nonVeg = resortRequest.get("nonVeg") != null ? (Boolean) resortRequest.get("nonVeg") : null;
        Boolean breakfast = resortRequest.get("breakfast") != null ? (Boolean) resortRequest.get("breakfast") : null;
        Boolean breaksnacks = resortRequest.get("breaksnacks") != null ? (Boolean) resortRequest.get("breaksnacks")
                : null;
        String category = (String) resortRequest.get("category");
        String videoUrl = (String) resortRequest.get("videoUrl");

        Optional<Resort> resortOpt = resortRepository.findById(id);
        if (resortOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Resort not found"));
        }

        Resort resort = resortOpt.get();
        if (name != null)
            resort.setName(name);
        if (location != null)
            resort.setLocation(location);
        if (rooms != null)
            resort.setRooms(rooms);
        if (price != null)
            resort.setPrice(price);
        if (adultPrice != null) {
            resort.setAdultPrice(adultPrice);
            resort.setPrice(adultPrice);
        }
        if (childPrice != null)
            resort.setChildPrice(childPrice);
        if (imageUrl != null)
            resort.setImageUrl(imageUrl);
        if (rating != null)
            resort.setRating(rating);
        if (contactNo != null)
            resort.setContactNo(contactNo);
        if (email != null)
            resort.setEmail(email);
        if (lockerNo != null)
            resort.setLockerNo(lockerNo);
        if (serviceOption != null)
            resort.setServiceOption(serviceOption);
        if (veg != null)
            resort.setVeg(veg);
        if (nonVeg != null)
            resort.setNonVeg(nonVeg);
        if (breakfast != null)
            resort.setBreakfast(breakfast);
        if (breaksnacks != null)
            resort.setBreaksnacks(breaksnacks);
        if (category != null)
            resort.setCategory(category);
        if (videoUrl != null)
            resort.setVideoUrl(videoUrl);

        Resort updated = resortRepository.save(resort);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteResort(@PathVariable Long id) {
        if (!resortRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Resort not found"));
        }
        resortRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Resort deleted successfully"));
    }
}
