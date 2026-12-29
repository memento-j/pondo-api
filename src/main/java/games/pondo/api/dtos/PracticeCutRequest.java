package games.pondo.api.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PracticeCutRequest(
    @NotNull
    @Positive(message = "puzzle number must be positive")
    Integer puzzle,

    @NotNull
    CutRequest cut
) {}
