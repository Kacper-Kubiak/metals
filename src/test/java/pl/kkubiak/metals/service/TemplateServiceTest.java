package pl.kkubiak.metals.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.kkubiak.metals.api.dto.RuleDto;
import pl.kkubiak.metals.api.dto.TemplateDto;
import pl.kkubiak.metals.domain.NotificationTemplate;
import pl.kkubiak.metals.domain.OperatorType;
import pl.kkubiak.metals.repo.TemplateRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TemplateServiceTest {

    @Mock
    TemplateRepository repo;

    @InjectMocks
    TemplateService service;

    @Captor
    ArgumentCaptor<NotificationTemplate> templateCaptor;

    @Test
    void list_mapsEntitiesToDtos() {
        NotificationTemplate t = new NotificationTemplate();
        t.setTitle("title");
        t.setContent("content");
        t.setRecipients(List.of("a@example.com"));

        when(repo.findAll()).thenReturn(List.of(t));

        List<TemplateDto> result = service.list();

        assertEquals(1, result.size());
        assertEquals("title", result.getFirst().title());
        assertEquals("content", result.getFirst().content());
        assertEquals(List.of("a@example.com"), result.getFirst().recipients());
    }

    @Test
    void get_whenNotFound_throws() {
        when(repo.findById(123L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.get(123L));
        assertEquals("Template not found: 123", ex.getMessage());
    }

    @Test
    void create_appliesDtoAndSaves() {
        TemplateDto input = new TemplateDto(
                null,
                "t",
                "c",
                List.of("a@example.com"),
                List.of(new RuleDto(null, OperatorType.ITEM_IS, "gold"))
        );

        when(repo.save(any(NotificationTemplate.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(input);

        verify(repo).save(templateCaptor.capture());
        NotificationTemplate saved = templateCaptor.getValue();
        assertEquals("t", saved.getTitle());
        assertEquals("c", saved.getContent());
        assertEquals(List.of("a@example.com"), saved.getRecipients());
        assertEquals(1, saved.getRules().size());
        assertSame(saved, saved.getRules().getFirst().getTemplate());
        assertEquals(OperatorType.ITEM_IS, saved.getRules().getFirst().getOperator());
        assertEquals("gold", saved.getRules().getFirst().getOperand());
    }

    @Test
    void update_whenFound_updatesAndSaves() {
        NotificationTemplate existing = new NotificationTemplate();
        existing.setTitle("old");
        existing.setContent("old");
        existing.setRecipients(List.of("old@example.com"));

        TemplateDto input = new TemplateDto(
                5L,
                "new-title",
                "new-content",
                List.of("new@example.com"),
                List.of(new RuleDto(null, OperatorType.PRICE_GT, "10.00"))
        );

        when(repo.findById(5L)).thenReturn(Optional.of(existing));
        when(repo.save(any(NotificationTemplate.class))).thenAnswer(inv -> inv.getArgument(0));

        service.update(5L, input);

        verify(repo).save(templateCaptor.capture());
        NotificationTemplate saved = templateCaptor.getValue();
        assertEquals("new-title", saved.getTitle());
        assertEquals("new-content", saved.getContent());
        assertEquals(List.of("new@example.com"), saved.getRecipients());
        assertEquals(1, saved.getRules().size());
    }

    @Test
    void delete_delegatesToRepository() {
        service.delete(9L);
        verify(repo).deleteById(9L);
    }
}
