package games.pondo.api.services;

import java.util.List;
import java.util.Set;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import games.pondo.api.dtos.CutRequest;
import games.pondo.api.dtos.CutsResponse;
import games.pondo.api.dtos.PracticeCutRequest;
import games.pondo.api.models.Cut;
import games.pondo.api.models.Game;
import games.pondo.api.repositories.CutRepository;

@Service
public class CutService {
    //what a round can ask for. new variants add theirs here
    private static final Set<String> MODES = Set.of("half", "fraction10", "fraction25", "fraction33", "fraction75", "circle");

    //half circle rounds are a tapped point, not a line
    private static final String TAP_MODE = "circle";

    //the board's side, so every tap on a country is inside it
    private static final double BOARD = 1000;

    //the board is 1000 x 1000, so no line across it is further than its diagonal (~1414)
    private static final double MAX_OFFSET = 1500;

    private final CutRepository cutRepository;

    public CutService(CutRepository cutRepository) {
        this.cutRepository = cutRepository;
    }

    //cuts for one country from every day it appeared, practice included
    @Cacheable("cuts")
    public CutsResponse getCuts(String country, String mode) {
        if (!isCountry(country) || !isMode(mode)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "unknown country or mode");
        }
        return new CutsResponse(
            cutRepository.countByCountryAndMode(country, mode),
            cutRepository.randomSample(country, mode)
        );
    }

    //the cuts that came with a finished daily puzzle
    //nothing here may fail the score: bad cuts are skipped and database errors ignored
    public void saveDailyCuts(Game game, Integer puzzle, List<CutRequest> cuts) {
        //older versions of the site dont send cuts
        if (cuts == null || cuts.size() > game.getTotalRounds()) return;

        List<Cut> valid = cuts.stream()
                .filter(this::isValid)
                .map(cut -> toCut(game, puzzle, cut, false))
                .toList();
        try {
            cutRepository.saveAll(valid);
        } catch (DataAccessException e) {
            //the score is already saved, losing a few crowd lines is fine
        }
    }

    public void savePracticeCut(PracticeCutRequest request) {
        if (!isValid(request.cut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid cut");
        }
        cutRepository.save(toCut(Game.SLICE, request.puzzle(), request.cut(), true));
    }

    private Cut toCut(Game game, Integer puzzle, CutRequest cut, boolean practice) {
        //only the fields the mode uses, whatever else was sent
        if (TAP_MODE.equals(cut.mode())) {
            return new Cut(game.name(), puzzle, cut.country(), cut.mode(), null, null, null, cut.x(), cut.y(), practice);
        }
        return new Cut(game.name(), puzzle, cut.country(), cut.mode(), cut.angle(), cut.offset(), cut.share(), null, null, practice);
    }

    private boolean isValid(CutRequest cut) {
        return cut != null
                && isCountry(cut.country())
                && isMode(cut.mode())
                && (TAP_MODE.equals(cut.mode()) ? isTap(cut) : isLine(cut));
    }

    private boolean isTap(CutRequest cut) {
        return onBoard(cut.x()) && onBoard(cut.y());
    }

    private boolean onBoard(Double value) {
        return value != null && value >= 0 && value <= BOARD;
    }

    private boolean isLine(CutRequest cut) {
        return cut.angle() != null && cut.angle() >= 0 && cut.angle() < Math.PI
                && cut.offset() != null && Math.abs(cut.offset()) <= MAX_OFFSET
                && cut.share() != null && cut.share() >= 0 && cut.share() <= 1;
    }

    private boolean isCountry(String country) {
        return country != null && country.matches("[A-Z]{2}");
    }

    private boolean isMode(String mode) {
        return mode != null && MODES.contains(mode);
    }
}
