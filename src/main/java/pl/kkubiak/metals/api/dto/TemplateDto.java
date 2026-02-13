package pl.kkubiak.metals.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TemplateDto(
        Long id,
        @NotBlank String title,
        @NotBlank String content,
        @NotNull @Size(min = 1) List<@NotBlank String> recipients,
        @NotNull @Valid List<@Valid RuleDto> rules
) {}
