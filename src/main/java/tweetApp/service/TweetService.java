package tweetApp.service;

import tweetApp.dto.TweetRequest;
import tweetApp.entity.Tweet;
import tweetApp.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tweetApp.repository.TweetRepository;
import tweetApp.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TweetService {
    private final TweetRepository tweetRepository;
    private final UserRepository userRepository;

    public Tweet createTweet(TweetRequest request, Long userId) {
        User user=userRepository.findById(userId)
                .orElseThrow(()-> new RuntimeException("user not found"));

        Tweet tweet=new Tweet();
        tweet.setContent(request.getContent());
        tweet.setUser(user);

        return tweetRepository.save(tweet);
    }

    public List<Tweet> findByUserId(Long userId) {
        if(!userRepository.existsById(userId)){
            throw new RuntimeException("user not found");
        }
        return tweetRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Tweet findById(Long id) {
        return tweetRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Tweet not fonud"));
    }

    public Tweet updateTweet(Long id, TweetRequest tweetRequest, Long userId) {
        Tweet tweet=tweetRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Tweet not found"));

        if(!tweet.getUser().getId().equals(userId)){
            throw new RuntimeException("You can only update your own tweets");
        }

        tweet.setContent(tweet.getContent());
        return tweetRepository.save(tweet);
    }

    public void deleteTweet(Long id, Long userId) {
        Tweet tweet=tweetRepository.findById(id)
                .orElseThrow(()->new RuntimeException("tweet not found!"));

        if(!tweet.getUser().getId().equals(userId)){
            throw new RuntimeException("You can only delete your own tweets!");
        }

        tweetRepository.delete(tweet);
    }

}
