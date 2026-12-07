package com.example

import com.example.domain.model.CalDate
import com.example.icon.DynamicIconManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DynamicIconManagerTest {

  @Test
  fun `alias mapping formats weekday index and zero padded day`() {
    val mondayDec7 = CalDate(2026, 12, 7)
    assertEquals(1, mondayDec7.dayOfWeekIndex)
    assertEquals("com.example.DynamicDayIcon_1_07", DynamicIconManager.aliasClassNameFor(mondayDec7))

    val sundayNov1 = CalDate(2026, 11, 1)
    assertEquals(0, sundayNov1.dayOfWeekIndex)
    assertEquals("com.example.DynamicDayIcon_0_01", DynamicIconManager.aliasClassNameFor(sundayNov1))

    val thursdayDec31 = CalDate(2026, 12, 31)
    assertEquals(4, thursdayDec31.dayOfWeekIndex)
    assertEquals("com.example.DynamicDayIcon_4_31", DynamicIconManager.aliasClassNameFor(thursdayDec31))
  }

  @Test
  fun `all dynamic alias names cover all 7 weekdays by 31 days uniquely`() {
    val all = DynamicIconManager.allDynamicAliasClassNames
    assertEquals(217, all.size)
    assertEquals(217, all.toSet().size)
    assertTrue(all.contains("com.example.DynamicDayIcon_0_01"))
    assertTrue(all.contains("com.example.DynamicDayIcon_6_31"))
  }
}
