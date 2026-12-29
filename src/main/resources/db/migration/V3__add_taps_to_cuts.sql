--half circle rounds are one tapped point instead of a line, so a row holds either a line or a tap
--mode says which: 'circle' rows have tap_x and tap_y, every other mode has the line columns
ALTER TABLE cuts
    ADD COLUMN tap_x DOUBLE PRECISION,
    ADD COLUMN tap_y DOUBLE PRECISION,
    ALTER COLUMN line_angle DROP NOT NULL,
    ALTER COLUMN line_offset DROP NOT NULL,
    ALTER COLUMN cut_share DROP NOT NULL;
