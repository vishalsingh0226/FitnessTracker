package com.example.fitnesstracker

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    private var sensorManager: SensorManager? = null
    private var stepSensor: Sensor? = null
    private var stepListener: SensorEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FitnessTrackerApp()
        }

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    }

    override fun onResume() {
        super.onResume()
        if (stepSensor != null) {
            stepListener = object : SensorEventListener {
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

                override fun onSensorChanged(event: SensorEvent?) {
                    event?.let {
                        val steps = event.values[0].toInt()
                        StepCountHolder.steps = steps
                    }
                }
            }
            sensorManager?.registerListener(stepListener, stepSensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        if (stepListener != null) {
            sensorManager?.unregisterListener(stepListener)
        }
    }
}

object StepCountHolder {
    var steps by mutableStateOf(0)
}

@Composable
fun FitnessTrackerApp() {
    val steps = StepCountHolder.steps
    val dailyGoal = 10000

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Steps: $steps", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(20.dp))
            LinearProgressIndicator(
                progress = (steps % dailyGoal) / dailyGoal.toFloat(),
                modifier = Modifier.fillMaxWidth().height(10.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = "Goal: $dailyGoal steps")
        }
    }
}
