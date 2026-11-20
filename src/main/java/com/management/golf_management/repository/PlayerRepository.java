package com.management.golf_management.repository;

import com.management.golf_management.model.dto.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Integer> {
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    Optional<Player> findByLastNameAndEmail(String lastName, String email);
}
