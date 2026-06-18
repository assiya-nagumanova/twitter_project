package tweetApp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import tweetApp.entity.Tweet;
import tweetApp.entity.User;
import tweetApp.repository.TweetRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class TweetRepositoryTest {

    @Autowired
    private TweetRepository tweetRepository;

    @Autowired
    private TestEntityManager entityManager;

    private User testUser;

    @BeforeEach
    public void setup() {
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("password123");
        entityManager.persistAndFlush(testUser);
    }

    @Test
    public void testFindByUserId() {
        // Given
        Tweet tweet1 = new Tweet();
        tweet1.setContent("Test tweet 1");
        tweet1.setUser(testUser);
        tweet1.setCreatedAt(LocalDateTime.now());

        Tweet tweet2 = new Tweet();
        tweet2.setContent("Test tweet 2");
        tweet2.setUser(testUser);
        tweet2.setCreatedAt(LocalDateTime.now().plusSeconds(1));

        entityManager.persistAndFlush(tweet1);
        entityManager.persistAndFlush(tweet2);

        // When
        List<Tweet> results = tweetRepository.findByUserId(testUser.getId());

        // Then
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(t -> t.getUser().getId().equals(testUser.getId())));
    }

    @Test
    public void testFindByUserIdOrderByCreatedAtDesc() {
        // Given
        Tweet tweet1 = new Tweet();
        tweet1.setContent("First tweet");
        tweet1.setUser(testUser);
        tweet1.setCreatedAt(LocalDateTime.now().minusHours(1));

        Tweet tweet2 = new Tweet();
        tweet2.setContent("Second tweet");
        tweet2.setUser(testUser);
        tweet2.setCreatedAt(LocalDateTime.now());

        entityManager.persistAndFlush(tweet1);
        entityManager.persistAndFlush(tweet2);

        // When
        List<Tweet> results = tweetRepository.findByUserIdOrderByCreatedAtDesc(testUser.getId());

        // Then
        assertEquals(2, results.size());
        assertEquals("Second tweet", results.get(0).getContent());
        assertEquals("First tweet", results.get(1).getContent());
    }

    @Test
    public void testFindByUserIdEmpty() {
        // Given
        Long nonExistentUserId = 999L;

        // When
        List<Tweet> results = tweetRepository.findByUserId(nonExistentUserId);

        // Then
        assertTrue(results.isEmpty());
    }

    @Test
    public void testFindByUserIdOrderByCreatedAtDescEmpty() {
        // Given
        Long nonExistentUserId = 999L;

        // When
        List<Tweet> results = tweetRepository.findByUserIdOrderByCreatedAtDesc(nonExistentUserId);

        // Then
        assertTrue(results.isEmpty());
    }

    @Test
    public void testFindByIdExists() {
        // Given
        Tweet tweet = new Tweet();
        tweet.setContent("Find by ID test");
        tweet.setUser(testUser);
        entityManager.persistAndFlush(tweet);

        // When
        var result = tweetRepository.findById(tweet.getId());

        // Then
        assertTrue(result.isPresent());
        assertEquals("Find by ID test", result.get().getContent());
    }

    @Test
    public void testFindByIdNotExists() {
        // When
        var result = tweetRepository.findById(999L);

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    public void testSaveTweet() {
        // Given
        Tweet tweet = new Tweet();
        tweet.setContent("Save test");
        tweet.setUser(testUser);

        // When
        Tweet saved = tweetRepository.save(tweet);

        // Then
        assertNotNull(saved.getId());
        assertEquals("Save test", saved.getContent());
    }

    @Test
    public void testDeleteTweet() {
        // Given
        Tweet tweet = new Tweet();
        tweet.setContent("Delete test");
        tweet.setUser(testUser);
        entityManager.persistAndFlush(tweet);
        Long tweetId = tweet.getId();

        // When
        tweetRepository.delete(tweet);

        // Then
        assertTrue(tweetRepository.findById(tweetId).isEmpty());
    }
}
