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
        Integer rooms = (Integer) resortRequest.get("rooms") != null ? ((Number) resortRequest.get("rooms")).intValue() : null;
        Double price = resortRequest.get("price") != null ? ((Number) resortRequest.get("price")).doubleValue() : null;
        String imageUrl = (String) resortRequest.get("imageUrl");
        Double rating = resortRequest.get("rating") != null ? ((Number) resortRequest.get("rating")).doubleValue() : 4.5;

        if (name == null || location == null || rooms == null || price == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing required fields"));
        }

        Resort newResort = new Resort(name, location, rooms, price, imageUrl, rating);
        Resort saved = resortRepository.save(newResort);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateResort(@PathVariable Long id, @RequestBody Map<String, Object> resortRequest) {
        String name = (String) resortRequest.get("name");
        String location = (String) resortRequest.get("location");
        Integer rooms = resortRequest.get("rooms") != null ? ((Number) resortRequest.get("rooms")).intValue() : null;
        Double price = resortRequest.get("price") != null ? ((Number) resortRequest.get("price")).doubleValue() : null;
        String imageUrl = (String) resortRequest.get("imageUrl");
        Double rating = resortRequest.get("rating") != null ? ((Number) resortRequest.get("rating")).doubleValue() : null;

        Optional<Resort> resortOpt = resortRepository.findById(id);
        if (resortOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Resort not found"));
        }

        Resort resort = resortOpt.get();
        if (name != null) resort.setName(name);
        if (location != null) resort.setLocation(location);
        if (rooms != null) resort.setRooms(rooms);
        if (price != null) resort.setPrice(price);
        if (imageUrl != null) resort.setImageUrl(imageUrl);
        if (rating != null) resort.setRating(rating);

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
