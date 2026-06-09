package com.example.parkeasy.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlotSelectionFlow(
    spotName: String,
    spotPrice: Double,
    totalSlots: Int,
    occupiedSlots: Set<Int>,
    onBack: () -> Unit,
    onConfirm: (List<String>, String, String, String) -> Unit,
    onTimeChange: (String, String, String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val parkPrimary = if (isDark) Color(0xFF38BDF8) else Color(0xFF2D7BFF)
    val parkAvailable = if (isDark) Color(0xFF1E293B) else Color(0xFFFFFFFF)
    val parkOccupied = if (isDark) Color(0xFF475569) else Color(0xFF94A3B8)
    val parkSelected = parkPrimary
    val parkSurface = if (isDark) Color(0xFF1E293B) else Color(0xFFFFFFFF)
    val parkOnSurface = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val parkOutline = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)

    val context = LocalContext.current
    var selectedSlots by remember { mutableStateOf(setOf<Int>()) }
    
    var bookingDate by remember { mutableStateOf("") }
    var bookingTime by remember { mutableStateOf("") }
    var bookingDuration by remember { mutableStateOf("1") }

    val calendar = Calendar.getInstance()

    // Trigger onTimeChange initially and on changes
    LaunchedEffect(bookingDate, bookingTime, bookingDuration) {
        onTimeChange(bookingDate, bookingTime, bookingDuration)
    }

    // IMPORTANT: Clear selected slots if they become occupied due to time change
    LaunchedEffect(occupiedSlots) {
        selectedSlots = selectedSlots.filter { it !in occupiedSlots }.toSet()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(spotName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = parkOnSurface) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = parkOnSurface)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = parkSurface)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = parkSurface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                if (selectedSlots.isEmpty()) "Select Slots" else "${selectedSlots.size} Slot(s) Selected",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = parkOnSurface
                            )
                            if (selectedSlots.isNotEmpty()) {
                                Text(
                                    selectedSlots.sorted().joinToString(", ") { "S${it + 1}" },
                                    fontSize = 12.sp,
                                    color = if (isDark) Color(0xFF94A3B8) else Color.Gray
                                )
                            }
                        }
                        
                        val total = selectedSlots.size * spotPrice * (bookingDuration.toIntOrNull() ?: 1)
                        Text("₹${total.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = parkPrimary)
                    }
                    
                    Spacer(Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            if (selectedSlots.isEmpty()) {
                                android.widget.Toast.makeText(context, "Select at least one slot", android.widget.Toast.LENGTH_SHORT).show()
                            } else if (bookingDate.isEmpty() || bookingTime.isEmpty()) {
                                android.widget.Toast.makeText(context, "Select date and time", android.widget.Toast.LENGTH_SHORT).show()
                            } else {
                                onConfirm(
                                    selectedSlots.map { "S${it + 1}" },
                                    bookingDate,
                                    bookingTime,
                                    bookingDuration
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B8E5F))
                    ) {
                        Text("Confirm Booking", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(if (isDark) Color(0xFF0F172A) else Color.White)
        ) {
            // Legend
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(parkAvailable, "Available", isDark)
                Spacer(Modifier.width(20.dp))
                LegendItem(parkSelected, "Selected", isDark)
                Spacer(Modifier.width(20.dp))
                LegendItem(parkOccupied, "Occupied", isDark)
            }

            // Booking Inputs (Date, Time, Duration)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        DatePickerDialog(context, { _, y, m, d ->
                            bookingDate = "$d-${m + 1}-$y"
                        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = parkOnSurface),
                    border = BorderStroke(1.dp, parkOutline)
                ) {
                    Text(if (bookingDate.isEmpty()) "Date" else bookingDate, fontSize = 12.sp)
                }
                
                OutlinedButton(
                    onClick = {
                        TimePickerDialog(context, { _, h, min ->
                            val ampm = if (h < 12) "AM" else "PM"
                            val hh = if (h > 12) h - 12 else if (h == 0) 12 else h
                            bookingTime = String.format("%02d:%02d %s", hh, min, ampm)
                        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = parkOnSurface),
                    border = BorderStroke(1.dp, parkOutline)
                ) {
                    Text(if (bookingTime.isEmpty()) "Time" else bookingTime, fontSize = 12.sp)
                }

                TextField(
                    value = bookingDuration,
                    onValueChange = { if (it.all { char -> char.isDigit() }) bookingDuration = it },
                    modifier = Modifier.weight(0.7f).height(50.dp),
                    placeholder = { Text("Hrs", color = if (isDark) Color(0xFF64748B) else Color.Gray) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = parkOnSurface,
                        unfocusedTextColor = parkOnSurface,
                        cursorColor = parkPrimary,
                        focusedIndicatorColor = parkPrimary
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
            }

            Spacer(Modifier.height(16.dp))

            // Parking Map Layout
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Entry Indicator (Top)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ENTRY", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Color(0xFF22C55E))
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(16.dp).rotate(270f))
                }

                Spacer(Modifier.height(8.dp))

                // Parking Blocks with Road
                val columns = 4
                val rowsCount = (totalSlots + columns - 1) / columns
                
                for (r in 0 until rowsCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Block (2 slots)
                        Row(modifier = Modifier.weight(1f)) {
                            for (c in 0 until 2) {
                                val index = r * columns + c
                                if (index < totalSlots) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        SlotCardItem(index, occupiedSlots, selectedSlots) {
                                            selectedSlots = if (it in selectedSlots) selectedSlots - it else selectedSlots + it
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        // Inner Road
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Road markings (dashed line)
                            Canvas(modifier = Modifier.height(60.dp).width(2.dp)) {
                                val dashPath = 15f
                                val gapPath = 15f
                                var y = 0f
                                while (y < size.height) {
                                    drawLine(
                                        color = if (isDark) Color(0xFF475569) else Color(0xFFCBD5E1),
                                        start = androidx.compose.ui.geometry.Offset(x = size.width / 2, y = y),
                                        end = androidx.compose.ui.geometry.Offset(x = size.width / 2, y = y + dashPath),
                                        strokeWidth = 3f
                                    )
                                    y += dashPath + gapPath
                                }
                            }
                        }

                        // Right Block (2 slots)
                        Row(modifier = Modifier.weight(1f)) {
                            for (c in 2 until 4) {
                                val index = r * columns + c
                                if (index < totalSlots) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        SlotCardItem(index, occupiedSlots, selectedSlots) {
                                            selectedSlots = if (it in selectedSlots) selectedSlots - it else selectedSlots + it
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Exit Indicator (Bottom)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("EXIT", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Color(0xFFEF4444))
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp).rotate(270f))
                }
                
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun SlotCardItem(
    index: Int,
    occupiedSlots: Set<Int>,
    selectedSlots: Set<Int>,
    onToggle: (Int) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val parkAvailable = if (isDark) Color(0xFF1E293B) else Color(0xFFFFFFFF)
    val parkOccupied = if (isDark) Color(0xFF475569) else Color(0xFF94A3B8)
    val parkSelected = if (isDark) Color(0xFF38BDF8) else Color(0xFF2D7BFF)
    val parkOnSurface = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    
    val isOccupied = occupiedSlots.contains(index)
    val isSelected = selectedSlots.contains(index)

    SlotCard(
        number = "S${index + 1}",
        isOccupied = isOccupied,
        isSelected = isSelected,
        parkAvailable = parkAvailable,
        parkSelected = parkSelected,
        parkOccupied = parkOccupied,
        parkOnSurface = parkOnSurface,
        onClick = { onToggle(index) }
    )
}

@Composable
fun LegendItem(color: Color, label: String, isDark: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(14.dp),
            shape = RoundedCornerShape(4.dp),
            color = color,
            border = BorderStroke(1.dp, if (isDark) Color(0xFF334155) else Color.LightGray)
        ) {}
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 12.sp, color = if (isDark) Color(0xFF94A3B8) else Color.Gray)
    }
}

@Composable
fun SlotCard(
    number: String,
    isOccupied: Boolean,
    isSelected: Boolean,
    parkAvailable: Color,
    parkSelected: Color,
    parkOccupied: Color,
    parkOnSurface: Color,
    onClick: () -> Unit
) {
    val bgColor = when {
        isOccupied -> parkOccupied
        isSelected -> parkSelected
        else -> parkAvailable
    }
    val textColor = if (isSelected) Color.White else if (isOccupied) Color.LightGray else parkOnSurface

    Surface(
        modifier = Modifier
            .padding(4.dp)
            .aspectRatio(1f) // Ensure square shape
            .clickable(enabled = !isOccupied) { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = if (!isSelected && !isOccupied) BorderStroke(1.dp, if (parkOnSurface == Color.White) Color(0xFF334155) else Color(0xFFF1F5F9)) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = number,
                color = textColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
