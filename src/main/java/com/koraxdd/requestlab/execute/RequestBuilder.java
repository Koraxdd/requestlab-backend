package com.koraxdd.requestlab.execute;

import com.koraxdd.requestlab.execute.dto.ExecuteRequest;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpRequest;

@Component
public class RequestBuilder {
    private final ObjectMapper objectMapper;

    public RequestBuilder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public HttpRequest buildHttpRequest(ExecuteRequest executeRequest) {
        HttpRequest.BodyPublisher bodyPublisher;

        if (executeRequest.body() == null) {
            bodyPublisher = HttpRequest.BodyPublishers.noBody();
        } else {
            String json = objectMapper.writeValueAsString(executeRequest.body());
            bodyPublisher = HttpRequest.BodyPublishers.ofString(json);
        }

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(executeRequest.url()))
                .method(
                        executeRequest.method().toString(),
                        bodyPublisher
                );

        if (executeRequest.headers() != null) {
            executeRequest.headers().forEach((key, values) -> {
                values.forEach(value -> requestBuilder.header(key, value));
            });
        }

        return requestBuilder.build();
    }
}
