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

    @ArchTest
    static final ArchRule elDominioNoDependeDeLaAplicacion =
        noClasses()
            .that().resideInAPackage("..modules..domain..")
            .should().dependOnClassesThat().resideInAPackage("..modules..application..")
            .because("los casos de uso orquestan el dominio, no al reves");

    @ArchTest
    static final ArchRule laApiSoloUsaCasosDeUso =
        noClasses()
            .that().resideInAPackage("..modules..api..")
            .should().dependOnClassesThat().resideInAPackage("..modules..domain..")
            .because("la API usa casos de uso, no entidades de persistencia");

    @ArchTest
    static final ArchRule laApiNoDependeDeLaInfraestructura =
        noClasses()
            .that().resideInAPackage("..modules..api..")
            .should().dependOnClassesThat().resideInAPackage("..modules..infrastructure..")
            .because("los controladores hablan con casos de uso, no con repositorios");

    @ArchTest
    static final ArchRule laAplicacionNoDependeDeLaApi =
        noClasses()
            .that().resideInAPackage("..modules..application..")
            .should().dependOnClassesThat().resideInAPackage("..modules..api..")
            .because("la aplicacion no conoce quien la invoca");

    @ArchTest
    static final ArchRule loCompartidoNoDependeDeLosModulos =
        noClasses()
            .that().resideInAPackage("com.redesblockchain.shared..")
            .should().dependOnClassesThat().resideInAPackage("..modules..")
            .because("lo compartido es generico: no puede conocer ningun modulo");
}
