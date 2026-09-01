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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Timestamp;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PlayerServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private PlayerMapper playerMapper;

    @InjectMocks
    private PlayerService playerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private PlayerRegisterRequest sampleRequest() {
        return new PlayerRegisterRequest(
                "John",
                "Doe",
                "john.doe@example.com",
                "+12345678901",
                null,
                "USA"
        );
    }

    @Test
    void registerPlayer_successful() {
        PlayerRegisterRequest req = sampleRequest();

        when(playerRepository.existsByEmail(req.getEmail())).thenReturn(false);
        when(playerRepository.existsByPhone(req.getPhone())).thenReturn(false);

        Player entity = new Player();
        entity.setFirstName("John");
        entity.setLastName("Doe");
        entity.setEmail(req.getEmail());

        when(playerMapper.toEntity(req)).thenReturn(entity);

        Player saved = new Player();
        saved.setId(1);
        saved.setFirstName("John");
        saved.setLastName("Doe");
        saved.setEmail(req.getEmail());
        saved.setCreatedAt(new Timestamp(0));

        when(playerRepository.save(entity)).thenReturn(saved);

        PlayerRegistrationResponse expectedResponse = new PlayerRegistrationResponse(
                "Player registered successfully", saved.getCreatedAt());

        when(playerMapper.toRegistrationResponse(saved)).thenReturn(expectedResponse);

        PlayerRegistrationResponse actual = playerService.registerPlayer(req);

        assertNotNull(actual);
        assertEquals(expectedResponse.getMessage(), actual.getMessage());
        assertEquals(expectedResponse.getRegisteredAt(), actual.getRegisteredAt());

        verify(playerRepository).existsByEmail(req.getEmail());
        verify(playerRepository).existsByPhone(req.getPhone());
        verify(playerMapper).toEntity(req);
        verify(playerRepository).save(entity);
        verify(playerMapper).toRegistrationResponse(saved);
    }

    @Test
    void registerPlayer_duplicateEmail_throws() {
        PlayerRegisterRequest req = sampleRequest();

        when(playerRepository.existsByEmail(req.getEmail())).thenReturn(true);

        DuplicateRegistrationException ex = assertThrows(DuplicateRegistrationException.class,
                () -> playerService.registerPlayer(req));

        assertTrue(ex.getMessage().toLowerCase().contains("email"));
        verify(playerRepository).existsByEmail(req.getEmail());
        verify(playerRepository, never()).existsByPhone(any());
        verify(playerMapper, never()).toEntity(any());
    }

    @Test
    void registerPlayer_duplicatePhone_throws() {
        PlayerRegisterRequest req = sampleRequest();

        when(playerRepository.existsByEmail(req.getEmail())).thenReturn(false);
        when(playerRepository.existsByPhone(req.getPhone())).thenReturn(true);

        DuplicateRegistrationException ex = assertThrows(DuplicateRegistrationException.class,
                () -> playerService.registerPlayer(req));

        assertTrue(ex.getMessage().toLowerCase().contains("phone"));
        verify(playerRepository).existsByEmail(req.getEmail());
        verify(playerRepository).existsByPhone(req.getPhone());
        verify(playerMapper, never()).toEntity(any());
    }

    @Test
    void getPlayer_found_returnsMappedResponse() {
        Player player = new Player();
        player.setId(1);
        player.setLastName("Doe");
        player.setEmail("john.doe@example.com");
        PlayerRegisterResponse expected = new PlayerRegisterResponse();
        expected.setId(1L);

        when(playerRepository.findByLastNameAndEmail("Doe", "john.doe@example.com"))
                .thenReturn(Optional.of(player));
        when(playerMapper.toRegisterResponse(player)).thenReturn(expected);

        assertSame(expected, playerService.getPlayer("Doe", "john.doe@example.com"));

        verify(playerRepository).findByLastNameAndEmail("Doe", "john.doe@example.com");
        verify(playerMapper).toRegisterResponse(player);
    }

    @Test
    void getPlayer_missing_throwsUserNotFound() {
        when(playerRepository.findByLastNameAndEmail("Doe", "john.doe@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> playerService.getPlayer("Doe", "john.doe@example.com"));

        verify(playerRepository).findByLastNameAndEmail("Doe", "john.doe@example.com");
        verify(playerMapper, never()).toRegisterResponse(any());
    }

    @Test
    void deletePlayer_found_deletesPlayer() {
        Player player = new Player();
        player.setId(1);
        when(playerRepository.findById(1L)).thenReturn(Optional.of(player));

        playerService.deletePlayer(1L);

        verify(playerRepository).findById(1L);
        verify(playerRepository).delete(player);
    }

    @Test
    void deletePlayer_missing_throwsPlayerNotFound() {
        when(playerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(PlayerNotFoundException.class, () -> playerService.deletePlayer(1L));

        verify(playerRepository).findById(1L);
        verify(playerRepository, never()).delete(any());
    }

    @Test
    void updatePlayer_found_updatesMultipleFieldsAndReturnsMappedResponse() {
        PlayerUpdateRequest request = new PlayerUpdateRequest();
        request.setFirstName("Jane");
        request.setEmail("jane.doe@example.com");
        request.setCountry("USA");
        Player player = new Player();
        player.setId(1);
        player.setEmail("john.doe@example.com");
        PlayerRegisterResponse expected = new PlayerRegisterResponse();
        expected.setId(1L);

        when(playerRepository.findByLastNameAndEmail("Doe", "john.doe@example.com"))
                .thenReturn(Optional.of(player));
        when(playerRepository.existsByEmail("jane.doe@example.com")).thenReturn(false);
        when(playerRepository.save(player)).thenReturn(player);
        when(playerMapper.toRegisterResponse(player)).thenReturn(expected);

        assertSame(expected, playerService.updatePlayer("Doe", "john.doe@example.com", request));

        verify(playerRepository).findByLastNameAndEmail("Doe", "john.doe@example.com");
        verify(playerRepository).existsByEmail("jane.doe@example.com");
        verify(playerMapper).updateEntity(request, player);
        verify(playerRepository).save(player);
        verify(playerMapper).toRegisterResponse(player);
    }

    @Test
    void updatePlayer_missing_throwsUserNotFound() {
        PlayerUpdateRequest request = new PlayerUpdateRequest();
        request.setCountry("USA");
        when(playerRepository.findByLastNameAndEmail("Doe", "missing@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> playerService.updatePlayer("Doe", "missing@example.com", request));

        verify(playerMapper, never()).updateEntity(any(), any());
        verify(playerRepository, never()).save(any());
    }

    @Test
    void updatePlayer_duplicateEmail_throws() {
        PlayerUpdateRequest request = new PlayerUpdateRequest();
        request.setEmail("jane.doe@example.com");
        Player player = new Player();
        player.setEmail("john.doe@example.com");
        when(playerRepository.findByLastNameAndEmail("Doe", "john.doe@example.com"))
                .thenReturn(Optional.of(player));
        when(playerRepository.existsByEmail("jane.doe@example.com")).thenReturn(true);

        assertThrows(DuplicateRegistrationException.class,
                () -> playerService.updatePlayer("Doe", "john.doe@example.com", request));

        verify(playerMapper, never()).updateEntity(any(), any());
        verify(playerRepository, never()).save(any());
    }

    @Test
    void updatePlayer_duplicatePhone_throws() {
        PlayerUpdateRequest request = new PlayerUpdateRequest();
        request.setPhone("+12345678909");
        Player player = new Player();
        player.setEmail("john.doe@example.com");
        player.setPhone("+12345678901");
        when(playerRepository.findByLastNameAndEmail("Doe", "john.doe@example.com"))
                .thenReturn(Optional.of(player));
        when(playerRepository.existsByPhone("+12345678909")).thenReturn(true);

        assertThrows(DuplicateRegistrationException.class,
                () -> playerService.updatePlayer("Doe", "john.doe@example.com", request));

        verify(playerMapper, never()).updateEntity(any(), any());
        verify(playerRepository, never()).save(any());
    }

}
