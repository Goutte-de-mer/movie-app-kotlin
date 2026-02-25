package com.hb.watchlist.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Bottom sheet pour créer ou renommer une liste.
 * État local ; au submit appelle onSubmit(nom, description). Validation côté appelant.
 */
@Composable
fun ListeFormBottomSheet(
    isEditMode: Boolean,
    initialNom: String = "",
    initialDescription: String = "",
    nomError: String? = null,
    onSubmit: (nom: String, description: String) -> Unit
) {
    var nom by remember(initialNom) { mutableStateOf(initialNom) }
    var description by remember(initialDescription) { mutableStateOf(initialDescription) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = if (isEditMode) "Modifier la liste" else "Nouvelle liste",
            color = Color.Black,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = nom,
            onValueChange = { nom = it },
            label = { Text("Nom") },
            isError = nomError != null,
            supportingText = nomError?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description (optionnel)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { onSubmit(nom.trim(), description.trim()) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isEditMode) "Enregistrer" else "Créer")
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
