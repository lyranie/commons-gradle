/*
 * Copyright (c) 2026 lyranie
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package dev.lyranie.commons

import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.jlleitschuh.gradle.ktlint.KtlintExtension
import org.jlleitschuh.gradle.ktlint.reporter.ReporterType
import java.io.File

class CommonsGradlePlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.plugins.apply("dev.detekt")

        val detektConfig = File(target.layout.buildDirectory.asFile.get(), "commons/detekt.yml").also {
            it.parentFile.mkdirs()
            javaClass.getResourceAsStream("/detekt.yml")!!.use { stream -> it.outputStream().use(stream::copyTo) }
        }

        target.extensions.configure(DetektExtension::class.java) {
            it.config.setFrom(detektConfig)
        }

        target.plugins.apply("org.jlleitschuh.gradle.ktlint")

        target.extensions.configure(KtlintExtension::class.java) { ktlint ->
            ktlint.version.set("1.5.0")
            ktlint.android.set(false)
            ktlint.outputToConsole.set(true)
            ktlint.coloredOutput.set(true)
            ktlint.ignoreFailures.set(false)

            ktlint.reporters {
                it.reporter(ReporterType.HTML)
            }

            ktlint.filter {
                it.exclude { fileTreeElement ->
                    fileTreeElement.file.absolutePath.contains("/generated/")
                }
                it.include("**/*.kt")
            }
        }

        target.tasks.named("build") {
            it.dependsOn(target.tasks.named("detekt"))
            it.dependsOn(target.tasks.named("ktlintCheck"))
        }

        val editorConfig = target.rootDir.resolve(".editorconfig")
        if (!editorConfig.exists()) {
            javaClass.getResourceAsStream("/.editorconfig")!!
                .use { stream -> editorConfig.outputStream().use(stream::copyTo) }
        }
    }
}
