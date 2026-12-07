CREATE DATABASE IF NOT EXISTS tour_booking
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tour_booking;

DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS departures;
DROP TABLE IF EXISTS tour_inclusions;
DROP TABLE IF EXISTS itinerary_days;
DROP TABLE IF EXISTS tours;
DROP TABLE IF EXISTS destinations;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  full_name     VARCHAR(100) NOT NULL,
  email         VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  phone         VARCHAR(30),
  role          VARCHAR(20)  NOT NULL DEFAULT 'TRAVELER',
  CONSTRAINT chk_users_role CHECK (role IN ('TRAVELER', 'ADMIN'))
);

CREATE TABLE destinations (
  id      INT AUTO_INCREMENT PRIMARY KEY,
  name    VARCHAR(100) NOT NULL,
  country VARCHAR(100) NOT NULL
);

CREATE TABLE tours (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  destination_id INT NOT NULL,
  title          VARCHAR(150) NOT NULL,
  description    TEXT,
  duration_days  INT NOT NULL,
  price          DECIMAL(10,2) NOT NULL,
  image_url      VARCHAR(255),
  is_active      BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_tours_destination FOREIGN KEY (destination_id) REFERENCES destinations(id),
  CONSTRAINT chk_tours_price CHECK (price >= 0),
  CONSTRAINT chk_tours_days CHECK (duration_days > 0)
);

CREATE TABLE itinerary_days (
  id      INT AUTO_INCREMENT PRIMARY KEY,
  tour_id INT NOT NULL,
  day_no  INT NOT NULL,
  title   VARCHAR(150) NOT NULL,
  details TEXT,
  CONSTRAINT fk_itinerary_tour FOREIGN KEY (tour_id) REFERENCES tours(id) ON DELETE CASCADE
);

CREATE TABLE tour_inclusions (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  tour_id     INT NOT NULL,
  item        VARCHAR(150) NOT NULL,
  is_included BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_inclusions_tour FOREIGN KEY (tour_id) REFERENCES tours(id) ON DELETE CASCADE
);

CREATE TABLE departures (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  tour_id         INT NOT NULL,
  departure_date  DATE NOT NULL,
  total_seats     INT NOT NULL,
  seats_available INT NOT NULL,
  CONSTRAINT fk_departures_tour FOREIGN KEY (tour_id) REFERENCES tours(id) ON DELETE CASCADE,
  CONSTRAINT chk_departures_seats CHECK (seats_available >= 0 AND seats_available <= total_seats)
);

CREATE TABLE bookings (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  booking_ref  VARCHAR(20) NOT NULL UNIQUE,
  user_id      INT NOT NULL,
  departure_id INT NOT NULL,
  num_seats    INT NOT NULL,
  total_price  DECIMAL(10,2) NOT NULL,
  status       VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  booked_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_bookings_departure FOREIGN KEY (departure_id) REFERENCES departures(id),
  CONSTRAINT chk_bookings_seats CHECK (num_seats > 0),
  CONSTRAINT chk_bookings_status CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED'))
);

CREATE INDEX idx_tours_destination ON tours(destination_id);
CREATE INDEX idx_departures_date ON departures(departure_date);
CREATE INDEX idx_bookings_user ON bookings(user_id);

INSERT INTO destinations (name, country) VALUES
  ('Bagan', 'Myanmar'),
  ('Inle Lake', 'Myanmar'),
  ('Ngapali', 'Myanmar');

INSERT INTO tours (destination_id, title, description, duration_days, price) VALUES
  (1, 'Bagan temples', 'Explore the ancient temples of Bagan.', 3, 280.00),
  (2, 'Inle Lake escape', 'Boat trips, floating gardens and local villages.', 4, 420.00),
  (3, 'Ngapali beach', 'Relax on the beach in Rakhine State.', 5, 650.00);

INSERT INTO itinerary_days (tour_id, day_no, title, details) VALUES
  (1, 1, 'Arrive and Old Bagan', 'Check in, visit Old Bagan temples.'),
  (1, 2, 'Sunrise and Mount Popa', 'Sunrise viewpoint, then Mount Popa.'),
  (1, 3, 'Local market and departure', 'Market visit, then departure.');

INSERT INTO tour_inclusions (tour_id, item, is_included) VALUES
  (1, 'Hotel, breakfast and guide', TRUE),
  (1, 'Flights and travel insurance', FALSE);

INSERT INTO departures (tour_id, departure_date, total_seats, seats_available) VALUES
  (1, '2027-01-12', 20, 8),
  (1, '2027-01-26', 20, 20),
  (2, '2027-01-19', 15, 3),
  (3, '2027-02-02', 12, 0);
