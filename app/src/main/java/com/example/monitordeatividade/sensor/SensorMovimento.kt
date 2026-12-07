package com.example.monitordeatividade.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

// Leitura do acelerômetro, como na AcelerometroActivity do Conteúdo 9,
// mas fora da tela: quem usa só chama iniciar() e parar() e recebe os eixos
// na função aoLerEixos.
class SensorMovimento(
    context: Context,
    private val aoLerEixos: (x: Float, y: Float, z: Float) -> Unit
) : SensorEventListener {

    companion object {
        // Permite perguntar se o aparelho tem acelerômetro sem criar a leitura.
        fun existeAcelerometro(context: Context): Boolean {
            val sensorManager =
                context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            return sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
        }
    }

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val acelerometro: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    // Falso quando o aparelho não tem acelerômetro.
    fun disponivel(): Boolean {
        return acelerometro != null
    }

    fun iniciar() {
        sensorManager.registerListener(
            this,
            acelerometro,
            SensorManager.SENSOR_DELAY_UI
        )
    }

    fun parar() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            aoLerEixos(x, y, z)
        }
    }

    override fun onAccuracyChanged(p0: Sensor?, p1: Int) {

    }
}
