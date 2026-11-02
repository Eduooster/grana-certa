package com.granacerta.integration.recurrence;

import com.granacerta.modules.recurrence.domain.enums.RecurrenceFrequency;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceStatus;
import com.granacerta.modules.recurrence.infra.persistence.adapter.RecurrenceRepostioryImpl;
import com.granacerta.modules.recurrence.infra.persistence.entity.RecurrenceEntity;
import com.granacerta.modules.recurrence.infra.persistence.mapper.RecurrenceEntityMapperImpl;
import com.granacerta.modules.recurrence.infra.persistence.repository.RecurrenceJpaRepository;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RecurrenceOwnershipLookupTest {
    @Test
    void lookupIncludesAllStatusesButNeverAnotherUsersRecurrence() {
        var factory = new LocalContainerEntityManagerFactoryBean();
        factory.setDataSource(new DriverManagerDataSource(
                "jdbc:h2:mem:recurrence-lookup-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", ""));
        factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        factory.setPackagesToScan("com.granacerta.modules.recurrence.infra.persistence.entity");
        factory.setJpaPropertyMap(Map.of("hibernate.hbm2ddl.auto", "create-drop"));
        factory.afterPropertiesSet();
        try (var manager = factory.getObject().createEntityManager()) {
            var repository = new RecurrenceRepostioryImpl(new RecurrenceEntityMapperImpl(),
                    new JpaRepositoryFactory(manager).getRepository(RecurrenceJpaRepository.class));
            UUID owner = UUID.randomUUID();
            UUID otherUser = UUID.randomUUID();
            for (RecurrenceStatus status : RecurrenceStatus.values()) {
                var entity = new RecurrenceEntity();
                entity.setUserId(owner);
                entity.setAccountId(UUID.randomUUID());
                entity.setType(TransactionType.EXPENSE);
                entity.setAmount(BigDecimal.TEN);
                entity.setDescription("Recurring");
                entity.setFrequency(RecurrenceFrequency.MONTHLY);
                entity.setIntervalValue(1);
                entity.setStartDate(LocalDate.of(2026, 11, 2));
                entity.setStatus(status);
                manager.getTransaction().begin();
                manager.persist(entity);
                manager.getTransaction().commit();
                manager.clear();

                var found = repository.findByIdAndUserId(entity.getId(), owner).orElseThrow();
                assertEquals(status, found.getStatus());
                assertEquals(owner, found.getUserId());
                assertTrue(repository.findByIdAndUserId(entity.getId(), otherUser).isEmpty());
            }
            assertTrue(repository.findByIdAndUserId(UUID.randomUUID(), owner).isEmpty());
        } finally {
            factory.destroy();
        }
    }
}
