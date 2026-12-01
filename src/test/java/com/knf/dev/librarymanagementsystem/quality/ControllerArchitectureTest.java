package com.knf.dev.librarymanagementsystem.quality;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import org.springframework.stereotype.Controller;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTag;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Estructura de la capa de controladores y su relación con servicios y repositorios. */
@AnalyzeClasses(
		packages = "com.knf.dev.librarymanagementsystem",
		importOptions = { ImportOption.DoNotIncludeTests.class, ImportOption.DoNotIncludeJars.class })
class ControllerArchitectureTest {

	@ArchTest
	static final ArchRule controllersLiveInControllerPackage = classes()
			.that().haveSimpleNameEndingWith("Controller")
			.should().resideInAPackage("..controller..");

	@ArchTest
	static final ArchRule controllersAreAnnotatedWithController = classes()
			.that().resideInAPackage("..controller..")
			.should().beAnnotatedWith(Controller.class);

	@ArchTest
	static final ArchRule controllersDoNotAccessRepositories = noClasses()
			.that().resideInAPackage("..controller..")
			.should().dependOnClassesThat().resideInAPackage("com.knf.dev.librarymanagementsystem.repository..");

	/** Un controlador web no debe usar la API de repositorios de Spring Data (p. ej. {@code @Param}). */
	@ArchTest
	@ArchTag("bug")
	static final ArchRule controllersDoNotUseSpringDataRepositoryApi = noClasses()
			.that().resideInAPackage("..controller..")
			.should().dependOnClassesThat().resideInAPackage("org.springframework.data.repository..");

	@ArchTest
	static final ArchRule controllersDependOnServiceInterfacesNotImplementations = noClasses()
			.that().resideInAPackage("..controller..")
			.should().dependOnClassesThat().resideInAPackage("..service.impl..");

	@ArchTest
	static final ArchRule controllersAreNotUsedByOtherLayers = noClasses()
			.that().resideInAnyPackage("..service..", "..repository..", "..entity..", "..util..", "..vo..")
			.should().dependOnClassesThat().resideInAPackage("..controller..");

	@ArchTest
	static final ArchRule controllersDoNotDependOnEachOther = noClasses()
			.that().resideInAPackage("..controller..")
			.should().dependOnClassesThat().resideInAPackage("..controller..");
}
