INSERT INTO regiones (nombre)
SELECT 'Región Metropolitana'
WHERE NOT EXISTS (
    SELECT 1
    FROM regiones
    WHERE nombre = 'Región Metropolitana'
);

INSERT INTO comunas (nombre, region_id)
SELECT 'Maipú', r.id
FROM regiones r
WHERE r.nombre = 'Región Metropolitana'
  AND NOT EXISTS (
      SELECT 1
      FROM comunas c
      WHERE c.nombre = 'Maipú'
  );