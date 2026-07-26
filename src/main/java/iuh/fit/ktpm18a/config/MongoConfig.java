package iuh.fit.ktpm18a.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import iuh.fit.ktpm18a.entity.BaseEntity;
import iuh.fit.ktpm18a.util.UuidUtils;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertCallback;

import java.util.Optional;

@Configuration
@EnableMongoAuditing(auditorAwareRef = "auditorProvider")
public class MongoConfig {

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> Optional.ofNullable(SecurityContextHolder.getContext())
                .map(SecurityContext::getAuthentication)
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getName)
                .or(() -> Optional.of("SYSTEM"));
    }

    @Bean
    public BeforeConvertCallback<BaseEntity> beforeConvertCallback() {
        return (entity, collection) -> {
            if (entity.getId() == null) {
                entity.setId(UuidUtils.generateUuidV7().toString());
            }
            return entity;
        };
    }
}
