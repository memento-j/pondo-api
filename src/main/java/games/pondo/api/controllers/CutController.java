package games.pondo.api.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import games.pondo.api.dtos.CutsResponse;
import games.pondo.api.dtos.PracticeCutRequest;
import games.pondo.api.services.CutService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/cuts")
public class CutController {
    private final CutService cutService;

    CutController(CutService cutService) {
        this.cutService = cutService;
    }

    @GetMapping
    public CutsResponse getCuts(@RequestParam String country, @RequestParam String mode) {
        return cutService.getCuts(country, mode);
    }

    //practice only: daily cuts are saved with their score (ScoreService)
    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void submitPracticeCut(@Valid @RequestBody PracticeCutRequest request) {
        cutService.savePracticeCut(request);
    }
}
