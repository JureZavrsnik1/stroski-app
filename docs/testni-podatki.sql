BEGIN;

TRUNCATE TABLE seja, proracun_uporabnika, strosek, uporabnik, kategorija RESTART IDENTITY CASCADE;

INSERT INTO kategorija (naziv) VALUES
    ('Hrana'),
    ('Prevoz'),
    ('Stanovanje'),
    ('Zabava'),
    ('Zdravje'),
    ('Študij'),
    ('Oblačila');

INSERT INTO uporabnik (uporabnisko_ime, email, geslo_hash, vloga, neuspesne_prijave, zaklenjen_do) VALUES
    ('ana', 'ana@mail.si', '$2a$10$i8wMADfZjSmcQL9PThgXw.ij6cLYCRlzbODl.67rXsRcXqKOI0vxK', 'UPORABNIK', 0, NULL),
    ('bor', 'bor@mail.si', '$2a$10$pNDKYN3mFJI1va/Anl4UQeRuK8QUzKboD28C/l2IBj7JTWfVwEOwO', 'UPORABNIK', 0, NULL),
    ('eva', 'eva@mail.si', '$2a$10$xBz9yb8YHuFiUddJJTyk/.AXK7/9uHJuJ.qNbMTwGOdP2Ro7hcl9K', 'UPORABNIK', 0, NULL),
    ('admin', 'admin@mail.si', '$2a$10$uTnRiNKvALpaA1aLM7b8yOUCP7AyFRr72cLzc901BUfT4QY4Lk2gy', 'ADMINISTRATOR', 0, NULL);

INSERT INTO strosek (naziv, opomba, znesek, datum, kategorija_id, uporabnik_id)
SELECT v.naziv, v.opomba, v.znesek, v.datum::date, k.id, u.id
FROM (VALUES
    (1, 'ana', 'Najemnina', 'Oktober', 300.00, '2026-10-01', 'Stanovanje'),
    (2, 'ana', 'Tedenska nabava', 'Hofer', 47.20, '2026-10-14', 'Hrana'),
    (3, 'ana', 'Športni copati', '', 64.00, '2026-10-22', 'Oblačila'),
    (4, 'ana', 'Najemnina', 'November', 300.00, '2026-11-01', 'Stanovanje'),
    (5, 'ana', 'Mesečna vozovnica', 'Marprom', 45.00, '2026-11-02', 'Prevoz'),
    (6, 'ana', 'Tedenska nabava', 'Mercator', 72.15, '2026-11-03', 'Hrana'),
    (7, 'ana', 'Kosilo', 'Študentski bon', 3.80, '2026-11-04', 'Hrana'),
    (8, 'ana', 'Kino', 'Cineplexx', 8.50, '2026-11-06', 'Zabava'),
    (9, 'ana', 'Kosilo', 'Študentski bon', 4.20, '2026-11-07', 'Hrana'),
    (10, 'ana', 'Tedenska nabava', 'Lidl', 54.30, '2026-11-10', 'Hrana'),
    (11, 'ana', 'Vlak Maribor–Ljubljana', 'Povratna karta', 9.50, '2026-11-12', 'Prevoz'),
    (12, 'ana', 'Kava s prijatelji', '', 6.40, '2026-11-13', 'Zabava'),
    (13, 'ana', 'Zimska jakna', 'Sezonski popust', 89.99, '2026-11-15', 'Oblačila'),
    (14, 'ana', 'Tedenska nabava', 'Spar', 61.75, '2026-11-17', 'Hrana'),
    (15, 'ana', 'Skripta za linearno algebro', 'Kopirnica', 7.50, '2026-11-18', 'Študij'),
    (16, 'ana', 'Kosilo', 'Študentski bon', 4.50, '2026-11-19', 'Hrana'),
    (17, 'ana', 'Zobozdravnik', 'Doplačilo', 25.00, '2026-11-20', 'Zdravje'),
    (18, 'ana', 'Rojstnodnevna večerja', '', 32.00, '2026-11-21', 'Zabava'),
    (19, 'ana', 'Tedenska nabava', 'Mercator', 58.90, '2026-11-24', 'Hrana'),
    (20, 'ana', 'Elektrika', 'Delež za november', 28.40, '2026-11-25', 'Stanovanje'),
    (21, 'ana', 'Bowling', '', 15.00, '2026-11-27', 'Zabava'),
    (22, 'ana', 'Kosilo', 'Študentski bon', 3.90, '2026-11-28', 'Hrana'),
    (23, 'ana', 'Internet', 'Mesečna naročnina', 19.99, '2026-11-30', 'Stanovanje'),
    (24, 'ana', 'Najemnina', 'December', 300.00, '2026-12-01', 'Stanovanje'),
    (25, 'ana', 'Mesečna vozovnica', 'Marprom', 45.00, '2026-12-01', 'Prevoz'),
    (26, 'ana', 'Tedenska nabava', 'Mercator', 68.40, '2026-12-01', 'Hrana'),
    (27, 'ana', 'Učbenik za RIS', 'Knjigarna', 45.00, '2026-12-01', 'Študij'),
    (28, 'ana', 'Kosilo', 'Študentski bon', 4.20, '2026-12-02', 'Hrana'),
    (29, 'ana', 'Vstopnica za koncert', 'Narodni dom', 95.00, '2026-12-02', 'Zabava'),
    (30, 'ana', 'Lekarna', 'Vitamini', 12.90, '2026-12-02', 'Zdravje'),
    (31, 'bor', 'Fitnes', 'Mesečna članarina', 35.00, '2026-11-05', 'Zdravje'),
    (32, 'bor', 'Videoigra', '', 59.99, '2026-11-20', 'Zabava'),
    (33, 'bor', 'Kosilo', 'Menza', 5.60, '2026-12-01', 'Hrana'),
    (34, 'bor', 'Tedenska nabava', 'Tuš', 83.10, '2026-12-01', 'Hrana'),
    (35, 'bor', 'Najemnina', 'December', 250.00, '2026-12-01', 'Stanovanje'),
    (36, 'bor', 'Bencin', '', 52.30, '2026-12-02', 'Prevoz')
) AS v(vrstni_red, uporabnik, naziv, opomba, znesek, datum, kategorija)
JOIN kategorija k ON k.naziv = v.kategorija
JOIN uporabnik u ON u.uporabnisko_ime = v.uporabnik
ORDER BY v.vrstni_red;

INSERT INTO proracun_uporabnika (znesek, kategorija_id, uporabnik_id)
SELECT v.znesek, k.id, u.id
FROM (VALUES
    ('ana', 'Hrana', 250.00),
    ('ana', 'Prevoz', 60.00),
    ('ana', 'Stanovanje', 350.00),
    ('ana', 'Zabava', 80.00),
    ('ana', 'Študij', 50.00),
    ('bor', 'Hrana', 200.00),
    ('bor', 'Prevoz', 80.00),
    ('bor', 'Zabava', 50.00)
) AS v(uporabnik, kategorija, znesek)
JOIN kategorija k ON k.naziv = v.kategorija
JOIN uporabnik u ON u.uporabnisko_ime = v.uporabnik;

COMMIT;
