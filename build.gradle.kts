import me.modmuss50.mpp.ReleaseType
import me.modmuss50.mpp.platforms.modrinth.ModrinthOptions
import sun.java2d.StateTrackable
import sun.tools.jar.resources.jar

plugins {
	alias(libs.plugins.loom)
	alias(libs.plugins.kotlin)
	alias(libs.plugins.modPublish)
}

group = "org.rimeorreason"
val modVersion = property("mod_version") as String
version = "$modVersion+${libs.versions.minecraft.get()}"

repositories {
	mavenCentral()
	maven("https://api.modrinth.com/maven")
	maven("https://maven.terraformersmc.com/")
	maven("https://maven.isxander.dev/releases")
}

dependencies {
	minecraft(libs.minecraft)
	implementation(libs.fabricLoader)
	implementation(libs.fabricApi)
	implementation(libs.fabricLanguageKotlin)
	implementation(libs.yacl)
	compileOnly(libs.modMenu)
}

tasks {
	processResources {
		val map = mapOf(
			"version" to modVersion,
			"minecraft_version" to libs.versions.minecraft.get(),
			"fabric_language_kotlin_version" to libs.versions.fabricLanguageKotlin.get(),
			"yacl_version" to libs.versions.yacl.get(),
			"fabric_loader_version" to libs.versions.fabricLoader.get(),
			"modmenu_version" to libs.versions.modMenu.get(),
		)
		filteringCharset = "UTF-8"
		inputs.properties(map)
		filesMatching("fabric.mod.json") {
			expand(map)
		}
	}
	kotlin {
		jvmToolchain(25)
	}
	jar {
		from("LICENSE") {
			rename { "${it}_${base.archivesName.get()}" }
		}
	}
}

val modrinthToken = providers.environmentVariable("MODRINTH_TOKEN")
	.orElse(
		providers.exec {
			commandLine(
				"secret-tool", "lookup",
				"service", "modrinth",
			)
		}.standardOutput.asText.map { it.trim() }
	)

publishMods {
	file = tasks.jar.get().archiveFile
	modLoaders.add("fabric")
	type = ReleaseType.STABLE
	displayName = "Hittable $modVersion for Minecraft ${libs.versions.minecraft.get()}"
	changelog = providers.fileContents(layout.projectDirectory.file("CHANGELOG.md")).asText
		.map {
			it.lineSequence()
				.dropWhile { line -> !line.startsWith("## v$modVersion") } // Skip until this version's header
				.drop(1) // Take the header
				.takeWhile { line -> !line.startsWith("##") } // Take until next header
				.joinToString("\n")
				.trim() // Drop trailing newlines
		}

	modrinth {
		accessToken = modrinthToken
		environment = CLIENT_ONLY
		projectId = "NxDKOEV1"
		minecraftVersions.addAll("26.1", "26.1.1", "26.1.2")
		featured = true
		requires("fabric-api")
		requires("fabric-language-kotlin")
		requires("yacl")
		optional("modmenu")
	}
}