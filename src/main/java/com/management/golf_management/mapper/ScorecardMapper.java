package com.management.golf_management.mapper;

import com.management.golf_management.model.dto.GolfCourse;
import com.management.golf_management.model.dto.Player;
import com.management.golf_management.model.dto.Scorecard;
import com.management.golf_management.model.request.ScorecardCreateRequest;
import com.management.golf_management.model.request.ScorecardUpdateRequest;
import com.management.golf_management.model.response.ScorecardResponse;
import org.springframework.stereotype.Component;

@Component
public class ScorecardMapper {

    public Scorecard toEntity(
            ScorecardCreateRequest request,
            Player player,
            GolfCourse course,
            String matchHistoryId
    ) {
        Scorecard scorecard = new Scorecard();
        scorecard.setPlayer(player);
        scorecard.setCourse(course);
        scorecard.setMatchHistoryId(matchHistoryId);
        scorecard.setPar(request.getPar());
        scorecard.setDatePlayed(request.getDatePlayed().withSecond(0).withNano(0));
        scorecard.setStrokes(request.getStrokes());
        scorecard.setPutts(request.getPutts());
        scorecard.setGreensInRegulation(request.getGreensInRegulation());
        scorecard.setFairwaysHit(request.getFairwaysHit());
        scorecard.setBirdies(request.getBirdies());
        scorecard.setPars(request.getPars());
        scorecard.setBogeys(request.getBogeys());
        scorecard.setDoubleBogeys(request.getDoubleBogeys());
        scorecard.setTripleBogeys(request.getTripleBogeys());
        scorecard.setOthers(request.getOthers());
        return scorecard;
    }

    public void updateEntity(ScorecardUpdateRequest request, Scorecard scorecard) {
        if (request.getPar() != null) scorecard.setPar(request.getPar());
        if (request.getDatePlayed() != null) {
            scorecard.setDatePlayed(request.getDatePlayed().withSecond(0).withNano(0));
        }
        if (request.getStrokes() != null) scorecard.setStrokes(request.getStrokes());
        if (request.getPutts() != null) scorecard.setPutts(request.getPutts());
        if (request.getGreensInRegulation() != null) {
            scorecard.setGreensInRegulation(request.getGreensInRegulation());
        }
        if (request.getFairwaysHit() != null) scorecard.setFairwaysHit(request.getFairwaysHit());
        if (request.getBirdies() != null) scorecard.setBirdies(request.getBirdies());
        if (request.getPars() != null) scorecard.setPars(request.getPars());
        if (request.getBogeys() != null) scorecard.setBogeys(request.getBogeys());
        if (request.getDoubleBogeys() != null) scorecard.setDoubleBogeys(request.getDoubleBogeys());
        if (request.getTripleBogeys() != null) scorecard.setTripleBogeys(request.getTripleBogeys());
        if (request.getOthers() != null) scorecard.setOthers(request.getOthers());
    }

    public ScorecardResponse toResponse(Scorecard scorecard) {
        ScorecardResponse response = new ScorecardResponse();
        response.setScorecardId(scorecard.getId());
        response.setPlayerId(scorecard.getPlayer().getId());
        response.setCourseId(scorecard.getCourse().getId());
        response.setMatchHistoryId(scorecard.getMatchHistoryId());
        response.setPar(scorecard.getPar());
        response.setStrokes(scorecard.getStrokes());
        response.setNetScore(scorecard.getNetScore());
        response.setPutts(scorecard.getPutts());
        response.setGreensInRegulation(scorecard.getGreensInRegulation());
        response.setFairwaysHit(scorecard.getFairwaysHit());
        response.setBirdies(scorecard.getBirdies());
        response.setPars(scorecard.getPars());
        response.setBogeys(scorecard.getBogeys());
        response.setDoubleBogeys(scorecard.getDoubleBogeys());
        response.setTripleBogeys(scorecard.getTripleBogeys());
        response.setOthers(scorecard.getOthers());
        response.setScoreRelativePar(scorecard.getScoreRelativePar());
        response.setDatePlayed(scorecard.getDatePlayed());
        return response;
    }
}
