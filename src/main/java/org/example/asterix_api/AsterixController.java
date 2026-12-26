package org.example.asterix_api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Small API index. The character endpoints themselves live in
 * {@link CharacterController} under /asterix/characters.
 * (Previously this controller also mapped GET /asterix/characters,
 * which clashed with CharacterController's identical mapping.)
 */
@RestController
@RequestMapping("/asterix")
public class AsterixController {

    @GetMapping
    public Map<String, String> index() {
        return Map.of(
                "name", "Asterix API",
                "characters", "/asterix/characters");
    }
}
