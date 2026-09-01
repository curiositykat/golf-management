package com.management.golf_management.mapper;

import com.management.golf_management.model.dto.Player;
import com.management.golf_management.model.request.PlayerUpdateRequest;
import com.management.golf_management.model.response.PlayerRegisterResponse;
import com.management.golf_management.utils.PlayerNormalizer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerMapperTest {

    private final PlayerMapper playerMapper = new PlayerMapper(new PlayerNormalizer());

    @Test
    void updateEntity_emptyStringsAreIgnoredWhileSuppliedValuesAreApplied() {
        Player player = new Player();
        player.setFirstName("John");
        player.setEmail("john.doe@example.com");
        player.setPhone("+12345678901");
        player.setState("CA");
        player.setCountry("Canada");
        PlayerUpdateRequest request = new PlayerUpdateRequest();
        request.setFirstName("");
        request.setEmail("");
        request.setPhone("");
        request.setState("");
        request.setCountry("USA");

        playerMapper.updateEntity(request, player);

        assertEquals("John", player.getFirstName());
        assertEquals("john.doe@example.com", player.getEmail());
        assertEquals("+12345678901", player.getPhone());
        assertEquals("CA", player.getState());
        assertEquals("USA", player.getCountry());
    }

    @Test
    void toRegisterResponse_includesPlayerLocationAndHandicap() {
        Player player = new Player();
        player.setId(1);
        player.setHandicap(new BigDecimal("10.0"));
        player.setState("CA");
        player.setCountry("USA");

        PlayerRegisterResponse response = playerMapper.toRegisterResponse(player);

        assertEquals(new BigDecimal("10.0"), response.getHandicap());
        assertEquals("CA", response.getState());
        assertEquals("USA", response.getCountry());
    }
}
