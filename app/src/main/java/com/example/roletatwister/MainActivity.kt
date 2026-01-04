package com.example.roletatwister

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roletatwister.ui.theme.RoletaTwisterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoletaTwisterTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TwisterStartScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun TwisterStartScreen(modifier: Modifier = Modifier) {
    var selectedPlayers by remember { mutableStateOf<Int?>(null) }
    val context = LocalContext.current

    val backgroundBrush = Brush.verticalGradient(colors = listOf(Color(0xFF4C3A8E), Color(0xFF2C1A4C)))

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(28.dp))
                    .padding(horizontal = 24.dp, vertical = 48.dp)
            ) {
                Text(
                    text = "TWISTER",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "EDIÇÃO DIGITAL",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(48.dp))
                Text(
                    text = "QUANTOS JOGADORES?",
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PlayerButton(count = 2, isSelected = selectedPlayers == 2) { selectedPlayers = 2 }
                    PlayerButton(count = 3, isSelected = selectedPlayers == 3) { selectedPlayers = 3 }
                    PlayerButton(count = 4, isSelected = selectedPlayers == 4) { selectedPlayers = 4 }
                }
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        selectedPlayers?.let {
                            val intent = Intent(context, PlayerNamesActivity::class.java).apply {
                                putExtra("PLAYER_COUNT", it)
                            }
                            context.startActivity(intent)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFE94057), Color(0xFFF27121))
                            )
                        ),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(16.dp),
                    enabled = selectedPlayers != null
                ) {
                    Text(
                        text = "COMEÇAR JOGO",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Text(
                text = "DESENVOLVEDOR",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
            Text(
                text = "Paulo Henrique • (48) 99806-8954",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun PlayerButton(count: Int, isSelected: Boolean, onClick: () -> Unit) {
    val buttonColor = if (isSelected) Color.Yellow else Color.White.copy(alpha = 0.15f)
    val textColor = if (isSelected) Color.Black else Color.White

    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = textColor
        ),
        modifier = Modifier.size(70.dp)
    ) {
        Text(text = count.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true)
@Composable
fun TwisterStartScreenPreview() {
    RoletaTwisterTheme {
        TwisterStartScreen()
    }
}
