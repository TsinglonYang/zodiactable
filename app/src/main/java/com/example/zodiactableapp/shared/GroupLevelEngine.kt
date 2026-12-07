package com.example.zodiactableapp.shared

import com.example.zodiactableapp.model.Zodiac
import kotlin.math.min

/**
 * 220 个小组等级推进引擎（12 生肖任选 3 个，纯业务类，不依赖 Android）
 *
 * 等级范围：
 * - A 类（小组不含当年生肖）：1..22
 * - B 类（小组含当年生肖）：1..20
 *
 * 规则（当日开奖为 X）：
 * - 若【该小组包含 X】且【该小组属于已投注/已激活集合】 => level = 1
 * - 否则 level = min(level + 1, 该小组上限)，到顶后保持
 */
class GroupLevelEngine(
    private val groupMembers: List<Set<Zodiac>>
) {
    companion object {
        const val GROUP_SIZE = 3
        const val GROUP_COUNT = 220
        const val MIN_LEVEL = 1
        const val MAX_LEVEL_A = 22
        const val MAX_LEVEL_B = 20
    }

    /**
     * 核心：给定“某天开始前的 levels + activeBet + draw + 每组上限”，返回推进后的 levels
     * maxLevels[gid] 由 ViewModel 按“该小组是否含当年生肖”计算：A 类 22，B 类 20。
     * ✅ 不依赖内部状态，方便在 ViewModel 里按日期回算历史。
     */
    fun evolveOneDay(
        currentLevels: IntArray,
        activeBet: BooleanArray,
        draw: Zodiac,
        maxLevels: IntArray = IntArray(GROUP_COUNT) { MAX_LEVEL_A }
    ): IntArray {
        val out = IntArray(GROUP_COUNT) { MIN_LEVEL }

        for (gid in 0 until GROUP_COUNT) {
            val contains = groupMembers[gid].contains(draw)
            val isActive = activeBet[gid]

            out[gid] = when {
                // 命中当日生肖且已激活：降回 1 级
                contains && isActive -> MIN_LEVEL
                // 逐级上升，到该小组上限后保持
                else -> min(currentLevels[gid] + 1, maxLevels[gid])
            }
        }
        return out
    }
}
