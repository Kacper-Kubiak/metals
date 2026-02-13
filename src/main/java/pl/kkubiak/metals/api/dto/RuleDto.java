package pl.kkubiak.metals.api.dto;

import pl.kkubiak.metals.domain.OperatorType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

public record RuleDto(
        Long id,
        @NotNull OperatorType operator,
        @NotBlank String operand
) {}
