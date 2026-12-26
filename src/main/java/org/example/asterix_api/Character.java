package org.example.asterix_api;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "characters")
public record Character(
        @Id String id,
        String name,
        int age,
        String profession) {
}
