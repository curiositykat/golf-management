package com.management.golf_management.service;

import com.management.golf_management.exception.GolfCourseNotFoundException;
import com.management.golf_management.exception.PlayerNotFoundException;
import com.management.golf_management.exception.ScorecardNotFoundException;
import com.management.golf_management.mapper.ScorecardMapper;
import com.management.golf_management.model.dto.GolfCourse;
import com.management.golf_management.model.dto.Player;
import com.management.golf_management.model.dto.Scorecard;
import com.management.golf_management.model.request.ScorecardCreateRequest;
import com.management.golf_management.model.request.ScorecardUpdateRequest;
import com.management.golf_management.model.response.ScorecardResponse;
import com.management.golf_management.repository.GolfCourseRepository;
import com.management.golf_management.repository.PlayerRepository;
import com.management.golf_management.repository.ScorecardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScorecardServiceTest {

    @Mock
    private ScorecardRepository scorecardRepository;
    @Mock
    private PlayerRepository playerRepository;
    @Mock
    private GolfCourseRepository golfCourseRepository;

    private ScorecardMapper scorecardMapper;
    private ScorecardService scorecardService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        scorecardMapper = new ScorecardMapper();
        scorecardService = new ScorecardService(
                scorecardRepository, playerRepository, golfCourseRepository, scorecardMapper);
    }

    @Test
    void postScores_calculatesScoresAndGeneratesAlphanumericId() {
        Player player = player(new BigDecimal("10.5"));
        GolfCourse course = course();
        ScorecardCreateRequest request = createRequest();
        request.setStrokes(80);
        when(playerRepository.findById(1)).thenReturn(Optional.of(player));
        when(golfCourseRepository.findById(2)).thenReturn(Optional.of(course));

        scorecardService.postScores(1, request);

        ArgumentCaptor<Scorecard> captor = ArgumentCaptor.forClass(Scorecard.class);
        verify(scorecardRepository).save(captor.capture());
        Scorecard saved = captor.getValue();
        assertEquals(70, saved.getNetScore());
        assertEquals(-2, saved.getScoreRelativePar());
        assertEquals(32, saved.getMatchHistoryId().length());
        assertTrue(saved.getMatchHistoryId().matches("[0-9a-f]+"));
    }

    @Test
    void postScores_nullStrokes_leavesCalculatedScoresNull() {
        Player player = player(new BigDecimal("10.0"));
        when(playerRepository.findById(1)).thenReturn(Optional.of(player));
        when(golfCourseRepository.findById(2)).thenReturn(Optional.of(course()));

        scorecardService.postScores(1, createRequest());

        ArgumentCaptor<Scorecard> captor = ArgumentCaptor.forClass(Scorecard.class);
        verify(scorecardRepository).save(captor.capture());
        assertNull(captor.getValue().getNetScore());
        assertNull(captor.getValue().getScoreRelativePar());
    }

    @Test
    void postScores_missingPlayer_throws() {
        when(playerRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(PlayerNotFoundException.class,
                () -> scorecardService.postScores(1, createRequest()));

        verify(golfCourseRepository, never()).findById(any());
        verify(scorecardRepository, never()).save(any());
    }

    @Test
    void postScores_missingCourse_throws() {
        when(playerRepository.findById(1)).thenReturn(Optional.of(player(BigDecimal.TEN)));
        when(golfCourseRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(GolfCourseNotFoundException.class,
                () -> scorecardService.postScores(1, createRequest()));

        verify(scorecardRepository, never()).save(any());
    }

    @Test
    void updateScores_updatesLatestAndRecalculatesWhenStrokesChanges() {
        Player player = player(new BigDecimal("9.5"));
        Scorecard scorecard = scorecard(player, course());
        scorecard.setStrokes(90);
        scorecard.setNetScore(80);
        ScorecardUpdateRequest request = new ScorecardUpdateRequest();
        request.setStrokes(81);
        when(playerRepository.findById(1)).thenReturn(Optional.of(player));
        when(golfCourseRepository.findById(2)).thenReturn(Optional.of(scorecard.getCourse()));
        when(scorecardRepository.findFirstByPlayer_IdAndCourse_IdOrderByDatePlayedDescIdDesc(1, 2))
                .thenReturn(Optional.of(scorecard));

        scorecardService.updateScores(1, 2, request);

        assertEquals(72, scorecard.getNetScore());
        assertEquals(0, scorecard.getScoreRelativePar());
        verify(scorecardRepository).save(scorecard);
    }

    @Test
    void updateScores_nullFieldsRemainUnchangedAndDoNotRecalculate() {
        Player player = player(new BigDecimal("20.0"));
        Scorecard scorecard = scorecard(player, course());
        scorecard.setStrokes(80);
        scorecard.setNetScore(70);
        scorecard.setPutts(35);
        ScorecardUpdateRequest request = new ScorecardUpdateRequest();
        request.setPutts(30);
        when(playerRepository.findById(1)).thenReturn(Optional.of(player));
        when(golfCourseRepository.findById(2)).thenReturn(Optional.of(scorecard.getCourse()));
        when(scorecardRepository.findFirstByPlayer_IdAndCourse_IdOrderByDatePlayedDescIdDesc(1, 2))
                .thenReturn(Optional.of(scorecard));

        scorecardService.updateScores(1, 2, request);

        assertEquals(80, scorecard.getStrokes());
        assertEquals(70, scorecard.getNetScore());
        assertEquals(30, scorecard.getPutts());
    }

    @Test
    void updateScores_noMatchingRound_throws() {
        when(playerRepository.findById(1)).thenReturn(Optional.of(player(BigDecimal.TEN)));
        when(golfCourseRepository.findById(2)).thenReturn(Optional.of(course()));
        when(scorecardRepository.findFirstByPlayer_IdAndCourse_IdOrderByDatePlayedDescIdDesc(1, 2))
                .thenReturn(Optional.empty());

        assertThrows(ScorecardNotFoundException.class,
                () -> scorecardService.updateScores(1, 2, new ScorecardUpdateRequest()));
    }

    @Test
    void getScores_mapsRepositoryOrder() {
        Player player = player(BigDecimal.TEN);
        GolfCourse course = course();
        Scorecard newest = scorecard(player, course);
        newest.setId(2);
        Scorecard older = scorecard(player, course);
        older.setId(1);
        when(playerRepository.findById(1)).thenReturn(Optional.of(player));
        when(golfCourseRepository.findById(2)).thenReturn(Optional.of(course));
        when(scorecardRepository.findAllByPlayer_IdAndCourse_IdOrderByDatePlayedDescIdDesc(1, 2))
                .thenReturn(List.of(newest, older));

        List<ScorecardResponse> results = scorecardService.getScores(1, 2);

        assertEquals(List.of(2, 1), results.stream().map(ScorecardResponse::getScorecardId).toList());
    }

    @Test
    void getScores_noRounds_returnsEmptyList() {
        when(playerRepository.findById(1)).thenReturn(Optional.of(player(BigDecimal.TEN)));
        when(golfCourseRepository.findById(2)).thenReturn(Optional.of(course()));
        when(scorecardRepository.findAllByPlayer_IdAndCourse_IdOrderByDatePlayedDescIdDesc(1, 2))
                .thenReturn(List.of());

        assertTrue(scorecardService.getScores(1, 2).isEmpty());
    }

    private ScorecardCreateRequest createRequest() {
        ScorecardCreateRequest request = new ScorecardCreateRequest();
        request.setCourseId(2);
        request.setPar(72);
        request.setDatePlayed(LocalDateTime.of(2026, 9, 1, 14, 30));
        return request;
    }

    private Player player(BigDecimal handicap) {
        Player player = new Player();
        player.setId(1);
        player.setHandicap(handicap);
        return player;
    }

    private GolfCourse course() {
        GolfCourse course = new GolfCourse();
        course.setId(2);
        return course;
    }

    private Scorecard scorecard(Player player, GolfCourse course) {
        Scorecard scorecard = new Scorecard();
        scorecard.setPlayer(player);
        scorecard.setCourse(course);
        scorecard.setPar(72);
        scorecard.setDatePlayed(LocalDateTime.of(2026, 9, 1, 14, 30));
        return scorecard;
    }
}
