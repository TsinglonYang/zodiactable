package com.example.zodiactableapp.shared

import com.example.zodiactableapp.model.Zodiac
import org.junit.Assert.assertEquals
import org.junit.Test

class GroupLevelEngineTest {

    private fun engine(): GroupLevelEngine {
        val z = Zodiac.values()
        val groups = MutableList(GroupLevelEngine.GROUP_COUNT) { i ->
            setOf(z[i % 12], z[(i + 1) % 12], z[(i + 2) % 12], z[(i + 3) % 12])
        }
        groups[0] = setOf(Zodiac.鼠, Zodiac.牛, Zodiac.虎, Zodiac.兔)
        return GroupLevelEngine(groups)
    }

    @Test
    fun climbsToMaxAndStaysAtMax() {
        val engine = engine()
        val active = BooleanArray(GroupLevelEngine.GROUP_COUNT) { true }
        var levels = IntArray(GroupLevelEngine.GROUP_COUNT) { GroupLevelEngine.MIN_LEVEL }

        // 开奖=龙，不在第 1 组（鼠牛虎兔）中：1→2→…→MAX→MAX→MAX
        val expected = (2..GroupLevelEngine.MAX_LEVEL).toList() +
            List(3) { GroupLevelEngine.MAX_LEVEL }
        expected.forEachIndexed { day, exp ->
            levels = engine.evolveOneDay(levels, active, Zodiac.龙)
            assertEquals("第 ${day + 1} 天", exp, levels[0])
        }
    }

    @Test
    fun hitResetsToLevelOne() {
        val engine = engine()
        val active = BooleanArray(GroupLevelEngine.GROUP_COUNT) { true }
        var levels = IntArray(GroupLevelEngine.GROUP_COUNT) { GroupLevelEngine.MAX_LEVEL }

        // 开奖=鼠，在第 1 组中 => 降回 1 级
        levels = engine.evolveOneDay(levels, active, Zodiac.鼠)
        assertEquals(GroupLevelEngine.MIN_LEVEL, levels[0])
    }
}
