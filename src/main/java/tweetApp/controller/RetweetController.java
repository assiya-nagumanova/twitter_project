package tweetApp.controller;

import tweetApp.dto.RetweetRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tweetApp.security.JwtUtils;
import tweetApp.service.RetweetService;

@RestController
@RequestMapping("/retweet")
@RequiredArgsConstructor
public class RetweetController {

    private final RetweetService retweetService;
    private final JwtUtils jwtUtils;

    @PostMapping
    public ResponseEntity<String> retweetTweet(
            @RequestBody RetweetRequest request,
            @RequestHeader("Authorization") String authHeader) {
        Long userId = getUserIdFromToken(authHeader);
        retweetService.retweetTweet(request.getTweetId(), userId);
        return ResponseEntity.status(HttpStatus.CREATED).body("Tweet retweeted successfully!");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRetweet(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        Long userId = getUserIdFromToken(authHeader);
        retweetService.deleteRetweet(id, userId);
        return ResponseEntity.ok("Retweet deleted successfully!");
    }

    private Long getUserIdFromToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Invalid authorization header!");
        }
        String token = authHeader.substring(7);
        return jwtUtils.getUserIdFromToken(token);
    }
}
