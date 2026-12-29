package games.pondo.api.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;

//a cut as other players see it: only the line and the share (or the tapped point),
//nothing about who or when. empty fields are left out of the json
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface CutLine {
    Double getAngle();
    Double getOffset();
    Double getShare();
    Double getX();
    Double getY();
}
