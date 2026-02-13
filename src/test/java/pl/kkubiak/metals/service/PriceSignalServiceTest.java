package pl.kkubiak.metals.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.kkubiak.metals.api.dto.PriceSignalDto;
import pl.kkubiak.metals.domain.ItemType;
import pl.kkubiak.metals.domain.NotificationTemplate;
import pl.kkubiak.metals.domain.OperatorType;
import pl.kkubiak.metals.domain.RuleEntity;
import pl.kkubiak.metals.repo.TemplateRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PriceSignalServiceTest {

    @Mock
    TemplateRepository templateRepository;

    @Mock
    RuleEvaluator ruleEvaluator;

    @Mock
    MailService mailService;

    @InjectMocks
    PriceSignalService service;

    @Captor
    ArgumentCaptor<BigDecimal> priceCaptor;

    @Test
    void newPrice_whenTemplateMatches_sendsMailToAllRecipients() {
        NotificationTemplate template = new NotificationTemplate();
        template.setTitle("t");
        template.setContent("c");
        template.setRecipients(List.of("a@example.com", "b@example.com"));

        RuleEntity rule = new RuleEntity();
        rule.setOperator(OperatorType.ITEM_IS);
        rule.setOperand("gold");
        template.addRule(rule);

        when(templateRepository.findAll()).thenReturn(List.of(template));
        when(ruleEvaluator.matches(eq(rule), eq(ItemType.GOLD), any(BigDecimal.class))).thenReturn(true);

        service.newPrice(new PriceSignalDto("gold", "10.00"));

        verify(mailService).send("a@example.com", "t", "c");
        verify(mailService).send("b@example.com", "t", "c");
        verifyNoMoreInteractions(mailService);
    }

    @Test
    void newPrice_whenAnyRuleDoesNotMatch_doesNotSendAnyMail() {
        NotificationTemplate template = new NotificationTemplate();
        template.setTitle("t");
        template.setContent("c");
        template.setRecipients(List.of("a@example.com"));

        RuleEntity rule1 = new RuleEntity();
        rule1.setOperator(OperatorType.ITEM_IS);
        rule1.setOperand("gold");
        template.addRule(rule1);

        RuleEntity rule2 = new RuleEntity();
        rule2.setOperator(OperatorType.PRICE_GTE);
        rule2.setOperand("100.00");
        template.addRule(rule2);

        when(templateRepository.findAll()).thenReturn(List.of(template));
        when(ruleEvaluator.matches(eq(rule1), eq(ItemType.GOLD), any(BigDecimal.class))).thenReturn(true);
        when(ruleEvaluator.matches(eq(rule2), eq(ItemType.GOLD), any(BigDecimal.class))).thenReturn(false);

        service.newPrice(new PriceSignalDto("gold", "10.00"));

        verifyNoInteractions(mailService);
    }

    @Test
    void newPrice_whenTwoTemplatesOnlyOneMatches_sendsOnlyForMatchingTemplate() {
        NotificationTemplate goldTemplate = new NotificationTemplate();
        goldTemplate.setTitle("gold-title");
        goldTemplate.setContent("gold-content");
        goldTemplate.setRecipients(List.of("gold@example.com"));

        RuleEntity goldItemRule = new RuleEntity();
        goldItemRule.setOperator(OperatorType.ITEM_IS);
        goldItemRule.setOperand("gold");
        goldTemplate.addRule(goldItemRule);

        RuleEntity goldPriceRule = new RuleEntity();
        goldPriceRule.setOperator(OperatorType.PRICE_GT);
        goldPriceRule.setOperand("30.00");
        goldTemplate.addRule(goldPriceRule);

        NotificationTemplate platinumTemplate = new NotificationTemplate();
        platinumTemplate.setTitle("platinum-title");
        platinumTemplate.setContent("platinum-content");
        platinumTemplate.setRecipients(List.of("platinum@example.com"));

        RuleEntity platinumItemRule = new RuleEntity();
        platinumItemRule.setOperator(OperatorType.ITEM_IS);
        platinumItemRule.setOperand("platinum");
        platinumTemplate.addRule(platinumItemRule);

        RuleEntity platinumPriceRule = new RuleEntity();
        platinumPriceRule.setOperator(OperatorType.PRICE_GT);
        platinumPriceRule.setOperand("30.00");
        platinumTemplate.addRule(platinumPriceRule);

        when(templateRepository.findAll()).thenReturn(List.of(goldTemplate, platinumTemplate));

        when(ruleEvaluator.matches(eq(goldItemRule), eq(ItemType.GOLD), any(BigDecimal.class))).thenReturn(true);
        when(ruleEvaluator.matches(eq(goldPriceRule), eq(ItemType.GOLD), any(BigDecimal.class))).thenReturn(true);
        when(ruleEvaluator.matches(eq(platinumItemRule), eq(ItemType.GOLD), any(BigDecimal.class))).thenReturn(true);
        when(ruleEvaluator.matches(eq(platinumPriceRule), eq(ItemType.GOLD), any(BigDecimal.class))).thenReturn(false);

        service.newPrice(new PriceSignalDto("gold", "31.00"));

        verify(mailService).send("gold@example.com", "gold-title", "gold-content");
        verify(mailService, never()).send(eq("platinum@example.com"), any(), any());
    }

    @Test
    void newPrice_passesParsedPriceToRuleEvaluator() {
        NotificationTemplate template = new NotificationTemplate();
        template.setRecipients(List.of("a@example.com"));

        RuleEntity rule = new RuleEntity();
        rule.setOperator(OperatorType.PRICE_EQ);
        rule.setOperand("10.00");
        template.addRule(rule);

        when(templateRepository.findAll()).thenReturn(List.of(template));
        when(ruleEvaluator.matches(eq(rule), eq(ItemType.SILVER), priceCaptor.capture())).thenReturn(false);

        service.newPrice(new PriceSignalDto("silver", "10.00"));

        assertEquals(new BigDecimal("10.00"), priceCaptor.getValue());
    }
}
