package org.example.create.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ShortenResponseDTO {

    private String shortCode;

    private String shortUrl;
}