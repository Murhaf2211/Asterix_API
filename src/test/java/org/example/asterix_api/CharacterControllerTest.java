package org.example.asterix_api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CharacterControllerTest {

    private CharacterService characterService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        characterService = mock(CharacterService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new CharacterController(characterService)).build();
    }

    @Test
    void addCharacter_ShouldReturn201WithLocation() throws Exception {
        when(characterService.addCharacter(any(Character.class)))
                .thenReturn(new Character("generated-id", "Asterix", 35, "Krieger"));

        mockMvc.perform(post("/asterix/characters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asterix\",\"age\":35,\"profession\":\"Krieger\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/asterix/characters/generated-id"))
                .andExpect(jsonPath("$.id").value("generated-id"))
                .andExpect(jsonPath("$.name").value("Asterix"));
    }

    @Test
    void addCharacter_ShouldReturn400_WhenInvalid() throws Exception {
        when(characterService.addCharacter(any(Character.class)))
                .thenThrow(new IllegalArgumentException("Name must not be blank"));

        mockMvc.perform(post("/asterix/characters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"age\":35,\"profession\":\"Krieger\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Name must not be blank"));
    }

    @Test
    void updateCharacter_ShouldReturn404_WhenCharacterDoesNotExist() throws Exception {
        when(characterService.updateCharacter(any(Character.class)))
                .thenThrow(new NoSuchElementException("Character not found: missing"));

        mockMvc.perform(put("/asterix/characters/missing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"missing\",\"name\":\"Asterix\",\"age\":36,\"profession\":\"Krieger\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Character not found: missing"));
    }

    @Test
    void deleteCharacter_ShouldReturn404_WhenCharacterDoesNotExist() throws Exception {
        org.mockito.Mockito.doThrow(new NoSuchElementException("Character not found: missing"))
                .when(characterService).deleteCharacter("missing");

        mockMvc.perform(delete("/asterix/characters/missing"))
                .andExpect(status().isNotFound());
    }
}
