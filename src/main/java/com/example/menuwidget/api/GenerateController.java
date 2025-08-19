package com.example.menuwidget.api;

import com.example.menuwidget.service.LLMService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class GenerateController implements WebMvcConfigurer {

    private final LLMService llmService;

    public GenerateController(LLMService llmService) {
        this.llmService = llmService;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**").allowedOrigins("*").allowedMethods("*");
    }

    public static record GenerateRequest(
            @NotBlank(message = "Item name cannot be blank")
            @Size(min = 3, max = 80, message = "Item name must be between 3 and 80 characters")
            @Pattern(
                    regexp = "^[A-Za-z0-9\\-\\\\s&()'/,.]+$",
                    message = "Invalid characters in item name"
            )
            String itemName,
            String model // "gpt-3.5" | "gpt-4" (optional)
    ) {}

    @PostMapping("/generate-item-details")
    public ResponseEntity<?> generate(@RequestBody GenerateRequest req,
                                      @RequestHeader(value = "X-Client-Id", required = false) String clientId) {
        // Very simple, demonstrative rate-limit (in-memory)
        if (!llmService.allowRequest(clientId)) {
            return ResponseEntity.status(429).body(Map.of("error", "Too Many Requests"));
        }
        var result = llmService.generate(req.itemName(), req.model());
        return ResponseEntity.ok(result);
    }
}
