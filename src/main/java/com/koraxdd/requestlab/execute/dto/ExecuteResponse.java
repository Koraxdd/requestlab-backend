package com.koraxdd.requestlab.execute.dto;

import java.util.List;
import java.util.Map;

public record ExecuteResponse(
        int status,
        Map<String, List<String>> headers,
        String body,
        long durationMs
) {
}
