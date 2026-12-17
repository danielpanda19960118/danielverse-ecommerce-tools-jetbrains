package com.danielverse.ecommerce

import com.intellij.ide.BrowserUtil
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTabbedPane
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.components.JBTextField
import java.awt.BorderLayout
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Insets
import javax.swing.JButton
import javax.swing.JPanel
import javax.swing.JScrollPane

/**
 * One tool window, four offline calculator tabs.
 * The only network action in the whole plugin is the explicit
 * "Open pilot pricing" button, which opens the pricing page in
 * the user's browser via BrowserUtil. Nothing is sent anywhere.
 */
class EcommercePanel {

    val content: JPanel = JPanel(BorderLayout())

    init {
        val tabs = JBTabbedPane()
        tabs.addTab("TariffScope", tariffTab())
        tabs.addTab("ReturnScope", returnsTab())
        tabs.addTab("ListingScope", listingTab())
        tabs.addTab("StockPilot", stockTab())
        content.add(tabs, BorderLayout.CENTER)

        val footer = JPanel(BorderLayout())
        footer.add(
            JBLabel("Estimates only - not tax, customs, accounting or inventory advice. All math runs offline."),
            BorderLayout.CENTER
        )
        val pilotButton = JButton("Open pilot pricing")
        pilotButton.addActionListener { BrowserUtil.browse(PILOT_URL) }
        footer.add(pilotButton, BorderLayout.EAST)
        content.add(footer, BorderLayout.SOUTH)
    }

    // ---------- tabs ----------

    private fun tariffTab(): JPanel {
        val cost = field("10")
        val shipping = field("2")
        val duty = field("25")
        val fees = field("1")
        val sale = field("32")
        val out = output()
        val calc = JButton("Calculate landed cost")
        calc.addActionListener {
            runCatching {
                val r = Calculators.landedCost(
                    num(cost, "Product cost"), num(shipping, "Shipping"),
                    num(duty, "Duty %"), num(fees, "Fees"), num(sale, "Sale price")
                )
                out.text = """
                    Duty amount:      ${money(r.dutyAmount)}
                    Landed cost:      ${money(r.landedCost)} per unit
                    Profit per unit:  ${money(r.profitPerUnit)}
                    Margin:           ${pct(r.marginPercent)} of sale price

                    Duty is estimated on product cost + shipping.
                    Real duty depends on HS code, origin and trade programs.
                """.trimIndent()
            }.onFailure { out.text = "Check your inputs: ${it.message}" }
        }
        return form(
            "Landed cost before you list: product cost + shipping + duty + fees, against your sale price.",
            listOf(
                "Product cost per unit" to cost,
                "Shipping per unit" to shipping,
                "Duty %" to duty,
                "Fees per unit (platform, payment, other)" to fees,
                "Sale price" to sale
            ),
            calc, out
        )
    }

    private fun returnsTab(): JPanel {
        val orders = field("1000")
        val rate = field("10")
        val aov = field("50")
        val ship = field("6")
        val out = output()
        val calc = JButton("Calculate returns impact")
        calc.addActionListener {
            runCatching {
                val r = Calculators.returnsImpact(
                    num(orders, "Orders"), num(rate, "Return rate %"),
                    num(aov, "Average order value"), num(ship, "Return shipping cost")
                )
                out.text = """
                    Expected returns:       ${plain(r.expectedReturns)} orders
                    Refund impact:          ${money(r.refundImpact)}
                    Return shipping impact: ${money(r.returnShippingImpact)}
                    Total returns impact:   ${money(r.totalImpact)}
                    Net revenue after refunds: ${money(r.netRevenue)}
                    Impact per order:       ${money(r.impactPerOrder)}
                """.trimIndent()
            }.onFailure { out.text = "Check your inputs: ${it.message}" }
        }
        return form(
            "What returns really cost: expected refunds plus return shipping, per period and per order.",
            listOf(
                "Orders in period" to orders,
                "Return rate %" to rate,
                "Average order value" to aov,
                "Return shipping cost per return" to ship
            ),
            calc, out
        )
    }

    private fun listingTab(): JPanel {
        val title = field("120")
        val images = field("7")
        val bullets = field("5")
        val keywords = field("10")
        val out = output()
        val calc = JButton("Score my listing")
        calc.addActionListener {
            runCatching {
                val r = Calculators.listingScore(
                    intNum(title, "Title length"), intNum(images, "Images"),
                    intNum(bullets, "Bullet points"), intNum(keywords, "Keywords")
                )
                out.text = buildString {
                    appendLine("Listing score: ${r.score} / 100")
                    appendLine("  Title:    ${r.titlePoints} / 25")
                    appendLine("  Images:   ${r.imagePoints} / 25")
                    appendLine("  Bullets:  ${r.bulletPoints} / 25")
                    appendLine("  Keywords: ${r.keywordPoints} / 25")
                    appendLine()
                    appendLine("Tips:")
                    r.tips.forEach { appendLine("- $it") }
                }
            }.onFailure { out.text = "Check your inputs: ${it.message}" }
        }
        return form(
            "Listing checklist score: title, images, bullets and keywords, 25 points each.",
            listOf(
                "Title length (characters)" to title,
                "Image count" to images,
                "Bullet point count" to bullets,
                "Buyer keywords covered" to keywords
            ),
            calc, out
        )
    }

    private fun stockTab(): JPanel {
        val daily = field("10")
        val lead = field("7")
        val stock = field("50")
        val safety = field("1.5")
        val out = output()
        val calc = JButton("Calculate reorder plan")
        calc.addActionListener {
            runCatching {
                val r = Calculators.stockPlan(
                    num(daily, "Daily sales"), num(lead, "Lead time days"),
                    num(stock, "Current stock"), num(safety, "Safety factor")
                )
                out.text = """
                    Reorder point:        ${plain(r.reorderPoint)} units
                    Days of stock left:   ${plain(r.daysOfStockLeft)} days
                    Suggested order qty:  ${plain(r.suggestedOrderQty)} units (30-day cover)
                    ${if (r.reorderNow) "REORDER NOW: stock is at or below the reorder point."
                      else "No reorder needed yet."}
                """.trimIndent()
            }.onFailure { out.text = "Check your inputs: ${it.message}" }
        }
        return form(
            "Reorder point = daily sales x lead time x safety factor (1.2-1.5 is typical).",
            listOf(
                "Daily sales (units)" to daily,
                "Lead time (days)" to lead,
                "Current stock (units)" to stock,
                "Safety factor (1.0 or higher)" to safety
            ),
            calc, out
        )
    }

    // ---------- helpers ----------

    private fun form(
        intro: String,
        rows: List<Pair<String, JBTextField>>,
        button: JButton,
        out: JBTextArea
    ): JPanel {
        val panel = JPanel(BorderLayout())
        val grid = JPanel(GridBagLayout())
        val c = GridBagConstraints()
        c.insets = Insets(4, 8, 4, 8)
        c.anchor = GridBagConstraints.WEST

        c.gridx = 0; c.gridy = 0; c.gridwidth = 2
        grid.add(JBLabel(intro), c)
        c.gridwidth = 1

        rows.forEachIndexed { i, (label, field) ->
            c.gridx = 0; c.gridy = i + 1; c.weightx = 0.0
            grid.add(JBLabel(label), c)
            c.gridx = 1; c.weightx = 1.0; c.fill = GridBagConstraints.HORIZONTAL
            grid.add(field, c)
            c.fill = GridBagConstraints.NONE
        }

        c.gridx = 0; c.gridy = rows.size + 1; c.gridwidth = 2
        grid.add(button, c)

        panel.add(grid, BorderLayout.NORTH)
        panel.add(JScrollPane(out), BorderLayout.CENTER)
        return panel
    }

    private fun field(default: String) = JBTextField(default, 14)

    private fun output(): JBTextArea {
        val area = JBTextArea(10, 40)
        area.isEditable = false
        area.lineWrap = true
        area.wrapStyleWord = true
        area.text = "Fill in the numbers and press Calculate."
        return area
    }

    private fun num(field: JBTextField, name: String): Double =
        field.text.trim().toDoubleOrNull()
            ?: throw IllegalArgumentException("$name must be a number.")

    private fun intNum(field: JBTextField, name: String): Int =
        field.text.trim().toIntOrNull()
            ?: throw IllegalArgumentException("$name must be a whole number.")

    private fun money(v: Double) = String.format("$%,.2f", v)
    private fun pct(v: Double) = String.format("%.1f%%", v)
    private fun plain(v: Double) = String.format("%,.1f", v)

    companion object {
        const val PILOT_URL = "https://danielverse-store.pages.dev/pricing"
    }
}
