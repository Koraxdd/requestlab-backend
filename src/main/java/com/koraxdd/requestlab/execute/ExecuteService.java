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
import java.util.concurrent.TimeUnit;

@Service
public class ExecuteService {
    private final RequestBuilder requestBuilder;
    private final HttpClient httpClient;

    public ExecuteService(RequestBuilder requestBuilder) {
        this.requestBuilder = requestBuilder;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public ExecuteResponse execute(ExecuteRequest executeRequest) {
        try {
            HttpRequest request = requestBuilder.buildHttpRequest(executeRequest);

            long start = System.nanoTime();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

            return mapToResponse(response, durationMs);
        } catch (HttpTimeoutException e) {
            throw new RequestExecutionException(HttpStatus.BAD_GATEWAY, "Request timed out");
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
        return new ExecuteResponse(
                response.statusCode(),
                response.headers().map(),
                response.body(),
                durationMs
        );
    }
}
