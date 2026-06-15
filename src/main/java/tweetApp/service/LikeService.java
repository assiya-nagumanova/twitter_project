package tweetApp.service;

import tweetApp.dto.LikeRequest;
import tweetApp.entity.Like;
import tweetApp.entity.Tweet;
import tweetApp.entity.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tweetApp.repository.LikeRepository;
import tweetApp.repository.TweetRepository;
import tweetApp.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final UserRepository userRepository;
    private final TweetRepository tweetRepository;

    @Transactional
    public String likeTweet(LikeRequest request, Long userId){
        User user=userRepository.findById(userId)
                .orElseThrow((()-> new RuntimeException("User not found!")));

        Tweet tweet= tweetRepository.findById(request.getTweetId())
                .orElseThrow(()-> new RuntimeException("Tweet not found!"));

        if(likeRepository.existsByUserIdAndTweetId(userId, request.getTweetId())){
            throw new RuntimeException("You already liked this tweet!");
        }

        Like like=new Like();
        like.setUser(user);
        like.setTweet(tweet);
        likeRepository.save(like);

        return "Tweet likes successfully!";
    }

    @Transactional
    public String dislikeTweet(LikeRequest request, Long userId){
        Like like= likeRepository.findByUserIdAndTweetId(userId, request.getTweetId())
                .orElseThrow(()-> new RuntimeException("You haven't liked this tweet!"));

        likeRepository.delete(like);
        return "Like removed successfully!";
    }

    public void likeTweet(Long tweetId, Long userId) {
    }

    public void dislikeTweet(Long tweetId, Long userId) {
    }
}
