package com.knf.dev.librarymanagementsystem.quality;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import org.springframework.context.annotation.Configuration;

import com.knf.dev.librarymanagementsystem.service.UserService;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Estructura de la configuración de seguridad y su relación con el servicio de usuarios. */
@AnalyzeClasses(
		packages = "com.knf.dev.librarymanagementsystem",
		importOptions = { ImportOption.DoNotIncludeTests.class, ImportOption.DoNotIncludeJars.class })
class SecurityArchitectureTest {

	@ArchTest
	static final ArchRule securityConfigurationLivesInSecurityconfigPackage = classes()
			.that().haveSimpleName("SecurityConfiguration")
			.should().resideInAPackage("..securityconfig..");

	@ArchTest
	static final ArchRule securityConfigurationIsAConfiguration = classes()
			.that().haveSimpleName("SecurityConfiguration")
			.should().beAnnotatedWith(Configuration.class);

	@ArchTest
	static final ArchRule securityConfigurationUsesUserService = classes()
			.that().haveSimpleName("SecurityConfiguration")
			.should().dependOnClassesThat().areAssignableTo(UserService.class);

	@ArchTest
	static final ArchRule securityDoesNotDependOnServiceImplementations = noClasses()
			.that().resideInAPackage("..securityconfig..")
			.should().dependOnClassesThat().resideInAPackage("..service.impl..");

	@ArchTest
	static final ArchRule securityDoesNotAccessRepositories = noClasses()
			.that().resideInAPackage("..securityconfig..")
			.should().dependOnClassesThat().resideInAPackage("com.knf.dev.librarymanagementsystem.repository..");

	@ArchTest
	static final ArchRule noOtherLayerDependsOnSecurityConfiguration = noClasses()
			.that().resideOutsideOfPackage("..securityconfig..")
			.should().dependOnClassesThat().resideInAPackage("..securityconfig..");
}
