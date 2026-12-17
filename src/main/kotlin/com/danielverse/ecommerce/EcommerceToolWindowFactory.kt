package com.danielverse.ecommerce

import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory

class EcommerceToolWindowFactory : ToolWindowFactory, DumbAware {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val panel = EcommercePanel()
        val content = ContentFactory.getInstance()
            .createContent(panel.content, "Calculators", false)
        toolWindow.contentManager.addContent(content)
    }
}
