package com.griffith.mydiary.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale



/**
 * Remembers and returns today's step count.
 *
 * `TYPE_STEP_COUNTER` reports the cumulative steps since the last reboot, not
 * today's steps, so we keep a baseline and return `current - baseline`
 * (never below 0). The baseline is reset on the first reading, at midnight,
 * and after a reboot; it is stored in `SharedPreferences` together with its
 * date so a day rollover can be detected.
 */
@Composable
fun rememberTodayStepCount(): Int {
    val context = LocalContext.current
    var steps by remember { mutableIntStateOf(0) }

    DisposableEffect(context) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        var baseline = prefs.getLong(KEY_BASELINE, -1L)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val current = event.values[0].toLong()
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val storedDate = prefs.getString(KEY_BASELINE_DATE, "")
                if (baseline < 0L || storedDate != today || current < baseline) {
                    baseline = current
                    prefs.edit {
                        putLong(KEY_BASELINE, baseline)
                        putString(KEY_BASELINE_DATE, today)
                    }

                }
                steps = (current - baseline).coerceAtLeast(0L).toInt()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (sensor != null) {
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)

        }

        onDispose { manager.unregisterListener(listener)
        }

    }

    return steps
}
fun loadStepGoal(context: Context): Int {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getInt(KEY_GOAL, DEFAULT_GOAL)
}

fun saveStepGoal(context: Context, goal: Int) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit {
        putInt(KEY_GOAL, goal)
    }

}


private const val PREFS_NAME = "my_diary_steps"
private const val KEY_BASELINE = "baseline"
private const val KEY_GOAL = "goal"
private const val DEFAULT_GOAL = 10000
private const val KEY_BASELINE_DATE = "baseline_date"