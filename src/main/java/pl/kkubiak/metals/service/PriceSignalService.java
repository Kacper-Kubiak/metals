package pl.kkubiak.metals.service;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.transaction.annotation.Transactional;
import pl.kkubiak.metals.api.dto.PriceSignalDto;
import pl.kkubiak.metals.domain.ItemType;
import pl.kkubiak.metals.repo.TemplateRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

import static pl.kkubiak.metals.utils.ParseUtil.parsePrice;

@Service
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class PriceSignalService {

    TemplateRepository templateRepository;
    RuleEvaluator ruleEvaluator;
    MailService mailService;

    public PriceSignalService(TemplateRepository templateRepository, RuleEvaluator ruleEvaluator, MailService mailService) {
        this.templateRepository = templateRepository;
        this.ruleEvaluator = ruleEvaluator;
        this.mailService = mailService;
    }

    @Transactional(readOnly = true)
    public void newPrice(PriceSignalDto priceSignalDto) {
        ItemType itemType = ItemType.fromString(priceSignalDto.itemType());
        BigDecimal price = parsePrice(priceSignalDto.price());

        var templates = templateRepository.findAll();

        for (var template : templates) {
            boolean matches = template.getRules().stream()
                    .allMatch(rule -> ruleEvaluator.matches(rule, itemType, price));

            if (matches) {
                for (String recipient : template.getRecipients()) {
                    mailService.send(recipient, template.getTitle(), template.getContent());
                }
            }
        }
    }

}
