package com.management.golf_management.service;

import com.management.golf_management.exception.DuplicateRegistrationException;
import com.management.golf_management.exception.PlayerNotFoundException;
import com.management.golf_management.exception.UserNotFoundException;
import com.management.golf_management.mapper.PlayerMapper;
import com.management.golf_management.model.dto.Player;
import com.management.golf_management.model.request.PlayerRegisterRequest;
import com.management.golf_management.model.request.PlayerUpdateRequest;
import com.management.golf_management.model.response.PlayerRegisterResponse;
import com.management.golf_management.model.response.PlayerRegistrationResponse;
import com.management.golf_management.repository.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Service
@Transactional
public class PlayerService {

    private final PlayerRepository playerRepository;

    private final PlayerMapper playerMapper;

    public PlayerService(PlayerRepository playerRepository, PlayerMapper playerMapper) {
        this.playerRepository = playerRepository;
        this.playerMapper = playerMapper;
    }

    public PlayerRegistrationResponse registerPlayer(PlayerRegisterRequest request){
        validateUniqueConstraints(request);

        Player player = playerMapper.toEntity(request);
        Player savedPlayer = playerRepository.save(player);

        return playerMapper.toRegistrationResponse(savedPlayer);
    }

    @Transactional(readOnly = true)
    public PlayerRegisterResponse getPlayer(String lastName, String email) {
        Player player = playerRepository.findByLastNameAndEmail(lastName, email)
                .orElseThrow(() -> new UserNotFoundException(
                        "User not found with last name and email: " + lastName + ", " + email));

        return playerMapper.toRegisterResponse(player);
    }

    public void deletePlayer(Integer playerId) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new PlayerNotFoundException(playerId));

        playerRepository.delete(player);
    }

    public PlayerRegisterResponse updatePlayer(String lastName, String email, PlayerUpdateRequest request) {
        Player player = playerRepository.findByLastNameAndEmail(lastName, email)
                .orElseThrow(() -> new UserNotFoundException(
                        "User not found with last name and email: " + lastName + ", " + email));

        validateUpdateUniqueConstraints(request, player);
        playerMapper.updateEntity(request, player);

        return playerMapper.toRegisterResponse(playerRepository.save(player));
    }

    private void validateUniqueConstraints(PlayerRegisterRequest request){
        if (playerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateRegistrationException("Email already exists, Please use a different email");
        }
        if (playerRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateRegistrationException("Phone already registered,  Please use a different phone");
        }
    }

    private void validateUpdateUniqueConstraints(PlayerUpdateRequest request, Player player) {
        if (StringUtils.hasText(request.getEmail())) {
            String updatedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
            if (!updatedEmail.equals(player.getEmail()) && playerRepository.existsByEmail(updatedEmail)) {
                throw new DuplicateRegistrationException("Email already exists, Please use a different email");
            }
        }
        if (StringUtils.hasText(request.getPhone()) && !request.getPhone().equals(player.getPhone())
                && playerRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateRegistrationException("Phone already registered, Please use a different phone");
        }
    }
}
