package tweetApp.controller;

import tweetApp.dto.LikeRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tweetApp.security.JwtUtils;
import tweetApp.service.LikeService;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;
    private final JwtUtils jwtUtils;

    @PostMapping("/like")
    public ResponseEntity<String> likeTweet(
            @RequestBody LikeRequest request,
            @RequestHeader("Authorization") String authHeader) {
        Long userId = getUserIdFromToken(authHeader);
        likeService.likeTweet(request.getTweetId(), userId);
        return ResponseEntity.status(HttpStatus.CREATED).body("Tweet liked successfully!");
    }

    @PostMapping("/dislike")
    public ResponseEntity<String> dislikeTweet(
            @RequestBody LikeRequest request,
            @RequestHeader("Authorization") String authHeader) {
        Long userId = getUserIdFromToken(authHeader);
        likeService.dislikeTweet(request.getTweetId(), userId);
        return ResponseEntity.ok("Like removed successfully!");
    }

    private Long getUserIdFromToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Invalid authorization header!");
        }
        String token = authHeader.substring(7);
        return jwtUtils.getUserIdFromToken(token);
    }
}

