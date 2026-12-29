package games.pondo.api.models;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

//one counted Slice cut. anonymous: never add a device id, ip or score id here
@Entity
@Table(name = "cuts")
public class Cut {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 20)
    private String game;

    //for practice this is the daily puzzle the country came from
    @Column(nullable = false)
    private Integer puzzle;

    //two letter iso code, ex: JP
    @Column(nullable = false, length = 2)
    private String country;

    //what the round asked for, ex: half
    @Column(nullable = false, length = 20)
    private String mode;

    //the line on the country's 0-1000 board: which way it faces (radians, 0 to pi)
    //and how far it is from the board's corner
    //empty for a tap
    private Double lineAngle;

    private Double lineOffset;

    //the share of the population it cut off, 0 to 1. empty for a tap
    private Double cutShare;

    //half circle only: the tapped point on the same board
    @Column(name = "tap_x")
    private Double tapX;

    @Column(name = "tap_y")
    private Double tapY;

    @Column(nullable = false)
    private Boolean practice;

    //only the day, not the time: an exact time could match a cut to its row in scores
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    //default constructor
    public Cut() {
    }

    public Cut(String game, Integer puzzle, String country, String mode, Double lineAngle, Double lineOffset, Double cutShare, Double tapX, Double tapY, Boolean practice) {
        this.game = game;
        this.puzzle = puzzle;
        this.country = country;
        this.mode = mode;
        this.lineAngle = lineAngle;
        this.lineOffset = lineOffset;
        this.cutShare = cutShare;
        this.tapX = tapX;
        this.tapY = tapY;
        this.practice = practice;
        this.createdAt = Instant.now().truncatedTo(ChronoUnit.DAYS);
    }

    //getters (no setters since saved cuts cant be changed)

    public UUID getId() {
        return this.id;
    }

    public String getGame() {
        return this.game;
    }

    public Integer getPuzzle() {
        return this.puzzle;
    }

    public String getCountry() {
        return this.country;
    }

    public String getMode() {
        return this.mode;
    }

    public Double getLineAngle() {
        return this.lineAngle;
    }

    public Double getLineOffset() {
        return this.lineOffset;
    }

    public Double getCutShare() {
        return this.cutShare;
    }

    public Double getTapX() {
        return this.tapX;
    }

    public Double getTapY() {
        return this.tapY;
    }

    public Boolean getPractice() {
        return this.practice;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cut)) return false;
        Cut that = (Cut) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
