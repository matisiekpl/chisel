package com.mateuszwozniak.chisel.cli

import com.intellij.execution.configurations.GeneralCommandLine
import com.mateuszwozniak.chisel.state.ChiselSettings
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.security.MessageDigest

object ClaudeProfile {

    private val home: Path get() = Paths.get(System.getProperty("user.home"))

    private val selected: String get() = ChiselSettings.getInstance().configurationDirectory

    val directory: Path
        get() = selected.takeIf { it.isNotBlank() }?.let { Paths.get(it) } ?: home.resolve(".claude")

    val configurationFile: Path
        get() = if (selected.isBlank()) home.resolve(CONFIGURATION_FILE) else directory.resolve(CONFIGURATION_FILE)

    val keychainService: String
        get() {
            if (selected.isBlank()) return KEYCHAIN_SERVICE
            val digest = MessageDigest.getInstance("SHA-256").digest(selected.toByteArray(StandardCharsets.UTF_8))
            return KEYCHAIN_SERVICE + "-" + digest.joinToString("") { "%02x".format(it) }.take(8)
        }

    fun applyTo(commandLine: GeneralCommandLine): GeneralCommandLine =
        if (selected.isBlank()) commandLine else commandLine.withEnvironment(CONFIGURATION_VARIABLE, selected)

    fun available(): List<String> {
        val directories = runCatching {
            Files.list(home).use { entries ->
                entries.filter { it.fileName.toString().startsWith(".claude-") }
                    .filter { Files.isRegularFile(it.resolve(CONFIGURATION_FILE)) }
                    .map { it.toString() }
                    .sorted()
                    .toList()
            }
        }.getOrDefault(emptyList())
        return listOf("") + directories
    }

    private const val CONFIGURATION_FILE = ".claude.json"

    private const val KEYCHAIN_SERVICE = "Claude Code-credentials"

    private const val CONFIGURATION_VARIABLE = "CLAUDE_CONFIG_DIR"
}
