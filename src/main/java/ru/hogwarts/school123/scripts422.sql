CREATE TABLE Car (
                     id SERIAL PRIMARY KEY,
                     brand VARCHAR(100) NOT NULL,
                     model VARCHAR(100) NOT NULL,
                     price NUMERIC(10, 2) NOT NULL
);

-- Таблица людей
CREATE TABLE Person (
                        id SERIAL PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        age INTEGER,
                        has_license BOOLEAN DEFAULT FALSE,
                        car_id INTEGER REFERENCES Car(id) ON DELETE SET NULL
);