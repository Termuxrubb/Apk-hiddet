package com.example.stealth

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.MainActivity

/**
 * Launches StealthVault when the user dials *#*#7788#*#* in the phone app,
 * allowing recovery even when all launcher aliases are hidden from drawer and search.
 */
class SecretCodeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(launchIntent)
    }
}
