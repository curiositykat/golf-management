package com.management.golf_management.mapper;

import com.management.golf_management.model.dto.GolfCourse;
import com.management.golf_management.model.dto.Player;
import com.management.golf_management.model.dto.Scorecard;
import com.management.golf_management.model.request.ScorecardCreateRequest;
import com.management.golf_management.model.request.ScorecardUpdateRequest;
import com.management.golf_management.model.response.ScorecardResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ScorecardMapperTest {

    private final ScorecardMapper mapper = new ScorecardMapper();

    @Test
    void toEntity_mapsRoundAndNullableScores() {
        Player player = new Player();
        GolfCourse course = new GolfCourse();
        ScorecardCreateRequest request = new ScorecardCreateRequest();
        request.setPar(72);
        request.setDatePlayed(LocalDateTime.of(2026, 9, 1, 14, 30, 45));
        request.setPutts(31);

        Scorecard scorecard = mapper.toEntity(request, player, course, "round-id");

        assertEquals(player, scorecard.getPlayer());
        assertEquals(course, scorecard.getCourse());
        assertEquals("round-id", scorecard.getMatchHistoryId());
        assertEquals(72, scorecard.getPar());
        assertEquals(31, scorecard.getPutts());
        assertEquals(0, scorecard.getDatePlayed().getSecond());
        assertNull(scorecard.getStrokes());
    }

    @Test
    void updateEntity_nullFields_remainUnchanged() {
        Scorecard scorecard = new Scorecard();
        scorecard.setPar(72);
        scorecard.setStrokes(80);
        scorecard.setPutts(35);
        ScorecardUpdateRequest request = new ScorecardUpdateRequest();
        request.setPutts(30);

        mapper.updateEntity(request, scorecard);

        assertEquals(72, scorecard.getPar());
        assertEquals(80, scorecard.getStrokes());
        assertEquals(30, scorecard.getPutts());
    }

    @Test
    void toResponse_mapsIdentifiersAndCalculatedFields() {
        Player player = new Player();
        player.setId(1);
        GolfCourse course = new GolfCourse();
        course.setId(2);
        Scorecard scorecard = new Scorecard();
        scorecard.setId(3);
        scorecard.setPlayer(player);
        scorecard.setCourse(course);
        scorecard.setMatchHistoryId("round-id");
        scorecard.setNetScore(70);
        scorecard.setScoreRelativePar(-2);

        ScorecardResponse response = mapper.toResponse(scorecard);

        assertEquals(3, response.getScorecardId());
        assertEquals(1, response.getPlayerId());
        assertEquals(2, response.getCourseId());
        assertEquals(70, response.getNetScore());
        assertEquals(-2, response.getScoreRelativePar());
    }
}
