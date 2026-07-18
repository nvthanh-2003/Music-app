package com.codegym.musicappmodule4.controller;

import com.codegym.musicappmodule4.entity.Song;
import com.codegym.musicappmodule4.entity.User;
import com.codegym.musicappmodule4.repository.SongRepository;
import com.codegym.musicappmodule4.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/playlist")
public class PlaylistController {

    @Autowired private UserRepository userRepository;
    @Autowired private SongRepository songRepository;

    @GetMapping("/add/{songId}")
    public String addToPlaylist(@PathVariable Long songId, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails != null) {
            User user = userRepository.findByUsername(userDetails.getUsername()).orElse(null);
            Song song = songRepository.findById(songId).orElse(null);
            if (user != null && song != null) {
                user.getPlaylistSongs().add(song);
                userRepository.save(user);
            }
        }
        return "redirect:/home";
    }

    @GetMapping("/remove/{songId}")
    public String removeFromPlaylist(@PathVariable Long songId, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails != null) {
            User user = userRepository.findByUsername(userDetails.getUsername()).orElse(null);
            Song song = songRepository.findById(songId).orElse(null);
            if (user != null && song != null) {
                user.getPlaylistSongs().remove(song);
                userRepository.save(user);
            }
        }
        return "redirect:/home?view=playlist";
    }
}