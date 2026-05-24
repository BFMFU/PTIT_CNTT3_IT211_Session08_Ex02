
INSERT INTO flights (flight_number, departure_time, available_seats) VALUES
('VN123', DATE_ADD(NOW(), INTERVAL 2 DAY), 100),
('VN456', DATE_ADD(NOW(), INTERVAL 12 HOUR), 50),
('VN789', DATE_ADD(NOW(), INTERVAL 30 HOUR), 75);

