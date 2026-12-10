package com.draculatheme.jetbrains.theme

import com.intellij.ide.plugins.DynamicPluginListener
import com.intellij.ide.plugins.IdeaPluginDescriptor
import com.intellij.ide.plugins.cl.PluginAwareClassLoader

/**
 * Notices when this plugin is installed or updated without an IDE restart, which is when the IDE
 * can leave a Pandracula theme on the wrong editor color scheme (see [DraculaSchemeGuard]).
 */
class DraculaPluginListener : DynamicPluginListener {
    override fun pluginLoaded(pluginDescriptor: IdeaPluginDescriptor) {
        val ownId = (DraculaPluginListener::class.java.classLoader as? PluginAwareClassLoader)?.pluginId
        if (pluginDescriptor.pluginId == ownId) {
            DraculaSchemeGuard.scheduleRestore()
        }
    }
}
