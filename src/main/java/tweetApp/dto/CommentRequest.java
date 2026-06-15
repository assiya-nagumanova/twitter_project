package tweetApp.dto;

import lombok.Data;

@Data
public class CommentRequest {
    private Long tweetId;
    private String content;
}
