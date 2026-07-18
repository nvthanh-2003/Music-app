CREATE DATABASE IF NOT EXISTS `music_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `music_db`;

-- Tạm thời tắt kiểm tra khóa ngoại để quá trình DROP/CREATE không bị lỗi ràng buộc
SET FOREIGN_KEY_CHECKS = 0;

-- 1. XÓA CÁC BẢNG NẾU ĐÃ TỒN TẠI (Theo thứ tự an toàn)
DROP TABLE IF EXISTS `playlist_song`;
DROP TABLE IF EXISTS `playlist`;
DROP TABLE IF EXISTS `song`;
DROP TABLE IF EXISTS `genre`;
DROP TABLE IF EXISTS `user`;

-- 2. TẠO LẠI CÁC BẢNG

CREATE TABLE `genre` (
                         `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
                         `name` VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Bảng Bài hát (Song)
CREATE TABLE `song` (
                        `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
                        `title` VARCHAR(255) NOT NULL,
                        `artist` VARCHAR(255),
                        `cover_url` VARCHAR(255),
                        `audio_url` VARCHAR(255),
                        `genre_id` BIGINT,
                        CONSTRAINT `fk_song_genre` FOREIGN KEY (`genre_id`) REFERENCES `genre` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Bảng Người dùng (User) - ĐÃ CẬP NHẬT THÊM CỘT ROLE
CREATE TABLE `user` (
                        `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
                        `username` VARCHAR(255) NOT NULL UNIQUE,
                        `password` VARCHAR(255) NOT NULL,
                        `role` VARCHAR(50) NOT NULL DEFAULT 'USER' -- Vai trò mặc định là USER, có thể nhận giá trị 'ADMIN'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Bảng Playlist
CREATE TABLE `playlist` (
                            `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
                            `name` VARCHAR(255) NOT NULL,
                            `user_id` BIGINT,
                            CONSTRAINT `fk_playlist_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `user` (`id`, `username`, `password`, `role`) VALUES
                                                              (1, 'admin', 'admin123', 'ADMIN'), -- Tài khoản quản trị viên
                                                              (2, 'user_test', 'user123', 'USER'), -- Tài khoản thành viên thường
                                                              (3, 'thanh_ngo', 'thanh2003', 'USER');

INSERT IGNORE INTO `genre` (`id`, `name`) VALUES
                                              (1, 'V-Pop'), (2, 'Rap Việt'), (3, 'Lofi/Chill'), (4, 'Dance/Remix');

INSERT IGNORE INTO `song` (`id`, `title`, `artist`, `cover_url`, `audio_url`, `genre_id`) VALUES
                                                                                              (1, 'Cao Ốc 20', 'B Ray', '/uploads/images/BRay.png', '/uploads/audio/caoc20.mp3', 2),
                                                                                              (2, 'Váy Cưới', 'Masew', '/uploads/images/Masew.png', '/uploads/audio/vaycuoi.mp3', 3),
                                                                                              (3, 'Ở Trong Khu Rừng', 'Nguyễn Hùng', '/uploads/images/NguyenHung.png', '/uploads/audio/otrongkhurung.mp3', 1),
                                                                                              (4, 'Đáng Ra Anh Không Nên', 'Đạt G', '/uploads/images/DatG.png', '/uploads/audio/dangraanhkhongnen.mp3', 1);

SET FOREIGN_KEY_CHECKS = 1;

UPDATE `user` SET `role` = 'ROLE_ADMIN' WHERE `username` = 'admin';
UPDATE `user` SET `role` = 'ROLE_USER' WHERE `role` = 'USER';

update user set role = 'ROLE_ADMIN' where id = 4