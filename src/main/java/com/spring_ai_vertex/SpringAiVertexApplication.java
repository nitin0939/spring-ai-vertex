package com.spring_ai_vertex;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringAiVertexApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringAiVertexApplication.class, args);
	}

    @Bean
    CommandLineRunner commandLineRunner(ChatClient.Builder builder){
        return args -> {
            String response = builder.build()
                    .prompt()
                    .user("Give me 5 reasons why java is better than python")
                    .call()
                    .content();
            System.out.println(response);
        };
    }
}
