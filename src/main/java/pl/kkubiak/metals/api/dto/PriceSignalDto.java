package pl.kkubiak.metals.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PriceSignalDto(
        @NotBlank(message = "ItemType is required") String itemType,
        @NotBlank(message = "Price is required") @Pattern(regexp = "^\\d+(\\.\\d{2})$", message = "Price must be a number with 2 decimal places") String price
) {}
