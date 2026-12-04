-- Run manually in the same MySQL schema as schema.sql.
-- Replaces the original CIS Demo Programme sample with the two school programmes
-- shown on the public pages: HKDSE Programme and IB Programme.
-- Application deadlines are stored as Hong Kong local time (HKT / UTC+8).
-- Deadline 2026-12-15 23:59 and S1-S6 seat limit 40 come from the placeholder
-- values already used in the admission-requirements and application pages;
-- the repository does not define official per-programme quotas or deadlines.
START TRANSACTION;

-- Remove the sample programme and its levels. Applications that still point
-- at the demo programme are removed first so foreign keys stay valid.
DELETE a
FROM applications a
INNER JOIN programme_levels pl ON a.programme_level_id = pl.id
INNER JOIN programmes p ON pl.programme_id = p.id
WHERE p.name = 'CIS Demo Programme';

DELETE pl
FROM programme_levels pl
INNER JOIN programmes p ON pl.programme_id = p.id
WHERE p.name = 'CIS Demo Programme';

DELETE FROM programmes
WHERE name = 'CIS Demo Programme';

INSERT INTO programmes (name, application_deadline)
SELECT 'HKDSE Programme', '2026-12-15 23:59:00'
WHERE NOT EXISTS (
    SELECT 1 FROM programmes WHERE name = 'HKDSE Programme'
);

INSERT INTO programmes (name, application_deadline)
SELECT 'IB Programme', '2026-12-15 23:59:00'
WHERE NOT EXISTS (
    SELECT 1 FROM programmes WHERE name = 'IB Programme'
);

INSERT INTO programme_levels (programme_id, `level`, seat_limit)
SELECT p.id, levels.grade, 40
FROM programmes p
CROSS JOIN (
    SELECT 1 AS grade UNION ALL SELECT 2 UNION ALL SELECT 3
    UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6
) levels
WHERE p.name IN ('HKDSE Programme', 'IB Programme')
  AND NOT EXISTS (
      SELECT 1 FROM programme_levels pl
      WHERE pl.programme_id = p.id AND pl.`level` = levels.grade
  );

COMMIT;
