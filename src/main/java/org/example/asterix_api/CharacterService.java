package org.example.asterix_api;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class CharacterService {
    private final CharacterRepository characterRepository;
    private final IdService idService;

    public CharacterService(CharacterRepository characterRepository, IdService idService) {
        this.characterRepository = characterRepository;
        this.idService = idService;
    }

    public List<Character> findAllCharacters() {
        return characterRepository.findAll();
    }

    public Optional<Character> findById(String id) {
        return characterRepository.findById(id);
    }

    public Character addCharacter(Character character) {
        validate(character);
        String id = idService.generateId();
        Character newCharacter = new Character(id, character.name().trim(), character.age(),
                character.profession().trim());
        return characterRepository.save(newCharacter);
    }

    public Character updateCharacter(Character updatedCharacter) {
        validate(updatedCharacter);
        if (updatedCharacter.id() == null || !characterRepository.existsById(updatedCharacter.id())) {
            throw new NoSuchElementException("Character not found: " + updatedCharacter.id());
        }
        return characterRepository.save(updatedCharacter);
    }

    public void deleteCharacter(String id) {
        if (!characterRepository.existsById(id)) {
            throw new NoSuchElementException("Character not found: " + id);
        }
        characterRepository.deleteById(id);
    }

    private void validate(Character character) {
        if (character == null) {
            throw new IllegalArgumentException("Character must not be null");
        }
        if (character.name() == null || character.name().isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        if (character.age() < 0 || character.age() > 150) {
            throw new IllegalArgumentException("Age must be between 0 and 150");
        }
        if (character.profession() == null || character.profession().isBlank()) {
            throw new IllegalArgumentException("Profession must not be blank");
        }
    }
}
