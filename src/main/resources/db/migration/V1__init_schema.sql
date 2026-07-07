CREATE TABLE cities
(
    id           BIGSERIAL    PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    latitude     DOUBLE PRECISION NOT NULL,
    longitude    DOUBLE PRECISION NOT NULL,
    timezone     VARCHAR(255) NOT NULL,
    country      VARCHAR(255) NOT NULL,
    country_code VARCHAR(10)  NOT NULL,
    district     VARCHAR(255)
);

CREATE TABLE users
(
    id        BIGSERIAL    PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    email     VARCHAR(255) NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,
    roles  VARCHAR(255) NOT NULL
);

CREATE TABLE user_favourite_places
(
    user_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    city_id BIGINT NOT NULL REFERENCES cities (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, city_id)
);