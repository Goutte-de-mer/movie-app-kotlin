package com.hb.watchlist.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.hb.watchlist.data.db.entities.ListeEntity

private val primaryColor = Color(0xFFA057FB)

/**
 * Bottom sheet pour ajouter le film courant à une ou plusieurs listes.
 * Reçoit filmId (id local), listes et listesContenant du ViewModel.
 * Checkbox = présent dans la liste ; cocher/décocher applique immédiatement.
 * Indicateur "Dans X liste(s)" en haut ; formulaire de création en bas (ou affiché si aucune liste).
 */
@Composable
fun AddToListeBottomSheet(
    filmId: Int,
    listes: List<ListeEntity>,
    listesContenant: List<Int>,
    onToggleListe: (listeId: Int) -> Unit,
    onCreateListe: (nom: String, description: String) -> Unit,
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()
    var showCreateForm by remember(listes.size) { mutableStateOf(listes.isEmpty()) }
    var nom by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var nomError by remember { mutableStateOf<String?>(null) }

    val nbListes = listesContenant.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Ajouter à une liste",
            color = Color.Black,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Text(
            text = "Dans $nbListes liste(s)",
            color = primaryColor,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (listes.isNotEmpty()) {
            listes.forEach { liste ->
                val isChecked = listesContenant.contains(liste.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = {
                            onToggleListe(liste.id)
                        }
                    )
                    Text(
                        text = liste.nom,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (!showCreateForm) {
                TextButton(onClick = { showCreateForm = true }) {
                    Text("Créer une nouvelle liste", color = primaryColor)
                }
            }
        }

        if (showCreateForm) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = nom,
                onValueChange = { nom = it; nomError = null },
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
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    val n = nom.trim()
                    if (n.isBlank()) {
                        nomError = "Le nom est obligatoire"
                        return@Button
                    }
                    nomError = null
                    onCreateListe(n, description.trim())
                    nom = ""
                    description = ""
                    showCreateForm = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Créer et ajouter")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
