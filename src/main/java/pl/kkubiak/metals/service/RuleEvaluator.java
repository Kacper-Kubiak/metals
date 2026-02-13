package pl.kkubiak.metals.service;

import pl.kkubiak.metals.domain.ItemType;
import pl.kkubiak.metals.domain.OperatorType;
import pl.kkubiak.metals.domain.RuleEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

import static pl.kkubiak.metals.utils.ParseUtil.parsePrice;

@Component
public class RuleEvaluator {

    public boolean matches(RuleEntity rule, ItemType item, BigDecimal price) {
        OperatorType operatorType = rule.getOperator();
        String operand = rule.getOperand() == null ? "" : rule.getOperand().trim();

        return switch (operatorType) {
            case ITEM_IS -> item.toString().equalsIgnoreCase(operand);
            case ITEM_IS_NOT -> !item.toString().equalsIgnoreCase(operand);
            case PRICE_EQ -> price.compareTo(parsePrice(operand)) == 0;
            case PRICE_GTE -> price.compareTo(parsePrice(operand)) >= 0;
            case PRICE_GT -> price.compareTo(parsePrice(operand)) > 0;
            case PRICE_LTE -> price.compareTo(parsePrice(operand)) <= 0;
            case PRICE_LT -> price.compareTo(parsePrice(operand)) < 0;
        };
    }
}
