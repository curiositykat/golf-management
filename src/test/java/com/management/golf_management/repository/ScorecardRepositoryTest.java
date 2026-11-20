package com.management.golf_management.repository;

import com.management.golf_management.model.dto.GolfCourse;
import com.management.golf_management.model.dto.Player;
import com.management.golf_management.model.dto.Scorecard;
import com.management.golf_management.utils.DatabaseEnums;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class ScorecardRepositoryTest {

    @Autowired
    private ScorecardRepository scorecardRepository;
    @Autowired
    private PlayerRepository playerRepository;
    @Autowired
    private GolfCourseRepository golfCourseRepository;

    @Test
    void playerAndCourseQueries_returnNewestFirstWithIdTieBreak() {
        Player player = new Player();
        player.setFirstName("John");
        player.setLastName("Doe");
        player.setEmail("john.doe@example.com");
        player = playerRepository.save(player);

        GolfCourse course = new GolfCourse();
        course.setName("Test Course");
        course.setCountry("USA");
        course.setType(DatabaseEnums.CourseType.PUBLIC);
        course = golfCourseRepository.save(course);

        Scorecard older = scorecard(player, course, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
                LocalDateTime.of(2026, 8, 1, 10, 0));
        Scorecard firstAtLatestTime = scorecard(player, course, "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
                LocalDateTime.of(2026, 9, 1, 10, 0));
        Scorecard secondAtLatestTime = scorecard(player, course, "cccccccccccccccccccccccccccccccc",
                LocalDateTime.of(2026, 9, 1, 10, 0));
        scorecardRepository.save(older);
        scorecardRepository.save(firstAtLatestTime);
        scorecardRepository.save(secondAtLatestTime);
        scorecardRepository.flush();

        List<Scorecard> results = scorecardRepository
                .findAllByPlayer_IdAndCourse_IdOrderByDatePlayedDescIdDesc(player.getId(), course.getId());
        Scorecard latest = scorecardRepository
                .findFirstByPlayer_IdAndCourse_IdOrderByDatePlayedDescIdDesc(player.getId(), course.getId())
                .orElseThrow();

        assertEquals(List.of(secondAtLatestTime.getId(), firstAtLatestTime.getId(), older.getId()),
                results.stream().map(Scorecard::getId).toList());
        assertEquals(secondAtLatestTime.getId(), latest.getId());
    }

    private Scorecard scorecard(Player player, GolfCourse course, String matchHistoryId,
                                LocalDateTime datePlayed) {
        Scorecard scorecard = new Scorecard();
        scorecard.setPlayer(player);
        scorecard.setCourse(course);
        scorecard.setMatchHistoryId(matchHistoryId);
        scorecard.setPar(72);
        scorecard.setDatePlayed(datePlayed);
        return scorecard;
    }
}
