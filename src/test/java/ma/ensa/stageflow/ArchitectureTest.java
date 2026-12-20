package ma.ensa.stageflow;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "ma.ensa.stageflow", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String WEB = "ma.ensa.stageflow.web..";
    private static final String APPLICATION = "ma.ensa.stageflow.application..";
    private static final String DOMAINE = "ma.ensa.stageflow.domaine..";
    private static final String PERSISTANCE = "ma.ensa.stageflow.persistance..";
    private static final String CONFIG = "ma.ensa.stageflow.config..";

    // T-US01-29 — R1
    @ArchTest
    static final ArchRule domaineIndependant = noClasses().that().resideInAPackage(DOMAINE)
            .should().dependOnClassesThat().resideInAnyPackage(WEB, APPLICATION, PERSISTANCE, CONFIG);

    // T-US01-30 — R2
    @ArchTest
    static final ArchRule webSansPersistance = noClasses().that().resideInAPackage(WEB)
            .should().dependOnClassesThat().resideInAPackage(PERSISTANCE);

    // T-US01-31 — R3
    @ArchTest
    static final ArchRule applicationSansWebNiConfig = noClasses().that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat().resideInAnyPackage(WEB, CONFIG);

    // T-US01-32 — R4
    @ArchTest
    static final ArchRule persistanceIsolee = noClasses().that().resideInAPackage(PERSISTANCE)
            .should().dependOnClassesThat().resideInAnyPackage(WEB, APPLICATION, CONFIG);

    // T-US01-33 — R5
    @ArchTest
    static final ArchRule sansCycle = slices().matching("ma.ensa.stageflow.(*)..")
            .should().beFreeOfCycles();

    // T-US01-34 — R6
    @ArchTest
    static final ArchRule aucuneCoucheNeDependDeConfig = noClasses()
            .that().resideInAnyPackage(DOMAINE, APPLICATION, PERSISTANCE)
            .should().dependOnClassesThat().resideInAPackage(CONFIG);
}
