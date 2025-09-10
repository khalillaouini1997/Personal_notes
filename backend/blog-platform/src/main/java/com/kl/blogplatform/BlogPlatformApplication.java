package com.kl.blogplatform;

import com.kl.blogplatform.auth.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class) // Add this annotation
public class BlogPlatformApplication {

    public static void main(String[] args)
    {
        SpringApplication.run(BlogPlatformApplication.class, args);
    }

}
