package com.danielverse.ecommerce

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Pure, offline calculator logic for the four DanielVerse e-commerce tools.
 * No network, no telemetry, no persistence. All figures are estimates only
 * and are not tax, customs, accounting or inventory advice.
 */
object Calculators {

    // ---------- TariffScope: landed cost ----------

    data class LandedCostResult(
        val dutyAmount: Double,
        val landedCost: Double,
        val profitPerUnit: Double,
        val marginPercent: Double
    )

    /**
     * Duty is charged on (product cost + shipping), then flat fees are added.
     * Margin is (sale price - landed cost) / sale price, as a percentage.
     */
    fun landedCost(
        productCost: Double,
        shipping: Double,
        dutyPercent: Double,
        fees: Double,
        salePrice: Double
    ): LandedCostResult {
        require(productCost >= 0 && shipping >= 0 && dutyPercent >= 0 && fees >= 0) {
            "Costs, shipping, duty and fees must not be negative."
        }
        require(salePrice > 0) { "Sale price must be greater than zero." }
        val dutyAmount = (productCost + shipping) * dutyPercent / 100.0
        val landed = productCost + shipping + dutyAmount + fees
        val profit = salePrice - landed
        return LandedCostResult(
            dutyAmount = dutyAmount,
            landedCost = landed,
            profitPerUnit = profit,
            marginPercent = profit / salePrice * 100.0
        )
    }

    // ---------- ReturnScope: returns impact ----------

    data class ReturnsResult(
        val expectedReturns: Double,
        val refundImpact: Double,
        val returnShippingImpact: Double,
        val totalImpact: Double,
        val netRevenue: Double,
        val impactPerOrder: Double
    )

    fun returnsImpact(
        orders: Double,
        returnRatePercent: Double,
        averageOrderValue: Double,
        returnShippingCost: Double
    ): ReturnsResult {
        require(orders > 0) { "Orders must be greater than zero." }
        require(returnRatePercent in 0.0..100.0) { "Return rate must be between 0 and 100 percent." }
        require(averageOrderValue >= 0 && returnShippingCost >= 0) {
            "Average order value and return shipping cost must not be negative."
        }
        val expectedReturns = orders * returnRatePercent / 100.0
        val refundImpact = expectedReturns * averageOrderValue
        val shippingImpact = expectedReturns * returnShippingCost
        val total = refundImpact + shippingImpact
        return ReturnsResult(
            expectedReturns = expectedReturns,
            refundImpact = refundImpact,
            returnShippingImpact = shippingImpact,
            totalImpact = total,
            netRevenue = orders * averageOrderValue - refundImpact,
            impactPerOrder = total / orders
        )
    }

    // ---------- ListingScope: listing checklist score ----------

    data class ListingResult(
        val score: Int,
        val titlePoints: Int,
        val imagePoints: Int,
        val bulletPoints: Int,
        val keywordPoints: Int,
        val tips: List<String>
    )

    /**
     * Each of the four checks is worth 25 points.
     * Title: full points at 80-200 characters, scaled below 80, docked above 200.
     * Images: full points at 7 or more. Bullets: full at 5 or more.
     * Keywords: full at 10 or more.
     */
    fun listingScore(
        titleLength: Int,
        imageCount: Int,
        bulletCount: Int,
        keywordCount: Int
    ): ListingResult {
        require(titleLength >= 0 && imageCount >= 0 && bulletCount >= 0 && keywordCount >= 0) {
            "Counts must not be negative."
        }
        val tips = mutableListOf<String>()

        val titlePoints = when {
            titleLength in 80..200 -> 25
            titleLength < 80 -> (25.0 * titleLength / 80.0).toInt()
            else -> max(10, 25 - (titleLength - 200) / 20)
        }
        if (titleLength < 80) tips += "Title is short: aim for 80-200 characters with the main keyword near the front."
        if (titleLength > 200) tips += "Title is long: trim toward 200 characters so it does not get cut off in search results."

        val imagePoints = min(25, (25.0 * imageCount / 7.0).toInt().let { if (imageCount >= 7) 25 else it })
        if (imageCount < 7) tips += "Add more images: 7 or more (front, back, scale, in-use, packaging) lifts conversion."

        val bulletPoints = if (bulletCount >= 5) 25 else (25.0 * bulletCount / 5.0).toInt()
        if (bulletCount < 5) tips += "Add bullet points: 5 benefit-led bullets beat a wall of description text."

        val keywordPoints = if (keywordCount >= 10) 25 else (25.0 * keywordCount / 10.0).toInt()
        if (keywordCount < 10) tips += "Cover more search terms: list 10+ buyer keywords and weave them into title and bullets."

        if (tips.isEmpty()) tips += "Listing basics look complete. Next lever: price, reviews and delivery promise."

        return ListingResult(
            score = titlePoints + imagePoints + bulletPoints + keywordPoints,
            titlePoints = titlePoints,
            imagePoints = imagePoints,
            bulletPoints = bulletPoints,
            keywordPoints = keywordPoints,
            tips = tips
        )
    }

    // ---------- StockPilot: reorder point ----------

    data class StockResult(
        val reorderPoint: Double,
        val daysOfStockLeft: Double,
        val suggestedOrderQty: Double,
        val reorderNow: Boolean
    )

    /**
     * Reorder point = daily sales x lead time x safety factor (factor >= 1).
     * Suggested order quantity brings stock up to 30 days of cover.
     */
    fun stockPlan(
        dailySales: Double,
        leadTimeDays: Double,
        currentStock: Double,
        safetyFactor: Double
    ): StockResult {
        require(dailySales > 0) { "Daily sales must be greater than zero." }
        require(leadTimeDays >= 0 && currentStock >= 0) {
            "Lead time and current stock must not be negative."
        }
        require(safetyFactor >= 1.0) { "Safety factor must be 1.0 or higher (try 1.2-1.5)." }
        val reorderPoint = dailySales * leadTimeDays * safetyFactor
        val daysLeft = currentStock / dailySales
        val targetStock = dailySales * 30.0
        val orderQty = max(0.0, ceil(targetStock - currentStock))
        return StockResult(
            reorderPoint = reorderPoint,
            daysOfStockLeft = daysLeft,
            suggestedOrderQty = orderQty,
            reorderNow = currentStock <= reorderPoint
        )
    }
}
