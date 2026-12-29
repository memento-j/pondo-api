package games.pondo.api.dtos;

import java.util.List;

public record CutsResponse(
    //every cut saved for this country and mode
    long total,

    //a random sample of them
    List<CutLine> cuts
) {}
