package com.danielverse.ecommerce

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorsTest {

    @Test
    fun landedCostAddsDutyOnCostPlusShipping() {
        // cost 10 + shipping 2 = 12; duty 25% = 3; fees 1 -> landed 16
        val r = Calculators.landedCost(10.0, 2.0, 25.0, 1.0, 32.0)
        assertEquals(3.0, r.dutyAmount, 0.001)
        assertEquals(16.0, r.landedCost, 0.001)
        assertEquals(16.0, r.profitPerUnit, 0.001)
        assertEquals(50.0, r.marginPercent, 0.001)
    }

    @Test
    fun landedCostCanGoNegativeMargin() {
        val r = Calculators.landedCost(20.0, 5.0, 10.0, 2.0, 25.0)
        assertTrue(r.profitPerUnit < 0)
        assertTrue(r.marginPercent < 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun landedCostRejectsZeroSalePrice() {
        Calculators.landedCost(10.0, 2.0, 25.0, 1.0, 0.0)
    }

    @Test
    fun returnsImpactMath() {
        // 1000 orders, 10% returns, AOV 50, return shipping 6
        val r = Calculators.returnsImpact(1000.0, 10.0, 50.0, 6.0)
        assertEquals(100.0, r.expectedReturns, 0.001)
        assertEquals(5000.0, r.refundImpact, 0.001)
        assertEquals(600.0, r.returnShippingImpact, 0.001)
        assertEquals(5600.0, r.totalImpact, 0.001)
        assertEquals(45000.0, r.netRevenue, 0.001)
        assertEquals(5.6, r.impactPerOrder, 0.001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun returnsRejectsRateOver100() {
        Calculators.returnsImpact(100.0, 101.0, 50.0, 6.0)
    }

    @Test
    fun listingPerfectScore() {
        val r = Calculators.listingScore(120, 7, 5, 10)
        assertEquals(100, r.score)
        assertEquals(1, r.tips.size)
    }

    @Test
    fun listingWeakScoreHasTips() {
        val r = Calculators.listingScore(20, 1, 1, 2)
        assertTrue(r.score < 40)
        assertEquals(4, r.tips.size)
    }

    @Test
    fun stockPlanMath() {
        // 10/day, 7-day lead, factor 1.5 -> reorder point 105
        val r = Calculators.stockPlan(10.0, 7.0, 50.0, 1.5)
        assertEquals(105.0, r.reorderPoint, 0.001)
        assertEquals(5.0, r.daysOfStockLeft, 0.001)
        // 30-day cover target 300, have 50 -> order 250
        assertEquals(250.0, r.suggestedOrderQty, 0.001)
        assertTrue(r.reorderNow)
    }

    @Test
    fun stockPlanNoReorderWhenWellStocked() {
        val r = Calculators.stockPlan(10.0, 7.0, 400.0, 1.2)
        assertFalse(r.reorderNow)
        assertEquals(0.0, r.suggestedOrderQty, 0.001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun stockRejectsSafetyFactorBelowOne() {
        Calculators.stockPlan(10.0, 7.0, 50.0, 0.5)
    }
}
