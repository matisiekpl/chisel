package com.mateuszwozniak.chisel.model

enum class AgentModel(val id: String, val label: String) {
    BEST("best", "Best available"),
    OPUS("claude-opus-5-5", "Opus 5.5"),
    SONNET("claude-sonnet-5-5", "Sonnet 5.5"),
    HAIKU("claude-haiku-5-5", "Haiku 5.5"),
    FABLE("claude-fable-5-2", "Fable 5.2"),
}
