package pl.kkubiak.metals.service;

import pl.kkubiak.metals.api.dto.TemplateDto;
import pl.kkubiak.metals.api.mapper.TemplateMapper;
import pl.kkubiak.metals.domain.NotificationTemplate;
import pl.kkubiak.metals.repo.TemplateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TemplateService {

    private final TemplateRepository repo;

    public TemplateService(TemplateRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<TemplateDto> list() {
        return repo.findAll().stream().map(TemplateMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public TemplateDto get(Long templateId) {
        NotificationTemplate t = repo.findById(templateId).orElseThrow(() -> new IllegalArgumentException("Template not found: " + templateId));
        return TemplateMapper.toDto(t);
    }

    @Transactional
    public TemplateDto create(TemplateDto dto) {
        NotificationTemplate target = new NotificationTemplate();
        return save(target, dto);
    }

    @Transactional
    public TemplateDto update(Long templateId, TemplateDto dto) {
        NotificationTemplate target = repo.findById(templateId).orElseThrow(() -> new IllegalArgumentException("Template not found: " + templateId));
        return save(target, dto);
    }


    @Transactional
    public void delete(Long templateId) {
        repo.deleteById(templateId);
    }

    private TemplateDto save(NotificationTemplate target, TemplateDto dto) {
        TemplateMapper.applyDto(target, dto);
        NotificationTemplate saved = repo.save(target);
        return TemplateMapper.toDto(saved);
    }
}
