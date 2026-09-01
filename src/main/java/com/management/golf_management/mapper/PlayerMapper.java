package com.management.golf_management.mapper;

import com.management.golf_management.model.dto.Player;
import com.management.golf_management.model.request.PlayerRegisterRequest;
import com.management.golf_management.model.request.PlayerUpdateRequest;
import com.management.golf_management.model.response.PlayerRegisterResponse;
import com.management.golf_management.model.response.PlayerRegistrationResponse;
import com.management.golf_management.utils.PlayerNormalizer;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Component
public class PlayerMapper {

    private final PlayerNormalizer normalizer;

    public PlayerMapper(PlayerNormalizer normalizer) {
        this.normalizer = normalizer;
    }


    public Player toEntity(PlayerRegisterRequest request) {

        Objects.requireNonNull(request, "PlayerRegisterRequest cannot be null");

        Player p = new Player();
        p.setFirstName(normalizer.name(request.getFirstName()));
        p.setLastName(normalizer.name(request.getLastName()));
        p.setEmail(normalizer.email(request.getEmail()));
        p.setPhone(normalizer.phone(request.getPhone()));
        p.setCountry(normalizer.optional(request.getCountry()));
        p.setGender(request.getGender() != null ? request.getGender() : p.getGender());
        return p;
    }

    public PlayerRegistrationResponse toRegistrationResponse(Player player) {
        Objects.requireNonNull(player, "Player cannot be null");

        return new PlayerRegistrationResponse("Player registered successfully", player.getCreatedAt());
    }

    public PlayerRegisterResponse toRegisterResponse(Player player) {

        Objects.requireNonNull(player, "Player cannot be null");

        PlayerRegisterResponse response = new PlayerRegisterResponse();
        response.setId(Long.valueOf(player.getId()));
        response.setFirstName(player.getFirstName());
        response.setLastName(player.getLastName());
        response.setEmail(player.getEmail());
        response.setSkillLevel(player.getSkillLevel());
        response.setHandicap(player.getHandicap());
        response.setState(player.getState());
        response.setCountry(player.getCountry());
        response.setRegisteredAt(player.getCreatedAt());
        return response;
    }

    public void updateEntity(PlayerUpdateRequest request, Player player) {
        Objects.requireNonNull(request, "PlayerUpdateRequest cannot be null");
        Objects.requireNonNull(player, "Player cannot be null");

        if (StringUtils.hasText(request.getFirstName())) player.setFirstName(normalizer.name(request.getFirstName()));
        if (StringUtils.hasText(request.getEmail())) player.setEmail(normalizer.email(request.getEmail()));
        if (StringUtils.hasText(request.getPhone())) player.setPhone(normalizer.phone(request.getPhone()));
        if (request.getSkillLevel() != null) player.setSkillLevel(request.getSkillLevel());
        if (request.getHandicap() != null) player.setHandicap(request.getHandicap());
        if (request.getGender() != null) player.setGender(request.getGender());
        if (request.getAge() != null) player.setAge(request.getAge());
        if (StringUtils.hasText(request.getState())) player.setState(normalizer.optional(request.getState()));
        if (StringUtils.hasText(request.getCountry())) player.setCountry(normalizer.optional(request.getCountry()));
    }

}

