package com.koraxdd.requestlab.execute;

import com.koraxdd.requestlab.execute.dto.ExecuteRequest;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpRequest;
import java.time.Duration;

@Component
public class RequestBuilder {
    public HttpRequest buildHttpRequest(ExecuteRequest executeRequest) {
        HttpRequest.BodyPublisher bodyPublisher = executeRequest.body() == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(executeRequest.body());

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(executeRequest.url()))
                .method(
                        executeRequest.method().toString(),
                        bodyPublisher
                )
                .timeout(Duration.ofSeconds(30));

        if (executeRequest.headers() != null) {
            executeRequest.headers().forEach((key, values) -> {
                values.forEach(value -> requestBuilder.header(key, value));
            });
        }

        return requestBuilder.build();
    }
}
