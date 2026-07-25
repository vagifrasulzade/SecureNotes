package com.securenotes.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@ConfigurationProperties(prefix = "app")
@Component
public class AppProperties {

    private Security security = new Security();
    private Crypto crypto = new Crypto();
    private PublicLink publicLink = new PublicLink();

    @Data
    public static class Security {
        private Jwt jwt = new Jwt();

        @Data
        public static class Jwt {
            @NotBlank private String secret;
            @Positive private long accessTokenTtlSeconds = 3600;
            @NotBlank private String issuer = "securenotes";
        }
    }

    @Data
    public static class Crypto {
        @NotBlank private String masterKeyBase64;
        @Positive private int keyVersion = 1;
    }

    @Data
    public static class PublicLink {
        @NotBlank private String baseUrl;
    }
}
