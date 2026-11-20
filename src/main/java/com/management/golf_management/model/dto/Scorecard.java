package com.management.golf_management.model.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "scorecard", uniqueConstraints = @UniqueConstraint(
        name = "uq_scorecard_player_match", columnNames = {"player_id", "match_history_id"}))
@Getter
@Setter
public class Scorecard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "scorecard_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", referencedColumnName = "player_id", nullable = false)
    private Player player;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", referencedColumnName = "course_id", nullable = false)
    private GolfCourse course;

    @Column(name = "match_history_id", nullable = false, length = 36)
    private String matchHistoryId;

    @Column(name = "par", nullable = false)
    private Integer par;

    @Column(name = "strokes")
    private Integer strokes;

    @Column(name = "net_score")
    private Integer netScore;

    @Column(name = "putts")
    private Integer putts;

    @Column(name = "greens_in_regulation")
    private Integer greensInRegulation;

    @Column(name = "fairways_hit")
    private Integer fairwaysHit;

    @Column(name = "birdies")
    private Integer birdies;

    @Column(name = "pars")
    private Integer pars;

    @Column(name = "bogeys")
    private Integer bogeys;

    @Column(name = "double_bogeys")
    private Integer doubleBogeys;

    @Column(name = "triple_bogeys")
    private Integer tripleBogeys;

    @Column(name = "others", length = 500)
    private String others;

    @Column(name = "score_relative_par")
    private Integer scoreRelativePar;

    @Column(name = "date_played", nullable = false)
    private LocalDateTime datePlayed;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Timestamp createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Timestamp updatedAt;
}
