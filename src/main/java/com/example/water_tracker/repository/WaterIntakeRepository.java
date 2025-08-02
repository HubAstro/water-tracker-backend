package com.example.water_tracker.repository;

import com.example.water_tracker.model.User;
import com.example.water_tracker.model.WaterIntake;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface WaterIntakeRepository extends JpaRepository<WaterIntake, Long> {

    // One entry per user per day
    Optional<WaterIntake> findByUserAndDate(User user, LocalDate date);

    // Pagination by user
    Page<WaterIntake> findAllByUserOrderByDateDesc(User user, Pageable pageable);

    // Sum or list of entries between two dates
    Page<WaterIntake> findByUserAndDateBetweenOrderByDateDesc(User user, LocalDate start, LocalDate end, Pageable pageable);
}
