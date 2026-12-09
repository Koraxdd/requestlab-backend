package com.koraxdd.requestlab.execute.dto;

import com.koraxdd.requestlab.execute.enums.RequestMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

public record ExecuteRequest(
        @NotNull(message = "Method is required")
        RequestMethod method,

        @NotBlank(message = "Url is required")
        @Size(max = 2048)
        String url,

        Map<String, List<String>> headers,

        String body
) {
}
