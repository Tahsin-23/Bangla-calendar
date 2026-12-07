package com.example.icon

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.example.domain.model.CalDate

enum class DynamicIconSyncOutcome {
  UP_TO_DATE,
  UPDATED_TO_DYNAMIC,
  UPDATED_TO_FALLBACK,
  CACHE_REFRESHED,
  FALLBACK_DUE_TO_ERROR,
}

data class DynamicIconStatus(
  val today: CalDate,
  val isDynamicEnabled: Boolean,
  val isUsingFallback: Boolean,
  val activeAliasName: String,
  val launcherLabel: String,
  val lastSyncTimeMs: Long,
)

object DynamicIconManager {

  const val FALLBACK_ALIAS_CLASS = "com.example.LauncherFallbackAlias"
  private const val DYNAMIC_ALIAS_PREFIX = "com.example.DynamicDayIcon_"

  private const val PREFS_NAME = "dinponji_dynamic_icon_prefs"
  private const val KEY_DYNAMIC_ENABLED = "dynamic_icon_enabled"
  private const val KEY_LAST_SYNCED_ALIAS = "last_synced_alias"
  private const val KEY_LAST_SYNCED_DATE_ISO = "last_synced_date_iso"
  private const val KEY_LAST_SYNC_TIME_MS = "last_sync_time_ms"
  private const val KEY_FALLBACK_DUE_TO_ERROR = "fallback_due_to_error"

  private val syncLock = Any()

  val allDynamicAliasClassNames: List<String> by lazy {
    buildList(217) {
      for (weekday in 0..6) {
        for (day in 1..31) {
          add("${DYNAMIC_ALIAS_PREFIX}${weekday}_${day.toString().padStart(2, '0')}")
        }
      }
    }
  }

  fun aliasClassNameFor(date: CalDate): String =
    "${DYNAMIC_ALIAS_PREFIX}${date.dayOfWeekIndex}_${date.day.toString().padStart(2, '0')}"

  fun isDynamicIconEnabled(context: Context): Boolean {
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getBoolean(KEY_DYNAMIC_ENABLED, true)
  }

  fun setDynamicIconEnabled(context: Context, enabled: Boolean): DynamicIconStatus {
    val appCtx = context.applicationContext
    appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putBoolean(KEY_DYNAMIC_ENABLED, enabled)
      .apply()
    syncIcon(appCtx, forceRefresh = false)
    return getStatus(appCtx)
  }

  fun syncIcon(context: Context, forceRefresh: Boolean = false): DynamicIconSyncOutcome {
    val appCtx = context.applicationContext
    synchronized(syncLock) {
      val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      val pm = appCtx.packageManager
      val pkgName = appCtx.packageName
      val today = CalDate.today()
      val dynamicEnabled = prefs.getBoolean(KEY_DYNAMIC_ENABLED, true)
      val desiredAlias = if (dynamicEnabled) aliasClassNameFor(today) else FALLBACK_ALIAS_CLASS

      return try {
        val allManagedAliases = buildList(218) {
          add(FALLBACK_ALIAS_CLASS)
          addAll(allDynamicAliasClassNames)
        }
        val activeAliases = allManagedAliases.filter { isEffectivelyEnabled(pm, pkgName, it) }

        if (!forceRefresh && activeAliases.size == 1 && activeAliases.first() == desiredAlias) {
          prefs.edit()
            .putString(KEY_LAST_SYNCED_ALIAS, desiredAlias)
            .putString(KEY_LAST_SYNCED_DATE_ISO, today.toIsoString())
            .putBoolean(KEY_FALLBACK_DUE_TO_ERROR, false)
            .apply()
          return DynamicIconSyncOutcome.UP_TO_DATE
        }

        val desiredComponent = ComponentName(pkgName, desiredAlias)

        if (forceRefresh && desiredAlias != FALLBACK_ALIAS_CLASS) {
          // Briefly step through fallback alias to force Android launchers to invalidate cached bitmaps.
          val fallbackComponent = ComponentName(pkgName, FALLBACK_ALIAS_CLASS)
          pm.setComponentEnabledSetting(
            fallbackComponent,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
          )
          activeAliases.filter { it != FALLBACK_ALIAS_CLASS }.forEach { alias ->
            pm.setComponentEnabledSetting(
              ComponentName(pkgName, alias),
              PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
              PackageManager.DONT_KILL_APP,
            )
          }
          try {
            Thread.sleep(200L)
          } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
          }
          pm.setComponentEnabledSetting(
            desiredComponent,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
          )
          pm.setComponentEnabledSetting(
            fallbackComponent,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP,
          )
        } else {
          // Always enable the new alias BEFORE disabling old ones so the package always has >= 1 LAUNCHER entry.
          pm.setComponentEnabledSetting(
            desiredComponent,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
          )
          activeAliases.filter { it != desiredAlias }.forEach { oldAlias ->
            pm.setComponentEnabledSetting(
              ComponentName(pkgName, oldAlias),
              PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
              PackageManager.DONT_KILL_APP,
            )
          }
        }

        prefs.edit()
          .putString(KEY_LAST_SYNCED_ALIAS, desiredAlias)
          .putString(KEY_LAST_SYNCED_DATE_ISO, today.toIsoString())
          .putLong(KEY_LAST_SYNC_TIME_MS, System.currentTimeMillis())
          .putBoolean(KEY_FALLBACK_DUE_TO_ERROR, false)
          .apply()

        when {
          forceRefresh -> DynamicIconSyncOutcome.CACHE_REFRESHED
          desiredAlias == FALLBACK_ALIAS_CLASS -> DynamicIconSyncOutcome.UPDATED_TO_FALLBACK
          else -> DynamicIconSyncOutcome.UPDATED_TO_DYNAMIC
        }
      } catch (_: Throwable) {
        // Launcher or OS rejected component update: ensure clean static Dinponji fallback remains enabled.
        runCatching {
          pm.setComponentEnabledSetting(
            ComponentName(pkgName, FALLBACK_ALIAS_CLASS),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
          )
        }
        prefs.edit()
          .putString(KEY_LAST_SYNCED_ALIAS, FALLBACK_ALIAS_CLASS)
          .putBoolean(KEY_FALLBACK_DUE_TO_ERROR, true)
          .apply()
        DynamicIconSyncOutcome.FALLBACK_DUE_TO_ERROR
      }
    }
  }

  fun getStatus(context: Context): DynamicIconStatus {
    val appCtx = context.applicationContext
    val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val pm = appCtx.packageManager
    val pkgName = appCtx.packageName
    val today = CalDate.today()
    val dynamicEnabled = prefs.getBoolean(KEY_DYNAMIC_ENABLED, true)
    val fallbackError = prefs.getBoolean(KEY_FALLBACK_DUE_TO_ERROR, false)
    val lastAlias = prefs.getString(KEY_LAST_SYNCED_ALIAS, null)
    val activeAlias = lastAlias ?: if (isEffectivelyEnabled(pm, pkgName, FALLBACK_ALIAS_CLASS)) {
      FALLBACK_ALIAS_CLASS
    } else {
      aliasClassNameFor(today)
    }

    return DynamicIconStatus(
      today = today,
      isDynamicEnabled = dynamicEnabled,
      isUsingFallback = !dynamicEnabled || fallbackError || activeAlias == FALLBACK_ALIAS_CLASS,
      activeAliasName = activeAlias,
      launcherLabel = detectDefaultLauncherLabel(appCtx),
      lastSyncTimeMs = prefs.getLong(KEY_LAST_SYNC_TIME_MS, 0L),
    )
  }

  private fun isEffectivelyEnabled(
    pm: PackageManager,
    packageName: String,
    className: String,
  ): Boolean {
    val state = pm.getComponentEnabledSetting(ComponentName(packageName, className))
    return when (state) {
      PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
      PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
      PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER,
      PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED -> false
      else -> className == FALLBACK_ALIAS_CLASS
    }
  }

  private fun detectDefaultLauncherLabel(context: Context): String {
    return try {
      val pm = context.packageManager
      val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
      val resolveInfo = pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
      val label = resolveInfo?.loadLabel(pm)?.toString()?.trim()
      if (!label.isNullOrEmpty() && !label.equals("android", ignoreCase = true)) {
        label
      } else {
        "System Launcher"
      }
    } catch (_: Throwable) {
      "System Launcher"
    }
  }
}
