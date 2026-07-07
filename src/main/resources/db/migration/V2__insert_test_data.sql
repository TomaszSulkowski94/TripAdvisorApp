INSERT INTO cities (name, latitude, longitude, timezone, country, country_code, district)
VALUES ('Warsaw', 52.2297, 21.0122, 'Europe/Warsaw', 'Poland', 'PL', 'Masovian'),
       ('Krakow', 50.0647, 19.9450, 'Europe/Warsaw', 'Poland', 'PL', 'Lesser Poland'),
       ('Gdansk', 54.3520, 18.6466, 'Europe/Warsaw', 'Poland', 'PL', 'Pomeranian'),
       ('Paris', 48.8566, 2.3522, 'Europe/Paris', 'France', 'FR', 'Ile-de-France'),
       ('London', 51.5074, -0.1278, 'Europe/London', 'United Kingdom', 'GB', 'Greater London'),
       ('Berlin', 52.5200, 13.4050, 'Europe/Berlin', 'Germany', 'DE', 'Brandenburg'),
       ('Rome', 41.9028, 12.4964, 'Europe/Rome', 'Italy', 'IT', 'Lazio'),
       ('Barcelona', 41.3851, 2.1734, 'Europe/Madrid', 'Spain', 'ES', 'Catalonia'),
       ('Amsterdam', 52.3676, 4.9041, 'Europe/Amsterdam', 'Netherlands', 'NL', 'North Holland'),
       ('Prague', 50.0755, 14.4378, 'Europe/Prague', 'Czech Republic', 'CZ', 'Bohemia'),
       ('Vienna', 48.2082, 16.3738, 'Europe/Vienna', 'Austria', 'AT', 'Vienna'),
       ('Lisbon', 38.7169, -9.1395, 'Europe/Lisbon', 'Portugal', 'PT', 'Lisboa'),
       ('Tokyo', 35.6762, 139.6503, 'Asia/Tokyo', 'Japan', 'JP', 'Kanto'),
       ('New York', 40.7128, -74.0060, 'America/New_York', 'United States', 'US', 'New York'),
       ('Sydney', -33.8688, 151.2093, 'Australia/Sydney', 'Australia', 'AU', 'New South Wales');

INSERT INTO users (username, email, password, roles)
VALUES ('john', 'johndoe@example.com', '$2b$10$0FCgDk7t.3j.zJfbYmC7tOlON7yBR1D/sLa7ug2xAGiUAi77duOFy', 'ROLE_USER'), --password123--
       ('anna', 'anna@sample.com', '$2b$10$omRPKWsbAHj9UsQq/J8wnO1.4CppAUgkRTzRu41DQof93e9ZjhH32', 'ROLE_USER'), --test123--
       ('admin', 'admin', '$2b$10$TbeBy3G9ekFllwoqUTvvTu6AD/Wiy6DuzoBcXocDAowMNJPdCjFUe', 'ROLE_ADMIN'); --admin123--

INSERT INTO user_favourite_places (user_id, city_id)
VALUES (1, 4),
       (1, 5),
       (1, 7),
       (2, 1),
       (2, 8),
       (2, 13),
       (3, 1),
       (3, 2);