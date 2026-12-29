package games.pondo.api.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import games.pondo.api.dtos.CutLine;
import games.pondo.api.models.Cut;

public interface CutRepository extends JpaRepository<Cut, UUID> {
    long countByCountryAndMode(String country, String mode);

    //offset is a reserved word in postgres so it needs the quotes
    @Query(value = """
        SELECT line_angle AS angle, line_offset AS "offset", cut_share AS share, tap_x AS x, tap_y AS y
        FROM cuts
        WHERE country = :country AND mode = :mode
        ORDER BY random()
        LIMIT 300
        """, nativeQuery = true)
    List<CutLine> randomSample(String country, String mode);
}
