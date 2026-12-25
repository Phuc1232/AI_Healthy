package com.aihealthy.app.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class TopLevelBackStackTest {

    @Test
    fun `popToTopLevel from Nutrition child flow returns cleanly to NutritionRoute`() {
        val stack = TopLevelBackStack(NutritionRoute)
        stack.push(FoodConfirmationRoute("demo-manual"))
        assertEquals(FoodConfirmationRoute("demo-manual"), stack.currentKey)

        stack.popToTopLevel(NutritionRoute)

        assertEquals(NutritionRoute, stack.currentKey)
        assertEquals(NutritionRoute, stack.topLevelKey)
        assertEquals(listOf<AiHealthyRoute>(NutritionRoute), stack.backStack.toList())
    }

    @Test
    fun `popToTopLevel from Home scanner flow clears Home stack and lands on Nutrition`() {
        val stack = TopLevelBackStack(HomeRoute)
        stack.push(FoodScannerRoute)
        stack.push(FoodConfirmationRoute("demo-scan"))

        stack.popToTopLevel(NutritionRoute)

        assertEquals(NutritionRoute, stack.currentKey)
        assertEquals(NutritionRoute, stack.topLevelKey)

        // Switching back to Home should show HomeRoute, not stale FoodConfirmationRoute
        stack.addTopLevel(HomeRoute)
        assertEquals(HomeRoute, stack.currentKey)
        assertEquals(listOf<AiHealthyRoute>(NutritionRoute, HomeRoute), stack.backStack.toList())
    }

    @Test
    fun `popToTopLevel clears stale children on target tab as well`() {
        val stack = TopLevelBackStack(NutritionRoute)
        stack.push(FoodConfirmationRoute("stale"))
        stack.addTopLevel(HomeRoute)
        stack.push(FoodScannerRoute)

        stack.popToTopLevel(NutritionRoute)

        assertEquals(NutritionRoute, stack.currentKey)
        assertEquals(listOf<AiHealthyRoute>(HomeRoute, NutritionRoute), stack.backStack.toList())
    }
}
