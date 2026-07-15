package org.example.create.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.url")
public class UrlProperties {

    private Duration defaultTtl;
    private Duration maxTtl;
    private boolean allowPermanent;
    private String baseUrl;
}
