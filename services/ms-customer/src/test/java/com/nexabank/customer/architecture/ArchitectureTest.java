package com.nexabank.customer.architecture;

import com.nexabank.customer.application.port.out.CustomerRepository;
import com.nexabank.customer.infrastructure.persistence.adapter.CustomerPersistenceAdapter;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArchitectureTest {
    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("com.nexabank.customer");

    @Test
    void domainAndApplicationStayIndependent() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..application..", "..infrastructure..", "..presentation..",
                        "org.springframework..", "jakarta.persistence..", "org.hibernate..")
                .check(CLASSES);
        noClasses().that().resideInAPackage("..application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..infrastructure..", "..presentation..", "org.springframework..",
                        "jakarta.persistence..", "org.hibernate..")
                .check(CLASSES);
    }

    @Test
    void controllerDoesNotAccessPersistenceOrExposeJpaTypes() {
        noClasses().that().resideInAPackage("..presentation.rest..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..infrastructure.persistence..", "org.springframework.data.jpa..")
                .check(CLASSES);
    }

    @Test
    void layersHaveNoCyclesAndAdapterImplementsPort() {
        slices().matching("com.nexabank.customer.(*)..")
                .should().beFreeOfCycles().check(CLASSES);
        assertTrue(CustomerRepository.class.isAssignableFrom(CustomerPersistenceAdapter.class));
    }
}
