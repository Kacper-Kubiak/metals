package pl.kkubiak.metals.repo;

import pl.kkubiak.metals.domain.NotificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TemplateRepository extends JpaRepository<NotificationTemplate, Long> {}
