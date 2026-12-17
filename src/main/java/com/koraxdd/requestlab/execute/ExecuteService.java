package com.koraxdd.requestlab.execute;

import com.koraxdd.requestlab.common.exception.RequestExecutionException;
import com.koraxdd.requestlab.execute.dto.ExecuteRequest;
import com.koraxdd.requestlab.execute.dto.ExecuteResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ExecuteService {
    private final RequestBuilder requestBuilder;
    private final HttpClient httpClient;
    private final UrlValidator urlValidator;

    public ExecuteService(RequestBuilder requestBuilder, UrlValidator urlValidator) {
        this.requestBuilder = requestBuilder;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.urlValidator = urlValidator;
    }

    public ExecuteResponse execute(ExecuteRequest executeRequest) {
        try {
            if (!urlValidator.validate(executeRequest.url())) {
                throw new RequestExecutionException(HttpStatus.BAD_REQUEST, "This address is restricted");
            }

            HttpRequest request = requestBuilder.buildHttpRequest(executeRequest);

            long start = System.nanoTime();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

            return mapToResponse(response, durationMs);
        } catch (HttpTimeoutException e) {
            throw new RequestExecutionException(HttpStatus.GATEWAY_TIMEOUT, "Request timed out");
        } catch (IOException e) {
            throw new RequestExecutionException(HttpStatus.BAD_GATEWAY, "Failed to connect to " + executeRequest.url());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RequestExecutionException(HttpStatus.SERVICE_UNAVAILABLE, "Request execution was interrupted");
        } catch (IllegalArgumentException e) {
            throw new RequestExecutionException(HttpStatus.BAD_REQUEST, "Invalid request: " + e.getMessage());
        }
    }

    private ExecuteResponse mapToResponse(HttpResponse<String> response, long durationMs) {
        Map<String, List<String>> headers = response.headers().map().entrySet().stream()
                .filter(entry -> !entry.getKey().startsWith(":"))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        return new ExecuteResponse(
                response.statusCode(),
                headers,
                response.body(),
                durationMs
        );
    }
}
