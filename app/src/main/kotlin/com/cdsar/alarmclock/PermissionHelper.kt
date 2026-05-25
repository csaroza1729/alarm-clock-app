package com.cdsar.alarmclock

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class PermissionItem(
    val id: String,
    val title: String,
    val rationale: String,
    val isGranted: (Context) -> Boolean,
    val request: (Activity) -> Unit,
)

@Singleton
class PermissionHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val orderedItems: List<PermissionItem> = buildPermissionList()

    /** Returns the first permission not yet granted whose ID is not in [skipped]. */
    fun firstUngranted(skipped: Set<String> = emptySet()): PermissionItem? =
        orderedItems.firstOrNull { it.id !in skipped && !it.isGranted(context) }

    private fun buildPermissionList() = buildList<PermissionItem> {

        // 1 ── Display over other apps ─────────────────────────────────────────
        add(PermissionItem(
            id        = "overlay",
            title     = "Display over other apps",
            rationale = "This app needs to display over other apps so the alarm screen " +
                        "appears above the lock screen and any currently open app.",
            isGranted = { Settings.canDrawOverlays(it) },
            request   = { act ->
                runCatching {
                    act.startActivity(
                        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                            .setData(Uri.parse("package:${act.packageName}"))
                    )
                }
            },
        ))

        // 2 ── Full-screen intents (API 34+) ───────────────────────────────────
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            add(PermissionItem(
                id        = "full_screen_intent",
                title     = "Full-screen alarm",
                rationale = "This app needs full-screen notification permission so it " +
                            "can wake the screen and display the alarm UI when the " +
                            "phone is locked or sleeping.",
                isGranted = { ctx ->
                    ctx.getSystemService(NotificationManager::class.java)
                        .canUseFullScreenIntent()
                },
                request   = { act ->
                    runCatching {
                        act.startActivity(
                            Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT)
                                .setData(Uri.parse("package:${act.packageName}"))
                        )
                    }
                },
            ))
        }

        // 3 ── Schedule exact alarms (API 31+) ─────────────────────────────────
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            add(PermissionItem(
                id        = "exact_alarm",
                title     = "Schedule exact alarms",
                rationale = "This app needs to schedule exact alarms so they fire at " +
                            "the precise time you set, even in low-power mode.",
                isGranted = { ctx ->
                    ctx.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
                },
                request   = { act ->
                    runCatching {
                        act.startActivity(
                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                .setData(Uri.parse("package:${act.packageName}"))
                        )
                    }
                },
            ))
        }

        // 4 ── Post notifications (API 33+) ────────────────────────────────────
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(PermissionItem(
                id        = "post_notifications",
                title     = "Post notifications",
                rationale = "This app needs notification permission so the alarm " +
                            "notification can appear and the alarm sound can play " +
                            "when an alarm fires.",
                isGranted = { ctx ->
                    ContextCompat.checkSelfPermission(
                        ctx, Manifest.permission.POST_NOTIFICATIONS,
                    ) == PackageManager.PERMISSION_GRANTED
                },
                request   = { act ->
                    ActivityCompat.requestPermissions(
                        act,
                        arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                        REQUEST_CODE_NOTIFICATIONS,
                    )
                },
            ))
        }

        // 5 ── Battery optimization exemption ──────────────────────────────────
        add(PermissionItem(
            id        = "battery",
            title     = "Disable battery optimization",
            rationale = "Battery optimization can delay or prevent alarms from firing " +
                        "on time. Disabling it ensures your alarms always ring exactly " +
                        "when scheduled.",
            isGranted = { ctx ->
                ctx.getSystemService(PowerManager::class.java)
                    .isIgnoringBatteryOptimizations(ctx.packageName)
            },
            request   = { act ->
                runCatching {
                    act.startActivity(
                        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                            .setData(Uri.parse("package:${act.packageName}"))
                    )
                }
            },
        ))
    }

    companion object {
        const val REQUEST_CODE_NOTIFICATIONS = 1001
    }
}
