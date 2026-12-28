package com.resorthub.controller;

import com.resorthub.model.Location;
import com.resorthub.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/locations")
public class LocationController {

    @Autowired
    private LocationRepository locationRepository;

    @GetMapping
    public ResponseEntity<?> getAllLocations() {
        return ResponseEntity.ok(locationRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<?> createLocation(@RequestBody Map<String, Object> locationRequest) {
        String city = locationRequest.get("city") != null ? locationRequest.get("city").toString() : "";
        String state = locationRequest.get("state") != null ? locationRequest.get("state").toString() : "";
        String pin = locationRequest.get("pin") != null ? locationRequest.get("pin").toString() : "";

        if (city.isEmpty() || state.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing required fields"));
        }

        Location newLocation = new Location(city, state, pin);
        Location saved = locationRepository.save(newLocation);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateLocation(@PathVariable Long id, @RequestBody Map<String, Object> locationRequest) {
        Optional<Location> locOpt = locationRepository.findById(id);
        if (locOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Location not found"));
        }

        Location location = locOpt.get();
        if (locationRequest.get("city") != null) location.setCity(locationRequest.get("city").toString());
        if (locationRequest.get("state") != null) location.setState(locationRequest.get("state").toString());
        if (locationRequest.get("pin") != null) location.setPin(locationRequest.get("pin").toString());
        Location updated = locationRepository.save(location);

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLocation(@PathVariable Long id) {
        if (!locationRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Location not found"));
        }
        locationRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Location deleted successfully"));
    }
}
