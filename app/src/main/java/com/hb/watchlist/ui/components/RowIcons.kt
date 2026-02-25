package com.hb.watchlist.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hb.watchlist.R
import com.hb.watchlist.data.CatIcon


@Composable
fun RowIcons() {
    val icons = listOf<CatIcon>(
        CatIcon(R.drawable.face_laugh_beam_solid_full, "Comédie"),
        CatIcon(R.drawable.gun_solid_full, "Action"),
        CatIcon(R.drawable.heart_solid_full, "Romance"),
        CatIcon(R.drawable.rocket_solid_full, "SF")

    )
    Row(
        horizontalArrangement = Arrangement.SpaceAround,
        modifier = Modifier.fillMaxWidth()
    ) {
        icons.forEach { item ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF4EBFF))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = item.icon),
                        contentDescription = item.name,
                        tint = Color(0xFF3992F8)
                    )
                }
                Text(item.name, color = Color(0xFF3992F8))

            }
        }
    }
}