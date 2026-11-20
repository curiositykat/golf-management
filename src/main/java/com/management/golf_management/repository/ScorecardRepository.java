package com.management.golf_management.repository;

import com.management.golf_management.model.dto.Scorecard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ScorecardRepository extends JpaRepository<Scorecard, Integer> {

    List<Scorecard> findAllByPlayer_IdAndCourse_IdOrderByDatePlayedDescIdDesc(
            Integer playerId, Integer courseId);

    Optional<Scorecard> findFirstByPlayer_IdAndCourse_IdOrderByDatePlayedDescIdDesc(
            Integer playerId, Integer courseId);
}
