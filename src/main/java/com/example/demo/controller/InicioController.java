package com.example.demo.controller;

import com.example.demo.hypermedia.ArmazemLinks;
import com.example.demo.hypermedia.HalLink;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class InicioController {
    private final ArmazemLinks links;

    public InicioController(ArmazemLinks links) {
        this.links = links;
    }

    @Operation(summary = "Descobrir os recursos e ações da API")
    @GetMapping(path = "/", produces = {ArmazemLinks.HAL, "application/json"})
    public Map<String, Map<String, HalLink>> inicio() {
        return Map.of("_links", links.inicio());
    }
}
