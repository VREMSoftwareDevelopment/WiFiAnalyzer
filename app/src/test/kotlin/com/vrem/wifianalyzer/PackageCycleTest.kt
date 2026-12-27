/*
 * WiFiAnalyzer
 * Copyright (C) 2015 - 2026 VREM Software Development <VREMSoftwareDevelopment@gmail.com>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.vrem.wifianalyzer

import com.tngtech.archunit.base.DescribedPredicate.alwaysTrue
import com.tngtech.archunit.base.DescribedPredicate.not
import com.tngtech.archunit.core.domain.JavaClass.Predicates.belongToAnyOf
import com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage
import com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

private const val UI_PACKAGE = "com.vrem.wifianalyzer.ui"

class PackageCycleTest {
    private val productionOnly = ImportOption { location -> !location.contains("UnitTest") }
    private val classes = ClassFileImporter().withImportOption(productionOnly).importPackages("com.vrem")

    @Test
    fun packagesAreFreeOfCycles() {
        // Arrange
        val rule =
            slices()
                .matching("com.vrem.(**)")
                .should()
                .beFreeOfCycles()
                .ignoreDependency(alwaysTrue(), belongToAnyOf(R::class.java, MainContext::class.java))
        // Act
        val actual = rule.evaluate(classes)
        // Assert
        assertThat(actual.hasViolation()).describedAs(actual.failureReport.toString()).isFalse
    }

    @Test
    fun uiDependsOnNoOtherAppPackage() {
        // Arrange
        val rule =
            noClasses()
                .that()
                .resideInAPackage(UI_PACKAGE)
                .should()
                .dependOnClassesThat(
                    resideInAPackage("com.vrem.wifianalyzer..")
                        .and(resideOutsideOfPackage(UI_PACKAGE))
                        .and(not(belongToAnyOf(R::class.java, MainContext::class.java))),
                )
        // Act
        val actual = rule.evaluate(classes)
        // Assert
        assertThat(actual.hasViolation()).describedAs(actual.failureReport.toString()).isFalse
    }
}
