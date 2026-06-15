package tweetApp.service;

import tweetApp.dto.RetweetRequest;
import tweetApp.entity.Retweet;
import tweetApp.entity.Tweet;
import tweetApp.entity.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tweetApp.repository.RetweetRepository;
import tweetApp.repository.TweetRepository;
import tweetApp.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class RetweetService {

    private final RetweetRepository retweetRepository;
    private final UserRepository userRepository;
    private final TweetRepository tweetRepository;

    @Transactional
    public Retweet retweet(RetweetRequest request, Long userId ){
        User user=userRepository.findById(userId)
                .orElseThrow(()->new RuntimeException("User not found!"));
        Tweet tweet=tweetRepository.findById(request.getTweetId())
                .orElseThrow(()->new RuntimeException("Tweet not found!"));

        if (retweetRepository.existsByUserIdAndTweetId(userId, request.getTweetId())) {
            throw new RuntimeException("You already retweetered this tweet!");
        }

        Retweet retweet=new Retweet();
        retweet.setUser(user);
        retweet.setTweet(tweet);

        return retweetRepository.save(retweet);
    }

    @Transactional

    public void deleteRetweet(Long id, Long userId) {
        Retweet retweet = retweetRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Retweet not found!"));

        if(!retweet.getUser().getId().equals(userId)){
            throw new RuntimeException("You are not the owner of the retweet!");
        }

        retweetRepository.delete(retweet);

    }

    public void retweetTweet(Long tweetId, Long userId) {
    }
}
