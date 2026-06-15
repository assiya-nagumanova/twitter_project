package tweetApp.service;

import tweetApp.dto.CommentRequest;
import tweetApp.entity.Comment;
import tweetApp.entity.Tweet;
import tweetApp.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tweetApp.repository.CommentRepository;
import tweetApp.repository.TweetRepository;
import tweetApp.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final TweetRepository tweetRepository;
    private UserRepository userRepository;

    public Comment createComment(CommentRequest request, Long  userId) {
        User user=userRepository.findById(userId)
                .orElseThrow(()->new RuntimeException("User not found!"));
        Tweet tweet= tweetRepository.findById(request.getTweetId())
                .orElseThrow(()->new RuntimeException("Tweet not found!"));

        Comment comment=new Comment();
        comment.setContent(request.getContent());
        comment.setUser(user);
        comment.setTweet(tweet);

        return commentRepository.save(comment);
    }

    public Comment updateComment(Long id, CommentRequest request, Long userId) {
        Comment comment=commentRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Comment not found!"));
        if (!comment.getId().equals(userId)){
            throw new RuntimeException("You are not allowed to update this comment");
        }
        comment.setContent(request.getContent());
        return commentRepository.save(comment);
    }

    public void deleteComment(Long id, Long userId) {
        Comment comment=commentRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Comment not found!"));

        if(!comment.getUser().getId().equals(userId) &&
        !comment.getTweet().getUser().getId().equals(userId)) {
        throw new RuntimeException("Only comment owner or tweet owner can delete this comment!");
        }
        commentRepository.delete(comment);
    }

}
