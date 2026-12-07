package com.mateuszwozniak.chisel.ui

import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.DialogPanel
import com.intellij.openapi.util.io.FileUtil
import com.intellij.ui.SimpleListCellRenderer
import com.intellij.ui.dsl.builder.Cell
import com.intellij.ui.dsl.builder.Row
import com.intellij.ui.dsl.builder.bindItem
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.panel
import com.mateuszwozniak.chisel.cli.ClaudeProfile
import com.mateuszwozniak.chisel.model.AgentMode
import com.mateuszwozniak.chisel.model.AgentModel
import com.mateuszwozniak.chisel.model.EffortLevel
import com.mateuszwozniak.chisel.state.ChiselSettings
import kotlin.reflect.KMutableProperty0

class ChiselConfigurable : BoundConfigurable("Chisel") {

    private val settings = ChiselSettings.getInstance()

    override fun createPanel(): DialogPanel = panel {
        row("Claude profile:") {
            comboBox(ClaudeProfile.available())
                .applyToComponent {
                    renderer = SimpleListCellRenderer.create("") { directory: String ->
                        if (directory.isBlank()) "Default (~/.claude)" else FileUtil.getLocationRelativeToUserHome(directory)
                    }
                }
                .bind(settings::configurationDirectory)
        }
        row("Default mode:") { modeBox(settings::defaultMode) }
        group("Plan") {
            row("Model:") { modelBox(settings::planModel) }
            row("Effort:") { effortBox(settings::planEffort) }
        }
        group("Implementation") {
            row("Model:") { modelBox(settings::implementationModel) }
            row("Effort:") { effortBox(settings::implementationEffort) }
        }
        row {
            checkBox("Allow MCP tools in Plan mode")
                .bindSelected(settings::allowMcpInPlanMode)
                .comment("MCP tools run without an approval dialog while planning. File writes stay blocked.")
        }
        row {
            checkBox("Auto-approve read-only commands")
                .bindSelected(settings::autoAcceptReadOnlyCommands)
                .comment(
                    "grep, sed, cat, head, find and other read-only commands run without an approval " +
                        "dialog in every mode. Redirections, in-place edits and anything else keep asking."
                )
        }
        row {
            checkBox("Open the Subagents window when a subagent starts")
                .bindSelected(settings::autoOpenSubagents)
                .comment("When off, the chat shows a notice for each started subagent.")
        }
        row {
            comment("The profile, mode, model and effort apply to conversations started after the change.")
        }
    }

    private fun Row.modeBox(
        property: KMutableProperty0<AgentMode>,
    ): Cell<ComboBox<AgentMode>> = comboBox(AgentMode.entries.toList())
        .applyToComponent {
            renderer = SimpleListCellRenderer.create("") { mode: AgentMode -> mode.label }
        }
        .bind(property)

    private fun Row.modelBox(
        property: KMutableProperty0<AgentModel>,
    ): Cell<ComboBox<AgentModel>> = comboBox(AgentModel.entries.toList())
        .applyToComponent {
            renderer = SimpleListCellRenderer.create("") { model: AgentModel -> model.label }
        }
        .bind(property)

    private fun Row.effortBox(
        property: KMutableProperty0<EffortLevel>,
    ): Cell<ComboBox<EffortLevel>> = comboBox(EffortLevel.entries.toList())
        .applyToComponent {
            renderer = SimpleListCellRenderer.create("") { effort: EffortLevel -> effort.label }
        }
        .bind(property)

    private fun <T : Any> Cell<ComboBox<T>>.bind(
        property: KMutableProperty0<T>,
    ): Cell<ComboBox<T>> = bindItem({ property.get() }, { value -> value?.let(property::set) })
}
