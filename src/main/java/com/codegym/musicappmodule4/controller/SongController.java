package com.codegym.musicappmodule4.controller;

import com.codegym.musicappmodule4.entity.Genre;
import com.codegym.musicappmodule4.entity.Song;
import com.codegym.musicappmodule4.entity.User;
import com.codegym.musicappmodule4.repository.GenreRepository;
import com.codegym.musicappmodule4.repository.SongRepository;
import com.codegym.musicappmodule4.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Controller
public class SongController {

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private UserRepository userRepository;

    private final String UPLOAD_DIR = "src/main/resources/static/uploads/";

    @GetMapping({"/", "/home"})
    public String home(@RequestParam(value = "search", required = false) String search,
                       @RequestParam(value = "genreId", required = false) Long genreId,
                       @RequestParam(value = "view", required = false) String view,
                       @AuthenticationPrincipal UserDetails userDetails,
                       Model model) {

        List<Genre> genres = genreRepository.findAll();
        model.addAttribute("genres", genres);
        boolean isAdmin = false;
        if (userDetails != null) {
            isAdmin = userDetails.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));
        }
        model.addAttribute("isAdmin", isAdmin);

        List<Song> songs;

        if ("playlist".equals(view)) {
            if (userDetails != null) {
                User user = userRepository.findByUsername(userDetails.getUsername()).orElse(null);
                if (user != null) {
                    songs = List.copyOf(user.getPlaylistSongs());
                } else {
                    songs = Collections.emptyList();
                }
            } else {
                return "redirect:/login";
            }
        } else if (genreId != null) {
            songs = songRepository.findByGenreId(genreId);
        } else if (search != null && !search.isEmpty()) {
            songs = songRepository.findByTitleContainingIgnoreCaseOrArtistContainingIgnoreCase(search, search);
        } else {
            songs = songRepository.findAll();
        }

        model.addAttribute("songs", songs);
        return "home";
    }

    @GetMapping("/admin/add")
    public String showAddForm(Model model) {
        model.addAttribute("song", new Song());
        model.addAttribute("genres", genreRepository.findAll());
        return "add-song";
    }

    @PostMapping("/admin/add")
    public String saveSong(@ModelAttribute Song song,
                           @RequestParam(value = "genreId", required = false) Long genreId, // Thêm required = false
                           @RequestParam("imageFile") MultipartFile imageFile,
                           @RequestParam("audioFile") MultipartFile audioFile) {
        try {
            // Kiểm tra xem có truyền genreId lên không
            if (genreId != null) {
                Genre genre = genreRepository.findById(genreId).orElse(null);
                song.setGenre(genre);
            }

            if (!imageFile.isEmpty()) {
                String imgFileName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
                Path imgPath = Paths.get(UPLOAD_DIR + "images/" + imgFileName);
                Files.createDirectories(imgPath.getParent());
                Files.copy(imageFile.getInputStream(), imgPath, StandardCopyOption.REPLACE_EXISTING);
                song.setCoverUrl("/uploads/images/" + imgFileName);
            } else {
                song.setCoverUrl("/uploads/images/default.png");
            }

            if (!audioFile.isEmpty()) {
                String audioFileName = UUID.randomUUID().toString() + "_" + audioFile.getOriginalFilename();
                Path audioPath = Paths.get(UPLOAD_DIR + "audio/" + audioFileName);
                Files.createDirectories(audioPath.getParent());
                Files.copy(audioFile.getInputStream(), audioPath, StandardCopyOption.REPLACE_EXISTING);
                song.setAudioUrl("/uploads/audio/" + audioFileName);
            }

            songRepository.save(song);

        } catch (IOException e) {
            e.printStackTrace();
            return "redirect:/admin/add?error";
        }

        return "redirect:/home";
    }


    @GetMapping("/admin/delete/{id}")
    public String deleteSong(@PathVariable Long id) {
        Song song = songRepository.findById(id).orElse(null);
        if (song != null) {
            try {
                if (song.getCoverUrl() != null && !song.getCoverUrl().contains("default.png")) {
                    Path coverPath = Paths.get("src/main/resources/static" + song.getCoverUrl());
                    Files.deleteIfExists(coverPath);
                }
                if (song.getAudioUrl() != null) {
                    Path audioPath = Paths.get("src/main/resources/static" + song.getAudioUrl());
                    Files.deleteIfExists(audioPath);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

            songRepository.deleteById(id);
        }
        return "redirect:/home";
    }
}