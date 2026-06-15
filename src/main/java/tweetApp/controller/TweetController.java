package tweetApp.controller;


import tweetApp.dto.TweetRequest;
import tweetApp.entity.Tweet;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tweetApp.security.JwtUtils;
import tweetApp.service.TweetService;

import java.util.List;

@RestController
@RequestMapping("/tweets")
@RequiredArgsConstructor
public class TweetController {

    private final TweetService tweetService;
    private final JwtUtils jwtUtils;

    @PostMapping
    public ResponseEntity<Tweet> createTweet(@RequestBody TweetRequest request,
                                             @RequestHeader("Authorization") String authHeader) {
        Long userId= getUserIdFromToken(authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(tweetService.createTweet(request,userId));
    }

    @GetMapping("/findByUserId")
    public ResponseEntity<List<Tweet>> findByUserId(@RequestParam Long userId) {
        return ResponseEntity.ok(tweetService.findByUserId(userId));
    }

    @GetMapping("/findById")
    public ResponseEntity<Tweet> findById(@RequestParam Long id) {
        return ResponseEntity.ok(tweetService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tweet> updateTweet(@PathVariable Long id,
                                             @Valid @RequestBody TweetRequest request,
                                             @RequestHeader("Authorization") String authHeader) {
        Long userId= getUserIdFromToken(authHeader);
        return ResponseEntity.ok(tweetService.updateTweet(id,request,userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTweet(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        Long userId = getUserIdFromToken(authHeader);
        tweetService.deleteTweet(id, userId);
        return ResponseEntity.ok("Tweet deleted successfully!");
    }

    private Long getUserIdFromToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Invalid authorization header!");
        }
        String token = authHeader.substring(7);
        return jwtUtils.getUserIdFromToken(token);
    }
}
