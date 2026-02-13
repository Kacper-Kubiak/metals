package pl.kkubiak.metals.api.mapper;

import pl.kkubiak.metals.api.dto.RuleDto;
import pl.kkubiak.metals.api.dto.TemplateDto;
import pl.kkubiak.metals.domain.NotificationTemplate;
import pl.kkubiak.metals.domain.RuleEntity;

import java.util.ArrayList;
import java.util.List;

public final class TemplateMapper {
    private TemplateMapper() {}

    public static TemplateDto toDto(NotificationTemplate notificationTemplate) {
        List<RuleDto> rules = notificationTemplate.getRules().stream()
                .map(rule -> new RuleDto(rule.getId(), rule.getOperator(), rule.getOperand()))
                .toList();

        return new TemplateDto(
                notificationTemplate.getId(),
                notificationTemplate.getTitle(),
                notificationTemplate.getContent(),
                new ArrayList<>(notificationTemplate.getRecipients()),
                rules
        );
    }

    public static void applyDto(NotificationTemplate notificationTemplate, TemplateDto templateDto) {
        notificationTemplate.setTitle(templateDto.title());
        notificationTemplate.setContent(templateDto.content());
        notificationTemplate.setRecipients(templateDto.recipients());

        notificationTemplate.clearRules();
        if (templateDto.rules() != null) {
            for (RuleDto ruleDto : templateDto.rules()) {
                RuleEntity ruleEntity = new RuleEntity();
                ruleEntity.setId(ruleDto.id());
                ruleEntity.setOperator(ruleDto.operator());
                ruleEntity.setOperand(ruleDto.operand());
                notificationTemplate.addRule(ruleEntity);
            }
        }
    }
}
