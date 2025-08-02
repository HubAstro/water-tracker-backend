package com.example.water_tracker.controller;

import com.example.water_tracker.model.User;
import com.example.water_tracker.model.WaterIntake;
import com.example.water_tracker.repository.UserRepository;
import com.example.water_tracker.repository.WaterIntakeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

// DTO for Add/Update Request
class IntakeRequest {
    private int quantity;
    // Getter and Setter
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}

@RestController
@RequestMapping("/api/water") // Base path for water intake actions
public class WaterIntakeRestController {

    @Autowired
    private WaterIntakeRepository intakeRepository;
    @Autowired
    private UserRepository userRepository;

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName());
    }

    @PostMapping
    public ResponseEntity<?> addIntake(@RequestBody IntakeRequest intakeRequest, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        if (intakeRepository.findByUserAndDate(user, LocalDate.now()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Intake for today already logged."));
        }
        WaterIntake newIntake = new WaterIntake(intakeRequest.getQuantity(), LocalDate.now(), LocalDateTime.now(), user);
        return ResponseEntity.ok(intakeRepository.save(newIntake));
    }

    @GetMapping
    public ResponseEntity<Page<WaterIntake>> getIntakes(Authentication authentication, Pageable pageable) {
        User user = getAuthenticatedUser(authentication);
        return ResponseEntity.ok(intakeRepository.findAllByUserOrderByDateDesc(user, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WaterIntake> updateIntake(@PathVariable Long id, @RequestBody IntakeRequest intakeRequest, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        Optional<WaterIntake> existing = intakeRepository.findById(id);
        if (existing.isEmpty() || !existing.get().getUser().getId().equals(user.getId())) {
            return ResponseEntity.notFound().build();
        }
        WaterIntake toUpdate = existing.get();
        toUpdate.setQuantity(intakeRequest.getQuantity());
        return ResponseEntity.ok(intakeRepository.save(toUpdate));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteIntake(@PathVariable Long id, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        Optional<WaterIntake> intake = intakeRepository.findById(id);
        if (intake.isPresent() && intake.get().getUser().getId().equals(user.getId())) {
            intakeRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/difference")
    public ResponseEntity<?> getDifference(@RequestParam String startDate, @RequestParam String endDate, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        int total = intakeRepository.findByUserAndDateBetweenOrderByDateDesc(user, LocalDate.parse(startDate), LocalDate.parse(endDate), Pageable.unpaged())
                .stream().mapToInt(WaterIntake::getQuantity).sum();
        return ResponseEntity.ok(Map.of("totalIntake", total));
    }
}