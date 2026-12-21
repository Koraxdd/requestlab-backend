package com.koraxdd.requestlab.collection.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CollectionRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name can't be longer than 100 characters")
        String name
) {
}
