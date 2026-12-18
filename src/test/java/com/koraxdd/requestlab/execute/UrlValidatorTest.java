package com.koraxdd.requestlab.execute;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

public class UrlValidatorTest {
    private final UrlValidator strict = new UrlValidator(false);

    @ParameterizedTest
    @ValueSource(strings = {
            "http://127.0.0.1",
            "http://localhost",
            "http://10.0.0.1",
            "http://169.254.169.254",
            "http://[::1]",
            "http://[fd00::1]",
            "file:///etc/passwd",
            "ftp://example.com",
            "http://0.0.0.0"
    })
    void blockRestrictedUrls(String url) {
        assertThat(strict.validate(url)).isFalse();
    }

    @Test
    void allowsPublicIp() {
        assertThat(strict.validate("http://93.184.216.34")).isTrue();
    }

    @Test
    void flagOn_allowsLocalhost() {
        assertThat(new UrlValidator(true).validate("http://localhost")).isTrue();
    }

    @Test
    void flagOn_stillBlockNonHttpSchemes() {
        assertThat(new UrlValidator(true).validate("file:///etc/passwd")).isFalse();
    }
}
