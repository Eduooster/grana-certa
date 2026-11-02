package com.granacerta;

import com.granacerta.modules.category.domain.entity.Category;
import com.granacerta.modules.category.domain.enums.CategorySource;
import com.granacerta.modules.category.domain.enums.CategoryStatus;
import com.granacerta.modules.category.domain.enums.CategoryType;
import com.granacerta.modules.category.domain.repository.CategoryRepository;
import com.granacerta.modules.authentication.application.usecase.LoginUseCase;
import com.granacerta.modules.authentication.application.usecase.RegisterUserLocalUseCase;
import com.granacerta.modules.dashboard.application.usecase.GetDashboardUseCase;
import com.granacerta.modules.financialAccount.application.usecase.CreateFinancialAccountUseCase;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionUseCase;
import org.springframework.context.ApplicationContext;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "integration.pluggy.enabled=false")
class GranaCertaBackendApplicationTests {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ApplicationContext context;

    @Test
    void contextLoadsWithoutPluggyAndKeepsManualFeaturesAvailable() {
        Assertions.assertNotNull(context.getBean(LoginUseCase.class));
        Assertions.assertNotNull(context.getBean(RegisterUserLocalUseCase.class));
        Assertions.assertNotNull(context.getBean(CreateFinancialAccountUseCase.class));
        Assertions.assertNotNull(context.getBean(CreateTransactionUseCase.class));
        Assertions.assertNotNull(context.getBean(GetDashboardUseCase.class));

        for (String beanName : context.getBeanDefinitionNames()) {
            Class<?> type = context.getType(beanName);
            if (type == null) {
                continue;
            }
            String name = type.getName();
            Assertions.assertFalse(name.startsWith("com.granacerta.modules.financialConnection.infra.external.pluggy.")
                    || name.startsWith("com.granacerta.modules.financialConnection.messaging.")
                    || name.startsWith("com.granacerta.modules.financialConnection.application.usecase.")
                    || name.startsWith("com.granacerta.modules.financialConnection.application.service.")
                    || name.endsWith("FinancialConnectionController")
                    || name.matches(".*\\.Pluggy.*Mapper"), beanName);
        }
        Assertions.assertFalse(context.containsBean("pluggyWebhookQueue"));
        Assertions.assertFalse(context.containsBean("pluggyExchange"));
    }

    @Test
    void persistsAndResolvesHousingSystemCategory() {
        Category category = categoryRepository
                .findByCodeAndCategorySource("HOUSING", CategorySource.SYSTEM)
                .orElseThrow();

        Assertions.assertEquals("HOUSING", category.getCode());
        Assertions.assertEquals("Moradia", category.getName());
        Assertions.assertEquals(CategorySource.SYSTEM, category.getCategorySource());
        Assertions.assertEquals(CategoryType.EXPENSE, category.getType());
        Assertions.assertEquals(CategoryStatus.ACTIVE, category.getStatus());
        Assertions.assertNull(category.getUserId());
    }

}
