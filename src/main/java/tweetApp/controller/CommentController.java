package tweetApp.controller;

import tweetApp.dto.CommentRequest;
import tweetApp.entity.Comment;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tweetApp.security.JwtUtils;
import tweetApp.service.CommentService;

import static org.springframework.http.ResponseEntity.ok;

@RestController
@RequestMapping("/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final JwtUtils jwtUtils;

    @PostMapping
    public ResponseEntity<Comment> createComment(@Valid @RequestBody CommentRequest request,
                                                 @RequestHeader("Authorization") String authHeader) {

        Long userId= getUserIdFromToken(authHeader);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.createComment(request,userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Comment> updateComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request,
            @RequestHeader("Authorization") String authHeader){
        Long userId = getUserIdFromToken(authHeader);
        return ok(commentService.updateComment(id,request,userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteComment(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader){
        Long userId = getUserIdFromToken(authHeader);
        commentService.deleteComment(id,userId);
        return ResponseEntity.ok("Comment deleted successfully!");
    }

    private Long getUserIdFromToken(String authHeader) {
        if(authHeader== null || !authHeader.startsWith("Bearer ")){
            throw new RuntimeException("Invalid authorization header!");
        }

        String token= authHeader.substring(7);
        return jwtUtils.getUserIdFromToken(token);
    }
}
