package tweetApp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tweetApp.dto.TweetRequest;
import tweetApp.entity.Tweet;
import tweetApp.entity.User;
import tweetApp.repository.TweetRepository;
import tweetApp.repository.UserRepository;
import tweetApp.service.TweetService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TweetServiceTest {

    @Mock
    private TweetRepository tweetRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TweetService tweetService;

    private User user;
    private Tweet tweet;
    private TweetRequest request;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        tweet = new Tweet();
        tweet.setId(10L);
        tweet.setContent("old content");
        tweet.setUser(user);

        request = new TweetRequest();
        request.setContent("new content");
    }

    @Test
    void createTweet_shouldSaveTweet_whenUserExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(tweetRepository.save(any(Tweet.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Tweet result = tweetService.createTweet(request, 1L);

        assertNotNull(result);
        assertEquals("new content", result.getContent());
        assertEquals(user, result.getUser());
        verify(userRepository).findById(1L);
        verify(tweetRepository).save(any(Tweet.class));
    }

    @Test
    void createTweet_shouldThrow_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> tweetService.createTweet(request, 1L));

        assertEquals("user not found", ex.getMessage());
        verify(tweetRepository, never()).save(any());
    }

    @Test
    void findByUserId_shouldReturnTweets_whenUserExists() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(tweetRepository.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(tweet));

        List<Tweet> result = tweetService.findByUserId(1L);

        assertEquals(1, result.size());
        assertEquals(tweet, result.get(0));
        verify(tweetRepository).findByUserIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void findByUserId_shouldThrow_whenUserNotFound() {
        when(userRepository.existsById(1L)).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> tweetService.findByUserId(1L));

        assertEquals("user not found", ex.getMessage());
        verify(tweetRepository, never()).findByUserIdOrderByCreatedAtDesc(anyLong());
    }

    @Test
    void findById_shouldReturnTweet_whenExists() {
        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));

        Tweet result = tweetService.findById(10L);

        assertEquals(tweet, result);
    }

    @Test
    void findById_shouldThrow_whenNotFound() {
        when(tweetRepository.findById(10L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> tweetService.findById(10L));

        assertEquals("Tweet not fonud", ex.getMessage());
    }

    @Test
    void updateTweet_shouldSaveTweet_whenOwnerMatches() {
        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));
        when(tweetRepository.save(any(Tweet.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Tweet result = tweetService.updateTweet(10L, request, 1L);

        assertNotNull(result);
        assertEquals("old content", result.getContent());
        verify(tweetRepository).save(tweet);
    }

    @Test
    void updateTweet_shouldThrow_whenOwnerDoesNotMatch() {
        User otherUser = new User();
        otherUser.setId(2L);
        tweet.setUser(otherUser);

        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> tweetService.updateTweet(10L, request, 1L));

        assertEquals("You can only update your own tweets", ex.getMessage());
        verify(tweetRepository, never()).save(any());
    }

    @Test
    void deleteTweet_shouldDelete_whenOwnerMatches() {
        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));
        doNothing().when(tweetRepository).delete(tweet);

        tweetService.deleteTweet(10L, 1L);

        verify(tweetRepository).delete(tweet);
    }

    @Test
    void deleteTweet_shouldThrow_whenOwnerDoesNotMatch() {
        User otherUser = new User();
        otherUser.setId(2L);
        tweet.setUser(otherUser);

        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> tweetService.deleteTweet(10L, 1L));

        assertEquals("You can only delete your own tweets!", ex.getMessage());
        verify(tweetRepository, never()).delete(any());
    }
}

