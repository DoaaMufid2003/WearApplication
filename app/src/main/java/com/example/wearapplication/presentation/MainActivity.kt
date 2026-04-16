package com.example.wearapplication.presentation


import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Text
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var heartSensor: Sensor? = null
    private var stepSensor: Sensor? = null

    private var heartRateState = mutableStateOf(0)
    private var stepsState = mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        heartSensor = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE)
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        setContent {
            WearApp(
                heartRate = heartRateState.value,
                steps = stepsState.value
            )
        }
    }

    override fun onResume() {
        super.onResume()

        heartSensor?.also {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        stepSensor?.also {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        when (event?.sensor?.type) {
            Sensor.TYPE_HEART_RATE -> {
                val value = event.values[0].toInt()
                heartRateState.value = value
                HealthData.heartRate = value
            }

            Sensor.TYPE_STEP_COUNTER -> {
                val value = event.values[0].toInt()
                stepsState.value = value
                HealthData.steps = value
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }
}

@androidx.compose.runtime.Composable
fun WearApp(heartRate: Int, steps: Int) {
    val navController = rememberSwipeDismissableNavController()

    SwipeDismissableNavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onNext = { navController.navigate("details") }
            )
        }

        composable("details") {
            DetailsScreen(
                heartRate = heartRate,
                steps = steps,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@androidx.compose.runtime.Composable
fun HomeScreen(onNext: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = onNext) {
            Text("Open Health Data")
        }
    }
}

@androidx.compose.runtime.Composable
fun DetailsScreen(
    heartRate: Int,
    steps: Int,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Heart Rate: $heartRate bpm")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Steps: $steps")
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onBack) {
            Text("Back")
        }
    }
}