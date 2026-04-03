package com.IssueCampus.Cims.services.serviceImpl;

import java.net.MalformedURLException;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;

import com.IssueCampus.Cims.services.AiVerificationService;

@Service
public class AiVerificationServiceImpl implements AiVerificationService {

    private final ChatClient chatClient; 

    public AiVerificationServiceImpl(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public boolean inspectResolution(String originalDescription, String afterImageUrl) {
        try {
            // 1. Fetch the image from the Cloudinary URL
            Resource imageResource = new UrlResource(afterImageUrl);

            // 2. Craft the strict prompt for Gemini
            String promptText = """
                You are a strict campus maintenance inspector. 
                The original issue was reported as: "%s".
                Look at the provided image of the completed work. 
                Did the contractor successfully fix the issue described?
                Reply with ONLY the word 'YES' or 'NO'.
                """.formatted(originalDescription);

            // 3. Let Spring AI build the message and attach the media automatically!
            String response = chatClient.prompt()
                    .user(u -> u
                            .text(promptText)
                            .media(MimeTypeUtils.IMAGE_JPEG, imageResource) // Attaches without needing the Media class!
                    )
                    .call()
                    .content()
                    .trim()
                    .toUpperCase();

            // 4. Return true if Gemini says YES, false otherwise
            return response.contains("YES");

        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid image URL provided to AI: " + e.getMessage());
        }
    }
}