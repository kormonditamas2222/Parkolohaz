package com.example.parkolohaz

import android.os.Bundle
import android.view.Surface
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class LeaveActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val getPlate = intent.getStringExtra("plate")
        val getArrivalTime = intent.getStringExtra("arrivalTime")
        val getDepartureTime = intent.getStringExtra("departureTime")
        val getFee = intent.getStringExtra("fee")
        val getTimeSpent = intent.getStringExtra("timeSpent")
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Payment receipt", style = MaterialTheme.typography.headlineLarge)
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Text(text = getPlate.toString(), style = MaterialTheme.typography.headlineSmall)
                            Text(text = getArrivalTime.toString())
                            Text(text = getDepartureTime.toString())
                            Text(text = getFee.toString())
                            Text(text = getTimeSpent.toString())
                            Button(
                                onClick = {
                                    finish()
                                }
                            ) {Text("OK")}
                        }
                    }
                }
            }
        }
    }
}