package com.mateuszwozniak.chisel.cli

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.nio.file.Files

object ClaudeConfiguration {

    fun read(): JsonObject? {
        val file = ClaudeProfile.configurationFile
        if (!Files.isReadable(file)) return null
        return runCatching { JsonParser.parseString(Files.readString(file)) as? JsonObject }.getOrNull()
    }
}
