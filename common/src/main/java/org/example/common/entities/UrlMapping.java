package org.example.common.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "urls")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UrlMapping {

    @Id
    private String shortCode;

    private String originalUrl;

    private Instant createdAt;

    @Indexed(expireAfter = "0s")
    private Instant expiresAt;
}