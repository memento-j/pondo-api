package games.pondo.api.dtos;

//one cut as the frontend sends it. checked by CutService.isValid instead of annotations,
//because a bad cut inside a score request must be skipped, not fail the whole score
//a line has angle, offset and share. a half circle tap (mode "circle") has x and y instead
public record CutRequest(
    String country,
    String mode,
    Double angle,
    Double offset,
    Double share,
    Double x,
    Double y
) {}
