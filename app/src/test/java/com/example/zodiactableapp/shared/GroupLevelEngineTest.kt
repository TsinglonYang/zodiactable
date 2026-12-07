package com.example.zodiactableapp.shared

import com.example.zodiactableapp.model.Zodiac
import org.junit.Assert.assertEquals
import org.junit.Test

class GroupLevelEngineTest {

    private fun engine(): GroupLevelEngine {
        val z = Zodiac.values()
        val groups = MutableList(GroupLevelEngine.GROUP_COUNT) { i ->
            setOf(z[i % 12], z[(i + 1) % 12], z[(i + 2) % 12])
        }
        groups[0] = setOf(Zodiac.鼠, Zodiac.牛, Zodiac.虎)
        return GroupLevelEngine(groups)
    }

    private fun aCaps() = IntArray(GroupLevelEngine.GROUP_COUNT) {
        GroupLevelEngine.MAX_LEVEL_A
    }

    @Test
    fun climbsToLevelAMaxAndStays() {
        val engine = engine()
        val active = BooleanArray(GroupLevelEngine.GROUP_COUNT) { true }
        val maxLevels = aCaps()
        var levels = IntArray(GroupLevelEngine.GROUP_COUNT) { GroupLevelEngine.MIN_LEVEL }

        // 开奖=龙，不在第 1 组（鼠牛虎）中：1→2→…→22→22→22
        val expected = (2..GroupLevelEngine.MAX_LEVEL_A).toList() +
            List(3) { GroupLevelEngine.MAX_LEVEL_A }
        expected.forEachIndexed { day, exp ->
            levels = engine.evolveOneDay(levels, active, Zodiac.龙, maxLevels)
            assertEquals("第 ${day + 1} 天", exp, levels[0])
        }
    }

    @Test
    fun climbsToLevelBMaxAndStays() {
        val engine = engine()
        val active = BooleanArray(GroupLevelEngine.GROUP_COUNT) { true }
        val maxLevels = aCaps().also { it[0] = GroupLevelEngine.MAX_LEVEL_B }
        var levels = IntArray(GroupLevelEngine.GROUP_COUNT) { GroupLevelEngine.MIN_LEVEL }

        // 第 1 组按 B 类计算，最高 20 级
        val expected = (2..GroupLevelEngine.MAX_LEVEL_B).toList() +
            List(3) { GroupLevelEngine.MAX_LEVEL_B }
        expected.forEachIndexed { day, exp ->
            levels = engine.evolveOneDay(levels, active, Zodiac.龙, maxLevels)
            assertEquals("第 ${day + 1} 天", exp, levels[0])
        }
    }

    @Test
    fun appliesPerGroupMaxLevels() {
        val engine = engine()
        val active = BooleanArray(GroupLevelEngine.GROUP_COUNT) { true }
        val maxLevels = aCaps().also { it[0] = GroupLevelEngine.MAX_LEVEL_B }
        var levels = IntArray(GroupLevelEngine.GROUP_COUNT) { GroupLevelEngine.MIN_LEVEL }

        repeat(GroupLevelEngine.MAX_LEVEL_A + 5) {
            levels = engine.evolveOneDay(levels, active, Zodiac.龙, maxLevels)
        }

        assertEquals(GroupLevelEngine.MAX_LEVEL_B, levels[0])
        assertEquals(GroupLevelEngine.MAX_LEVEL_A, levels[1])
    }

    @Test
    fun hitResetsToLevelOne() {
        val engine = engine()
        val active = BooleanArray(GroupLevelEngine.GROUP_COUNT) { true }
        var levels = IntArray(GroupLevelEngine.GROUP_COUNT) { GroupLevelEngine.MAX_LEVEL_A }

        // 开奖=鼠，在第 1 组中 => 降回 1 级
        levels = engine.evolveOneDay(levels, active, Zodiac.鼠, aCaps())
        assertEquals(GroupLevelEngine.MIN_LEVEL, levels[0])
    }
}
