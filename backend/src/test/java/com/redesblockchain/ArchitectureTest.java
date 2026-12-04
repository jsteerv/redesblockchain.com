package com.redesblockchain;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Reglas de arquitectura verificadas por test: fallan el build si se rompen.
 * Son la garantia del enfoque por capas (SOLID) que declara el PRD.
 */
@AnalyzeClasses(packages = "com.redesblockchain", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule elDominioNoDependeDeLaInfraestructuraNiDeLaApi =
        noClasses()
            .that().resideInAPackage("..modules..domain..")
            .should().dependOnClassesThat()
                .resideInAnyPackage("..modules..infrastructure..", "..modules..api..")
            .because("el dominio expresa reglas de negocio, no detalles tecnicos");

    @ArchTest
    static final ArchRule elDominioNoDependeDeSpring =
        noClasses()
            .that().resideInAPackage("..modules..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("org.springframework..")
            .because("el dominio debe poder probarse sin contexto de Spring");

    /**
     * La capa api (controladores) no existe hasta la sesion S2. ArchUnit falla por defecto
     * cuando una regla no encuentra ninguna clase que evaluar, y aqui eso no es un defecto:
     * es que todavia no hay controladores. Con allowEmptyShould(true) la regla se activa
     * sola en cuanto aparezca el primer controlador, sin dejar de exigir nada.
     * Si algun dia se crea un controlador fuera de ..modules..api.., esta regla no lo vera:
     * la convencion de paquetes esta en docs/ESTANDARES.md §2.
     */
    @ArchTest
    static final ArchRule laApiSoloUsaCasosDeUso =
        noClasses()
            .that().resideInAPackage("..modules..api..")
            .should().dependOnClassesThat().resideInAPackage("..modules..domain..")
            .because("la API usa casos de uso, no entidades de persistencia")
            .allowEmptyShould(true);
}
