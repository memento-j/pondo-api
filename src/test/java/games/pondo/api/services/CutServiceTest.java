package games.pondo.api.services;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.web.server.ResponseStatusException;

import games.pondo.api.dtos.CutRequest;
import games.pondo.api.dtos.PracticeCutRequest;
import games.pondo.api.models.Cut;
import games.pondo.api.models.Game;
import games.pondo.api.repositories.CutRepository;

//no database needed, the repository is a mock
class CutServiceTest {
    private final CutRepository repository = mock(CutRepository.class);
    private final CutService service = new CutService(repository);

    private static final CutRequest GOOD = new CutRequest("JP", "half", 1.5, 498.3, 0.468, null, null);

    @SuppressWarnings("unchecked")
    private List<Cut> savedDaily(List<CutRequest> cuts) {
        service.saveDailyCuts(Game.SLICE, 70, cuts);
        ArgumentCaptor<Iterable<Cut>> saved = ArgumentCaptor.forClass(Iterable.class);
        verify(repository).saveAll(saved.capture());
        return (List<Cut>) saved.getValue();
    }

    @Test
    void savesOnlyTheGoodCutsOfADay() {
        List<Cut> saved = savedDaily(Arrays.asList(GOOD, null, new CutRequest("japan", "half", 1.5, 0.0, 0.5, null, null), new CutRequest("JP", "half", Double.NaN, 0.0, 0.5, null, null)));
        assertEquals(1, saved.size());
        assertEquals("JP", saved.get(0).getCountry());
        assertEquals(498.3, saved.get(0).getLineOffset());
        assertFalse(saved.get(0).getPractice());
        //only the day is kept
        assertEquals(0, saved.get(0).getCreatedAt().getEpochSecond() % 86400);
    }

    @Test
    void acceptsEveryFraction() {
        for (String mode : List.of("half", "fraction10", "fraction25", "fraction33", "fraction75", "circle")) {
            assertDoesNotThrow(() -> service.getCuts("JP", mode));
        }
        assertThrows(ResponseStatusException.class, () -> service.getCuts("JP", "fraction50"));
    }

    @Test
    void savesTapsWithOnlyTheirPoint() {
        List<Cut> saved = savedDaily(List.of(
            new CutRequest("ZA", "circle", 1.5, 498.3, 0.5, 712.4, 380.1),
            new CutRequest("ZA", "circle", null, null, null, 1000.5, 380.1),
            new CutRequest("ZA", "circle", null, null, null, Double.NaN, 380.1),
            new CutRequest("ZA", "circle", 1.5, 498.3, 0.5, null, null)
        ));
        assertEquals(1, saved.size());
        assertEquals(712.4, saved.get(0).getTapX());
        assertEquals(380.1, saved.get(0).getTapY());
        assertNull(saved.get(0).getLineAngle());
        assertNull(saved.get(0).getCutShare());
    }

    @Test
    void aCutNeverCarriesATap() {
        List<Cut> saved = savedDaily(List.of(new CutRequest("JP", "half", 1.5, 498.3, 0.468, 10.0, 20.0)));
        assertNull(saved.get(0).getTapX());
    }

    @Test
    void neverFailsTheScore() {
        when(repository.saveAll(anyIterable())).thenThrow(new DataAccessResourceFailureException("down"));
        assertDoesNotThrow(() -> service.saveDailyCuts(Game.SLICE, 70, List.of(GOOD)));
        assertDoesNotThrow(() -> service.saveDailyCuts(Game.SLICE, 70, null));
    }

    @Test
    void ignoresAListLongerThanTheDay() {
        service.saveDailyCuts(Game.SLICE, 70, Collections.nCopies(5, GOOD));
        verify(repository, never()).saveAll(anyIterable());
    }

    @Test
    void flagsPracticeCuts() {
        service.savePracticeCut(new PracticeCutRequest(1, GOOD));
        ArgumentCaptor<Cut> saved = ArgumentCaptor.forClass(Cut.class);
        verify(repository).save(saved.capture());
        assertTrue(saved.getValue().getPractice());
    }

    @Test
    void rejectsBadPracticeCutsAndBadReads() {
        assertThrows(ResponseStatusException.class, () -> service.savePracticeCut(new PracticeCutRequest(1, new CutRequest("JP", "half", Math.PI, 0.0, 0.5, null, null))));
        assertThrows(ResponseStatusException.class, () -> service.savePracticeCut(new PracticeCutRequest(1, new CutRequest("JP", "third", 1.0, 0.0, 0.5, null, null))));
        verify(repository, never()).save(any());
        assertThrows(ResponseStatusException.class, () -> service.getCuts("japan", "half"));
        assertThrows(ResponseStatusException.class, () -> service.getCuts("JP", "nope"));
    }
}
