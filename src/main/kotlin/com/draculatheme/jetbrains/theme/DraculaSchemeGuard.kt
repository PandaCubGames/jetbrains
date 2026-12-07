package com.draculatheme.jetbrains.theme

import com.intellij.ide.ui.LafManager
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.openapi.options.Scheme

/**
 * Puts the editor back on the Pandracula color scheme when a plugin update left it on the IDE's
 * stock scheme.
 *
 * Updating a theme plugin without a restart unloads its themes and color schemes, so the IDE
 * briefly falls back to its default theme and Darcula. While switching away it records Darcula
 * as the scheme "chosen" for the Pandracula theme, and when the updated plugin brings the theme
 * back it applies that recorded scheme. The result is a Pandracula UI around a Darcula editor.
 *
 * Only a stock fallback scheme is replaced: any other scheme, including the user's own copy of a
 * Pandracula scheme, is a deliberate choice and is left alone. Callers run this only after the
 * plugin was installed or updated, never on an ordinary startup, so a user who picks Darcula on
 * purpose keeps it until the next update at most.
 */
object DraculaSchemeGuard {

    /** Runs [restoreEditorScheme] once the current UI event, and any open dialog, has finished. */
    fun scheduleRestore() {
        // The IDE re-applies the theme and its recorded scheme from its own plugin-loaded
        // listener, in no fixed order relative to ours. invokeLater runs after it. The default
        // modality also waits for the Plugins settings dialog to close, so applying that
        // dialog can't put the old scheme back afterwards.
        ApplicationManager.getApplication().invokeLater(::restoreEditorScheme)
    }

    private fun restoreEditorScheme() {
        val theme = LafManager.getInstance().currentUIThemeLookAndFeel ?: return
        // Only our own themes. Their provider class loader is the one that loaded this class.
        if (theme.providerClassLoader !== DraculaSchemeGuard::class.java.classLoader) return
        // The IDE replaces the theme's editorScheme path with the scheme's name once it loads it.
        val wanted = theme.editorSchemeId ?: return

        val colors = EditorColorsManager.getInstance()
        val current = Scheme.getBaseName(colors.globalScheme.name)
        if (current == wanted || current !in fallbackSchemeNames()) return

        // Prefer the user's edited copy of our scheme, if they made changes to it.
        val scheme = colors.getScheme(Scheme.EDITABLE_COPY_PREFIX + wanted) ?: colors.getScheme(wanted) ?: return
        colors.setGlobalScheme(scheme)
    }

    /** The stock schemes the IDE falls back to when a theme's own scheme disappears. */
    private fun fallbackSchemeNames(): Set<String> {
        val laf = LafManager.getInstance()
        return setOfNotNull(
            "Darcula",
            EditorColorsManager.getDefaultSchemeName(),
            laf.defaultDarkLaf?.editorSchemeId,
            laf.defaultLightLaf?.editorSchemeId,
        )
    }
}
