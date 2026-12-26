package org.example.asterix_api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

@RestController
@RequestMapping("/asterix/characters")
public class CharacterController {

    private final CharacterService characterService;

    public CharacterController(CharacterService characterService) {
        this.characterService = characterService;
    }

    // GET /asterix/characters
    @GetMapping
    public ResponseEntity<List<Character>> getAllCharacters() {
        return ResponseEntity.ok(characterService.findAllCharacters());
    }

    // GET /asterix/characters/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Character> getCharacterById(@PathVariable("id") String id) {
        Optional<Character> character = characterService.findById(id);
        return character.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /asterix/characters
    @PostMapping
    public ResponseEntity<Character> addCharacter(@RequestBody Character character) {
        Character created = characterService.addCharacter(character);
        return ResponseEntity
                .created(URI.create("/asterix/characters/" + created.id()))
                .body(created);
    }

    // PUT /asterix/characters/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Character> updateCharacter(@PathVariable("id") String id, @RequestBody Character character) {
        if (!id.equals(character.id())) {
            return ResponseEntity.badRequest().build();  // The ID in the path and body must match
        }
        return ResponseEntity.ok(characterService.updateCharacter(character));
    }

    // DELETE /asterix/characters/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCharacter(@PathVariable("id") String id) {
        characterService.deleteCharacter(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
    }
}
