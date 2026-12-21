package com.koraxdd.requestlab.request.dto;

import com.koraxdd.requestlab.execute.enums.RequestMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SavedRequestRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name can't be longer than 100 characters")
        String name,

        @NotNull(message = "Method is required")
        RequestMethod method,

        @NotBlank(message = "Url is required")
        @Size(max = 2048, message = "Url can't be longer than 2048 characters")
        String url,

        @NotNull(message = "Headers are required")
        List<HeaderRow> headers,

        String body
) {
    public SavedRequestRequest {
        if (headers == null) {
            headers = List.of();
        }
    }
}
