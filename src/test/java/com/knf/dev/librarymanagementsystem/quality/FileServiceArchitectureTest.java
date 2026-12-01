package com.knf.dev.librarymanagementsystem.quality;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.knf.dev.librarymanagementsystem.service.FileService;
import com.knf.dev.librarymanagementsystem.util.Mapper;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Estructura de la exportación CSV: FileServiceImpl, Item y su relación con el resto. */
@AnalyzeClasses(
		packages = "com.knf.dev.librarymanagementsystem",
		importOptions = { ImportOption.DoNotIncludeTests.class, ImportOption.DoNotIncludeJars.class })
class FileServiceArchitectureTest {

	@ArchTest
	static final ArchRule fileServiceImplLivesInImplPackage = classes()
			.that().haveSimpleName("FileServiceImpl")
			.should().resideInAPackage("..service.impl..");

	@ArchTest
	static final ArchRule fileServiceImplImplementsFileService = classes()
			.that().haveSimpleName("FileServiceImpl")
			.should().implement(FileService.class);

	@ArchTest
	static final ArchRule fileServiceImplUsesMapper = classes()
			.that().haveSimpleName("FileServiceImpl")
			.should().dependOnClassesThat().areAssignableTo(Mapper.class);

	@ArchTest
	static final ArchRule fileServiceImplDoesNotAccessRepositories = noClasses()
			.that().haveSimpleName("FileServiceImpl")
			.should().dependOnClassesThat().resideInAPackage("..repository..");

	@ArchTest
	static final ArchRule itemLivesInConstantPackage = classes()
			.that().haveFullyQualifiedName("com.knf.dev.librarymanagementsystem.constant.Item")
			.should().resideInAPackage("..constant..");

	@ArchTest
	static final ArchRule itemDoesNotDependOnOtherLayers = noClasses()
			.that().resideInAPackage("..constant..")
			.should().dependOnClassesThat().resideInAnyPackage("..service..", "..controller..", "..repository..", "..entity..");
}
