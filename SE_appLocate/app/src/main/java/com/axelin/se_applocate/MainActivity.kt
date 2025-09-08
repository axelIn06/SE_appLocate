package com.axelin.se_applocate

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.*
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var locationCallback: LocationCallback
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // ⚡ Cambia por la IP de tu AWS
    private val serverUrl = "http://18.223.126.35/update.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Layout simple con campo de texto y botón
        val input = EditText(this).apply { hint = "Escribe tu nombre o ID" }
        val btn = Button(this).apply { text = "Iniciar envío continuo" }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(input)
            addView(btn)
        }
        setContentView(layout)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        btn.setOnClickListener {
            val userId = input.text.toString().trim()
            if (userId.isEmpty()) {
                Toast.makeText(this, "Escribe tu nombre o ID", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                    1
                )
                return@setOnClickListener
            }

            val request = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                5000 // cada 5 segundos
            ).build()

            locationCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    for (loc in result.locations) {
                        sendLocation(loc, userId) // envía cada ubicación
                    }
                }
            }

            fusedLocationClient.requestLocationUpdates(request, locationCallback, mainLooper)
            Toast.makeText(this, "Envío de ubicación iniciado", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendLocation(loc: Location, userId: String) {
        val url = "$serverUrl?user=$userId&lat=${loc.latitude}&lon=${loc.longitude}"
        val client = OkHttpClient()
        val request = Request.Builder().url(url).build()

        thread {
            try {
                client.newCall(request).execute()
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Ubicación enviada: ${loc.latitude}, ${loc.longitude}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: IOException) {
                runOnUiThread {
                    Toast.makeText(this, "Error enviando", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
