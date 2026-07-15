package org.example.create.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;

@Getter
@Setter
public class ShortenRequestDTO {

    @NotBlank(message = "URL cannot be empty")
    @Pattern(
            regexp = "^(https?)://.+$",
            message = "URL must start with http:// or https://"
    )
    @JsonProperty("url")
    private String url;

    @Pattern(
            regexp = "^[A-Za-z0-9_-]{3,32}$",
            message = "Alias must contain only letters, digits, '-' or '_'."
    )
    private String alias;

    private Duration ttl;

}