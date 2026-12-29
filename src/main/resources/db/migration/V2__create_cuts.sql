--every counted Slice cut, so the reveal can show where other players cut
--no device id, ip or link to the scores table on purpose
CREATE TABLE cuts (
    id            UUID PRIMARY KEY,
    game          VARCHAR(20) NOT NULL,
    puzzle        INT NOT NULL,
    country       VARCHAR(2) NOT NULL,
    mode          VARCHAR(20) NOT NULL,
    line_angle    DOUBLE PRECISION NOT NULL,
    line_offset   DOUBLE PRECISION NOT NULL,
    cut_share     DOUBLE PRECISION NOT NULL,
    practice      BOOLEAN NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_cuts_country_mode ON cuts (country, mode);
