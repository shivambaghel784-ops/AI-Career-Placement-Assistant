package com.shivam.careerassistant.controller;

import com.shivam.careerassistant.service.OllamaService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ollama")
public class OllamaTestController {

    private final OllamaService ollamaService;

    public OllamaTestController(OllamaService ollamaService) {
        this.ollamaService = ollamaService;
    }

    @GetMapping("/test")
    public String testOllama() {
        return ollamaService.generateResponse(
                "Introduce yourself in one short sentence."
        );
    }
}
