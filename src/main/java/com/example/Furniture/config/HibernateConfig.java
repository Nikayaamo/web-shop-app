package com.example.Furniture.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;

@Configuration
public class HibernateConfig {
    
    @Bean
    public HibernatePropertiesCustomizer hibernatePropertiesCustomizer() {
        return hibernateProperties -> {
            // Log slow queries (queries taking more than 500ms)
            hibernateProperties.put("hibernate.session.events.log.LOG_QUERIES_SLOWER_THAN_MS", "500");
            
            // Generate statistics for performance monitoring
            hibernateProperties.put("hibernate.generate_statistics", "true");
            
            // Batch size for INSERT/UPDATE/DELETE
            hibernateProperties.put("hibernate.jdbc.batch_size", "20");
            hibernateProperties.put("hibernate.jdbc.fetch_size", "50");
            hibernateProperties.put("hibernate.jdbc.batch_versioned_data", "true");
            
            // Order INSERT/UPDATE/DELETE statements to reduce contention
            hibernateProperties.put("hibernate.order_inserts", "true");
            hibernateProperties.put("hibernate.order_updates", "true");
            
            // Format SQL for better readability in logs
            hibernateProperties.put("hibernate.format_sql", "true");
            hibernateProperties.put("hibernate.highlight_sql", "true");
        };
    }
}
