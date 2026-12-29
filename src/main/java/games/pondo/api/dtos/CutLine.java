package games.pondo.api.dtos;

//a cut as other players see it: only the line and the share, nothing about who or when
public interface CutLine {
    Double getAngle();
    Double getOffset();
    Double getShare();
}
