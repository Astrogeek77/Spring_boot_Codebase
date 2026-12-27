package com.sope.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;

public record AddItemRequest(

        @NotBlank
        @Size(max = 30)
        String sku,

        @NotNull
        @Positive
        @Max(100)
        Integer quantity

) {}