package com.example.stealth

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.example.data.DisguiseIconMode

/**
 * Manages real Android launcher activity-alias toggling so the user can disguise
 * StealthVault as Calculator/QuickNotes or hide it completely from the app drawer & launcher search.
 */
class LauncherDisguiseManager(private val context: Context) {
    private val pm = context.packageManager

    private val defaultAlias = ComponentName(context, "com.example.DefaultLauncherAlias")
    private val calcAlias = ComponentName(context, "com.example.CalcLauncherAlias")
    private val notesAlias = ComponentName(context, "com.example.NotesLauncherAlias")

    fun applyMode(mode: DisguiseIconMode) {
        setComponentEnabled(defaultAlias, mode == DisguiseIconMode.DEFAULT)
        setComponentEnabled(calcAlias, mode == DisguiseIconMode.CALCULATOR)
        setComponentEnabled(notesAlias, mode == DisguiseIconMode.NOTES)
    }

    private fun setComponentEnabled(component: ComponentName, enabled: Boolean) {
        val desiredState = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        val currentState = pm.getComponentEnabledSetting(component)
        if (currentState != desiredState) {
            pm.setComponentEnabledSetting(
                component,
                desiredState,
                PackageManager.DONT_KILL_APP
            )
        }
    }
}
