package games.pondo.api.dtos;

//one cut as the frontend sends it. checked by CutService.isValid instead of annotations,
//because a bad cut inside a score request must be skipped, not fail the whole score
public record CutRequest(
    String country,
    String mode,
    Double angle,
    Double offset,
    Double share
) {}
