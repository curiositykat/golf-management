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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
public class ScorecardService {

    private final ScorecardRepository scorecardRepository;
    private final PlayerRepository playerRepository;
    private final GolfCourseRepository golfCourseRepository;
    private final ScorecardMapper scorecardMapper;

    public ScorecardService(
            ScorecardRepository scorecardRepository,
            PlayerRepository playerRepository,
            GolfCourseRepository golfCourseRepository,
            ScorecardMapper scorecardMapper
    ) {
        this.scorecardRepository = scorecardRepository;
        this.playerRepository = playerRepository;
        this.golfCourseRepository = golfCourseRepository;
        this.scorecardMapper = scorecardMapper;
    }

    @Transactional
    public void postScores(Integer playerId, ScorecardCreateRequest request) {
        Player player = findPlayer(playerId);
        GolfCourse course = findCourse(request.getCourseId());
        String matchHistoryId = UUID.randomUUID().toString().replace("-", "");

        Scorecard scorecard = scorecardMapper.toEntity(request, player, course, matchHistoryId);
        calculateScores(scorecard, player);
        scorecardRepository.save(scorecard);
    }

    @Transactional
    public void updateScores(Integer playerId, Integer courseId, ScorecardUpdateRequest request) {
        Player player = findPlayer(playerId);
        findCourse(courseId);
        Scorecard scorecard = scorecardRepository
                .findFirstByPlayer_IdAndCourse_IdOrderByDatePlayedDescIdDesc(playerId, courseId)
                .orElseThrow(() -> new ScorecardNotFoundException(playerId, courseId));

        boolean calculationInputChanged = request.getStrokes() != null || request.getPar() != null;
        scorecardMapper.updateEntity(request, scorecard);
        if (calculationInputChanged) {
            calculateScores(scorecard, player);
        }
        scorecardRepository.save(scorecard);
    }

    @Transactional(readOnly = true)
    public List<ScorecardResponse> getScores(Integer playerId, Integer courseId) {
        findPlayer(playerId);
        findCourse(courseId);
        return scorecardRepository
                .findAllByPlayer_IdAndCourse_IdOrderByDatePlayedDescIdDesc(playerId, courseId)
                .stream()
                .map(scorecardMapper::toResponse)
                .toList();
    }

    private Player findPlayer(Integer playerId) {
        return playerRepository.findById(playerId)
                .orElseThrow(() -> new PlayerNotFoundException(playerId));
    }

    private GolfCourse findCourse(Integer courseId) {
        return golfCourseRepository.findById(courseId)
                .orElseThrow(() -> new GolfCourseNotFoundException(courseId));
    }

    private void calculateScores(Scorecard scorecard, Player player) {
        if (scorecard.getStrokes() == null) {
            scorecard.setNetScore(null);
            scorecard.setScoreRelativePar(null);
            return;
        }

        BigDecimal handicap = player.getHandicap() == null ? BigDecimal.ZERO : player.getHandicap();
        int netScore = BigDecimal.valueOf(scorecard.getStrokes())
                .subtract(handicap)
                .setScale(0, RoundingMode.HALF_UP)
                .intValueExact();
        scorecard.setNetScore(netScore);
        scorecard.setScoreRelativePar(netScore - scorecard.getPar());
    }
}
