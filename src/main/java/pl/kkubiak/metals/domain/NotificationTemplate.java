package pl.kkubiak.metals.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "notification_template")
@Getter
@Setter
public class NotificationTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title = "";

    @Column(nullable = false, length = 4000)
    private String content = "";

    @ElementCollection
    @CollectionTable(name = "template_recipient", joinColumns = @JoinColumn(name = "template_id"))
    @Column(name = "email", nullable = false)
    private List<String> recipients = new ArrayList<>();

    @OneToMany(mappedBy = "template", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RuleEntity> rules = new ArrayList<>();

    public void addRule(RuleEntity rule) {
        rule.setTemplate(this);
        this.rules.add(rule);
    }

    public void clearRules() {
        this.rules.clear();
    }
}
