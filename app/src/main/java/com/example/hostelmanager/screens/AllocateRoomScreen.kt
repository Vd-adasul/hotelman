package com.example.hostelmanager.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.hostelmanager.data.HostelRoom
import com.example.hostelmanager.viewmodel.HostelViewModel

/**
 * Requirement d.ii: AllocateRoomScreen.
 * Provides validated OutlinedTextFields (Room No., Resident Name, Monthly Rent),
 * a RadioButton group with Modifier.selectable for Room Type (Single/Double/Dorm),
 * and Reset / Allocate Room actions with Toast confirmation & form reset.
 */
@Composable
fun AllocateRoomScreen(viewModel: HostelViewModel) {
    // Form state preserved across configuration changes via rememberSaveable
    var roomNumber by rememberSaveable { mutableStateOf("") }
    var residentName by rememberSaveable { mutableStateOf("") }
    var monthlyRent by rememberSaveable { mutableStateOf("") }
    var roomType by rememberSaveable { mutableStateOf("Single") }
    var attemptedSubmit by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Validation rules: Room No. non-empty, Resident Name >= 3 chars, Monthly Rent > 0
    val rentValue = monthlyRent.toDoubleOrNull()
    val roomNumberError = attemptedSubmit && roomNumber.isBlank()
    val residentNameError = attemptedSubmit && residentName.trim().length < 3
    val rentError = attemptedSubmit && (rentValue == null || rentValue <= 0.0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Allocate a Room", style = MaterialTheme.typography.headlineSmall)

        // Input 1: Room Number (must be non-empty)
        OutlinedTextField(
            value = roomNumber,
            onValueChange = { roomNumber = it },
            label = { Text("Room number") },
            singleLine = true,
            isError = roomNumberError,
            supportingText = {
                if (roomNumberError) Text("Room number is required")
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Input 2: Resident Name (must be at least 3 characters)
        OutlinedTextField(
            value = residentName,
            onValueChange = { residentName = it },
            label = { Text("Resident name") },
            singleLine = true,
            isError = residentNameError,
            supportingText = {
                if (residentNameError) Text("Enter at least 3 characters")
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Input 3: Monthly Rent (numeric keyboard; must be a valid number > 0)
        OutlinedTextField(
            value = monthlyRent,
            onValueChange = { monthlyRent = it },
            label = { Text("Monthly rent") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = rentError,
            supportingText = {
                if (rentError) Text("Enter a number greater than zero")
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Input 4: RadioButton group using Modifier.selectableGroup & Modifier.selectable
        Text("Room type", style = MaterialTheme.typography.titleMedium)
        Column(Modifier.selectableGroup()) {
            listOf("Single", "Double", "Dorm").forEach { type ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = roomType == type,
                            onClick = { roomType = type },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = roomType == type,
                        onClick = null // Click handled by parent Row's Modifier.selectable
                    )
                    Text(type, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }

        // Action Buttons: Reset form & Allocate Room (validates, saves to Room DB, shows Toast, resets)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    roomNumber = ""
                    residentName = ""
                    monthlyRent = ""
                    roomType = "Single"
                    attemptedSubmit = false
                }
            ) {
                Text("Reset")
            }

            Button(
                onClick = {
                    attemptedSubmit = true

                    if (
                        roomNumber.isNotBlank() &&
                        residentName.trim().length >= 3 &&
                        rentValue != null &&
                        rentValue > 0.0
                    ) {
                        // Persist the new room record into SQLite via HostelViewModel
                        viewModel.addRoom(
                            HostelRoom(
                                roomNumber = roomNumber.trim(),
                                residentName = residentName.trim(),
                                monthlyRent = rentValue,
                                roomType = roomType,
                                isOccupied = true
                            )
                        )

                        Toast.makeText(context, "Room allocated", Toast.LENGTH_SHORT).show()

                        // Reset all fields after successful allocation
                        roomNumber = ""
                        residentName = ""
                        monthlyRent = ""
                        roomType = "Single"
                        attemptedSubmit = false
                    }
                }
            ) {
                Text("Allocate Room")
            }
        }
    }
}
