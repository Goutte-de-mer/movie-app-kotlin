package com.hb.watchlist.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Écran "Collections" (onglet barre du bas).
 * Pour l'instant placeholder ; à compléter (liste des listes utilisateur).
 */
@Composable
fun CollectionsScreen() {
    Box(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Collections",
            color = Color(0xFFA057FB),
            fontSize = 20.sp
        )
    }
}
