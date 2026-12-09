CREATE DATABASE db_barcelona;
USE db_barcelona;

CREATE TABLE pemain (
    no_punggung INT PRIMARY KEY,
    nama        VARCHAR(50) NOT NULL,
    posisi      VARCHAR(20) NOT NULL
);

INSERT INTO pemain VALUES
(8,  'Pedri',       'Gelandang'),
(10, 'Lamine Yamal', 'Penyerang'),
(11, 'Raphinha',    'Penyerang'),
(21, 'Frenkie de Jong', 'Gelandang');
