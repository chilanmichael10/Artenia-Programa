package com.artenia.api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class InicioController {

    @GetMapping("/api/inicio")
    public Map<String, String> inicio() {
        return Map.of(
            "proyecto", "ARTENIA",
            "mensaje", "Backend funcionando correctamente",
            "estado", "ACTIVO"
        );
    }
}