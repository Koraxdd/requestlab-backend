package com.koraxdd.requestlab.request.dto;

import com.koraxdd.requestlab.execute.enums.RequestMethod;

import java.util.List;
import java.util.UUID;

public record SavedRequestResponse(
        UUID id,
        UUID collectionId,
        String name,
        RequestMethod method,
        String url,
        List<HeaderRow> headers,
        String body
) {
}
