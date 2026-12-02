CREATE DATABASE IF NOT EXISTS nmp_music;
USE nmp_music;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    bio VARCHAR(255) DEFAULT 'Listening on SoundWave',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO users (id, name, email, password, bio) VALUES
(1, 'Agus Pratama', 'agus@gmail.com', '123456', 'Indie & pop listener'),
(2, 'Wijaya', 'wijaya@gmail.com', '123456', 'Late night acoustic'),
(3, 'Alex Tan', 'alex@gmail.com', '123456', 'Coding & chill beats');

CREATE TABLE IF NOT EXISTS artists (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    genre VARCHAR(50) NOT NULL,
    bio TEXT NOT NULL,
    monthly_listeners INT DEFAULT 0,
    image_url VARCHAR(255) NOT NULL
);

INSERT INTO artists (id, name, genre, bio, monthly_listeners, image_url) VALUES
(1, 'Mahalini', 'Pop', 'Mahalini Raharja is an Indonesian singer-songwriter known for her heartfelt pop ballads.', 8450000, 'http://10.0.2.2/UAS_music/images/mahalini.png'),
(2, 'Tulus', 'Pop', 'Muhammad Tulus is an Indonesian singer and songwriter celebrated for his warm baritone and poetic storytelling.', 9120000, 'http://10.0.2.2/UAS_music/images/tulus.png'),
(3, 'Hindia', 'Indie', 'Hindia is the solo moniker of Indonesian musician Baskara Putra, blending alternative rock with honest reflections on modern life.', 5340000, 'http://10.0.2.2/UAS_music/images/hindia.png'),
(4, 'Nadin Amizah', 'Indie', 'Indonesian folk-pop singer-songwriter recognized for her delicate vocals and intimate acoustic arrangements.', 6210000, 'http://10.0.2.2/UAS_music/images/nadin.png'),
(5, 'Taylor Swift', 'Pop', 'American singer-songwriter whose narrative songwriting spans country, pop, and indie-folk.', 89500000, 'http://10.0.2.2/UAS_music/images/taylor.png'),
(6, 'Coldplay', 'Rock', 'British rock band formed in London in 1997, known for stadium anthems and melodic piano-driven rock.', 76400000, 'http://10.0.2.2/UAS_music/images/coldplay.png');

CREATE TABLE IF NOT EXISTS playlists (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    subtitle VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    image_url VARCHAR(255) NOT NULL,
    num_likes INT DEFAULT 0
);

INSERT INTO playlists (id, title, subtitle, description, image_url, num_likes) VALUES
(1, 'Lagu Galau Indonesia', 'Teman terbaik saat patah hati', 'Kumpulan balada pop Indonesia paling menyentuh. Cover: Mahalini', 'http://10.0.2.2/UAS_music/images/galau_indo.png', 412),
(2, 'Today''s Top Hits', 'The hottest 50', 'Taylor Swift is on top of the Hottest 50!', 'http://10.0.2.2/UAS_music/images/top_barat.png', 875),
(3, 'Indie Senja', 'Santai sore tanpa terburu-buru', 'Suara lembut folk dan indie lokal untuk menemani waktu istirahatmu.', 'http://10.0.2.2/UAS_music/images/indie_senja.png', 329),
(4, 'All Out 2010s', 'The biggest songs of the 2010s', 'Anthem pop dan rock terbaik yang menemani dekade 2010-an.', 'http://10.0.2.2/UAS_music/images/all_out_2010s.png', 540);

CREATE TABLE IF NOT EXISTS songs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    song_name VARCHAR(100) NOT NULL,
    artist VARCHAR(100) NOT NULL,
    album VARCHAR(100) NOT NULL,
    genre VARCHAR(50) NOT NULL,
    duration VARCHAR(10) NOT NULL,
    image_url VARCHAR(255) NOT NULL
);

INSERT INTO songs (id, song_name, artist, album, genre, duration, image_url) VALUES
(1, 'Sial', 'Mahalini', 'Fabula', 'Pop', '04:03', 'http://10.0.2.2/UAS_music/images/sial.png'),
(2, 'Hati-Hati di Jalan', 'Tulus', 'Manusia', 'Pop', '04:02', 'http://10.0.2.2/UAS_music/images/manusia.png'),
(3, 'Komang', 'Raim Laode', 'Komang', 'Indie', '03:42', 'http://10.0.2.2/UAS_music/images/komang.png'),
(4, 'Bertaut', 'Nadin Amizah', 'Selamat Ulang Tahun', 'Indie', '05:15', 'http://10.0.2.2/UAS_music/images/bertaut.png'),
(5, 'Evaluasi', 'Hindia', 'Menari dengan Bayangan', 'Indie', '03:14', 'http://10.0.2.2/UAS_music/images/evaluasi.png'),
(6, 'Cruel Summer', 'Taylor Swift', 'Lover', 'Pop', '02:58', 'http://10.0.2.2/UAS_music/images/lover.png'),
(7, 'As It Was', 'Harry Styles', 'Harry''s House', 'Pop', '02:47', 'http://10.0.2.2/UAS_music/images/as_it_was.png'),
(8, 'Yellow', 'Coldplay', 'Parachutes', 'Rock', '04:26', 'http://10.0.2.2/UAS_music/images/yellow.png'),
(9, 'Fix You', 'Coldplay', 'X&Y', 'Rock', '04:55', 'http://10.0.2.2/UAS_music/images/fix_you.png'),
(10, 'Perfect', 'Ed Sheeran', 'Divide', 'Pop', '04:23', 'http://10.0.2.2/UAS_music/images/perfect.png');

CREATE TABLE IF NOT EXISTS playlists_songs (
    playlists_id INT NOT NULL,
    songs_id INT NOT NULL,
    PRIMARY KEY (playlists_id, songs_id),
    FOREIGN KEY (playlists_id) REFERENCES playlists(id) ON DELETE CASCADE,
    FOREIGN KEY (songs_id) REFERENCES songs(id) ON DELETE CASCADE
);

INSERT INTO playlists_songs (playlists_id, songs_id) VALUES
(1, 1), (1, 2), (1, 4),
(2, 6), (2, 7), (2, 10),
(3, 3), (3, 4), (3, 5),
(4, 5), (4, 8), (4, 9);

CREATE TABLE IF NOT EXISTS user_liked_songs (
    user_id INT NOT NULL,
    song_id INT NOT NULL,
    PRIMARY KEY (user_id, song_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (song_id) REFERENCES songs(id) ON DELETE CASCADE
);

INSERT INTO user_liked_songs (user_id, song_id) VALUES
(1, 1), (1, 2), (1, 5);