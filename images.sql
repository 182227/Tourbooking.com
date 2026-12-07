USE tour_booking;

UPDATE tours SET image_url = '/images/bagan.jpg'   WHERE title = 'Bagan temples';
UPDATE tours SET image_url = '/images/inle.jpg'    WHERE title = 'Inle Lake escape';
UPDATE tours SET image_url = '/images/ngapali.jpg' WHERE title = 'Ngapali beach';

SELECT id, title, image_url FROM tours;
