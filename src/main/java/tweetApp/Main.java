package tweetApp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"tweetApp"})
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args); 
    }
}