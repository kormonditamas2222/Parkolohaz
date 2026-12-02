package com.example.parkolohaz

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.parkolohaz.ui.theme.ParkolohazTheme
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Date
import kotlin.jvm.java
import kotlin.math.ceil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                ParkolohazScreen()
            }
        }
    }
}

@Composable
fun ParkolohazScreen() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("prefs", MODE_PRIVATE)
    val savedFee by remember {
        mutableStateOf(prefs.getInt("fee", 600))
    }
    val db = remember {
        ParkolohazDatabaseHelper(context.applicationContext)
    }
    var parkings by remember {
        mutableStateOf(db.getParkings())
    }
    var plate by remember {
        mutableStateOf("")
    }
    var pageState by remember {
        mutableStateOf("active")
    }


    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)
    ) {
        Text("Parking garage", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = plate,
            onValueChange = { plate = it },
            label = {Text("Car plate")},
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            singleLine = true
        )
        Button(
            enabled = plate.isNotBlank(),
            onClick = {
                val activeParkings = parkings.filter { it.departureTime == null }
                if (activeParkings.any { it.plate == plate }) {
                    Toast.makeText(context, "Car already in parking garage", Toast.LENGTH_SHORT).show()
                }
                else {
                    db.addParking(Parkolas(0, plate, LocalDateTime.now().hour * 60 + LocalDateTime.now().minute, null, null))
                    parkings = db.getParkings()
                    plate = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add entering car")
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = {
                    pageState = "active"
                }
            ) { Text("Active cars") }
            Button(
                onClick = {
                    pageState = "history"
                }
            ) {Text("History")}
            Button (
                onClick = {
                    pageState = "settings"
                }
            ) {Text("Settings")}
        }
        if (pageState == "active") {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val activeParkings = parkings.filter { it.departureTime == null }
                if (activeParkings.isEmpty()) {
                    item {
                        Text("No cars in parking garage")
                    }
                }
                else {
                    items(activeParkings, key = {it.id}) { parking ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp)
                            ) {
                                Text(text = parking.plate, style = MaterialTheme.typography.headlineSmall)
                                Text(text = "Arrival time: ${parking.arrivalTime / 60}:${parking.arrivalTime % 60}")
                                Button(
                                    onClick = {
                                        val departureTime = LocalDateTime.now().hour * 60 + LocalDateTime.now().minute
                                        val fee: Int = if (ceil((departureTime - parking.arrivalTime) / 60.0).toInt() * 600 == 0) {
                                            600
                                        } else {
                                            ceil((departureTime - parking.arrivalTime) / 60.0).toInt() * 600
                                        }
                                        db.updateParking(Parkolas(parking.id, parking.plate, parking.arrivalTime, departureTime, fee))
                                        parkings = db.getParkings()
                                        val intent = Intent(context, LeaveActivity::class.java)
                                        intent.putExtra("plate", parking.plate)
                                        intent.putExtra("arrivalTime", "Arrival time: ${parking.arrivalTime / 60}:${parking.arrivalTime % 60}")
                                        intent.putExtra("departureTime", "Departure time: ${departureTime / 60}:${departureTime % 60}")
                                        intent.putExtra("fee", "Fee: $fee Ft")
                                        intent.putExtra("timeSpent", "Time spent: ${departureTime - parking.arrivalTime} minutes")
                                        context.startActivity(intent)
                                    }
                                ) {
                                    Text("Leave")
                                }
                            }
                        }
                    }
                }
            }
        }
        else if (pageState == "history") {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val historyParkings = parkings.filter { it.departureTime != null }
                if (historyParkings.isEmpty()) {
                    item {
                        Text("No cars left parking garage")
                    }
                }
                else {
                    items(historyParkings, key = {it.id}) { parking ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp)
                            ) {
                                Text(text = parking.plate, style = MaterialTheme.typography.headlineSmall)
                                Text(text = "Arrival time: ${parking.arrivalTime / 60}:${parking.arrivalTime % 60}")
                                Text(text = "Departure time: ${parking.departureTime?.div(60)}:${parking.departureTime?.rem(60)}")
                                Text(text = "Fee: ${parking.fee} Ft")
                            }
                        }
                    }
                }
            }
        }
        else if (pageState == "settings") {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Parking fee")
                Text("Current fee: $savedFee Ft/h")
                OutlinedTextField(
                    value = savedFee.toString(),
                    onValueChange = {
                        if (it.isNotBlank() || it.toIntOrNull() != null || it.toInt() > 0)  {
                            prefs.edit().putInt("fee", it.toInt()).apply()
                        }
                        else {
                            Toast.makeText(context, "Invalid fee", Toast.LENGTH_SHORT).show()
                        }
                    },
                    label = {Text("New fee (Ft/h)")},
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    singleLine = true
                )
                Button(
                    onClick = {
                        pageState = "active"
                    }
                ) {
                    Text("Save")
                }
            }
        }
    }
}

