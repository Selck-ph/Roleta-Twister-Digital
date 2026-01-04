package com.example.roletatwister

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roletatwister.ui.theme.RoletaTwisterTheme

class PlayerNamesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val playerCount = intent.getIntExtra("PLAYER_COUNT", 2)
        enableEdgeToEdge()
        setContent {
            RoletaTwisterTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PlayerNamesScreen(
                        modifier = Modifier.padding(innerPadding),
                        playerCount = playerCount
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerNamesScreen(modifier: Modifier = Modifier, playerCount: Int) {
    val context = LocalContext.current
    val playerNames = remember { mutableStateListOf<String>().also { list ->
        repeat(playerCount) { list.add("") }
    } }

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
                    text = "QUEM VAI JOGAR?",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(24.dp))

                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(playerCount) { index ->
                        OutlinedTextField(
                            value = playerNames[index],
                            onValueChange = { playerNames[index] = it },
                            label = { Text("Jogador ${index + 1}") },
                            modifier = Modifier.padding(vertical = 8.dp),
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Yellow,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
                                focusedLabelColor = Color.Yellow,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
                                cursorColor = Color.Yellow
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        val intent = Intent(context, RoletaActivity::class.java).apply {
                            putExtra("PLAYER_COUNT", playerCount)
                            putStringArrayListExtra("PLAYER_NAMES", ArrayList(playerNames))
                        }
                        context.startActivity(intent)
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
                ) {
                    Text(
                        text = "COMEÇAR",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlayerNamesScreenPreview() {
    RoletaTwisterTheme {
        PlayerNamesScreen(playerCount = 3)
    }
}
