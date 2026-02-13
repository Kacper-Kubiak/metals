package pl.kkubiak.metals.api.controller;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import pl.kkubiak.metals.api.dto.TemplateDto;
import pl.kkubiak.metals.service.TemplateService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/templates")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class TemplateController {

    TemplateService templateService;

    public TemplateController(TemplateService templateService) {
        this.templateService = templateService;
    }

    @GetMapping
    public List<TemplateDto> list() {
        return templateService.list();
    }

    @PostMapping
    public TemplateDto create(@Valid @RequestBody TemplateDto templateDto) {
        return templateService.create(templateDto);
    }

    @GetMapping("/{templateId}")
    public TemplateDto get(@PathVariable Long templateId) {
        return templateService.get(templateId);
    }

    @PutMapping("/{templateId}")
    public TemplateDto update(@PathVariable Long templateId, @Valid @RequestBody TemplateDto templateDto) {
        return templateService.update(templateId, templateDto);
    }

    @DeleteMapping("/{templateId}")
    public void delete(@PathVariable Long templateId) {
        templateService.delete(templateId);
    }
}
