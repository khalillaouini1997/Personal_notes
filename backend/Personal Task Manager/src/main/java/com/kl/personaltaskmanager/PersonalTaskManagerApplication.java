package com.kl.personaltaskmanager;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PersonalTaskManagerApplication {

    public static void main(String[] args) {
        // Try to load .env file, but don't fail if it doesn't exist
        try {
            Dotenv dotenv = Dotenv.load();
            System.setProperty("DB_URL", dotenv.get("DB_URL"));
            System.setProperty("DB_USERNAME", dotenv.get("DB_USERNAME"));
            System.setProperty("DB_PASSWORD", dotenv.get("DB_PASSWORD"));
            System.setProperty("jwt.secret", dotenv.get("JWT_SECRET"));
            System.setProperty("jwt.expiration-ms", dotenv.get("JWT_EXPIRATION"));
        } catch (Exception e) {
            // .env file not found, use system environment variables instead
            System.out.println("No .env file found, using system environment variables");
        }
        SpringApplication.run(PersonalTaskManagerApplication.class, args);
    }

}
