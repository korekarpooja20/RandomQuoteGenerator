package com.example.randomquotegenerator

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { QuoteApp() }
    }
}

data class Quote(val text: String, val author: String, val category: String)

val quotes = listOf(
    Quote("The best way to predict the future is to create it.", "Peter Drucker", "Motivation"),
    Quote("Success is not final, failure is not fatal.", "Winston Churchill", "Motivation"),
    Quote("Believe you can and you are halfway there.", "Theodore Roosevelt", "Motivation"),
    Quote("Happiness depends upon ourselves.", "Aristotle", "Life"),
    Quote("Life is really simple, but we insist on making it complicated.", "Confucius", "Life"),
    Quote("In the middle of difficulty lies opportunity.", "Albert Einstein", "Life"),
    Quote("Imagination is more important than knowledge.", "Albert Einstein", "Wisdom"),
    Quote("The only true wisdom is in knowing you know nothing.", "Socrates", "Wisdom"),
    Quote("Turn your wounds into wisdom.", "Oprah Winfrey", "Wisdom")
)

@Composable
fun MyButton(text: String, bg: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(vertical = 14.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicText(text, style = TextStyle(color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center))
    }
}

@Composable
fun QuoteApp() {
    val context = LocalContext.current
    var category by remember { mutableStateOf("All") }
    var quote by remember { mutableStateOf(quotes[0]) }
    var favorites by remember { mutableStateOf(listOf<Quote>()) }
    var showFavorites by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF1A1A2E))
            .verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(30.dp))
        BasicText("Quote Generator", style = TextStyle(color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold))
        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Motivation", "Life", "Wisdom").forEach { cat ->
                MyButton(cat, if (category == cat) Color(0xFFE94560) else Color(0xFF16213E)) {
                    category = cat
                    showFavorites = false
                }
            }
        }

        Spacer(Modifier.height(30.dp))

        if (showFavorites) {
            BasicText("My Favorites", style = TextStyle(color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(16.dp))
            if (favorites.isEmpty()) {
                BasicText("No favorites yet", style = TextStyle(color = Color.Gray, fontSize = 16.sp))
            } else {
                favorites.forEach { fav ->
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF16213E)).padding(16.dp)
                    ) {
                        BasicText(fav.text, style = TextStyle(color = Color.White, fontSize = 16.sp, fontStyle = FontStyle.Italic))
                        Spacer(Modifier.height(6.dp))
                        BasicText("- " + fav.author, style = TextStyle(color = Color(0xFFE94560), fontSize = 14.sp))
                    }
                }
            }
        } else {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF16213E)).padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BasicText(quote.category.uppercase(), style = TextStyle(color = Color(0xFFE94560), fontSize = 13.sp, fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(16.dp))
                BasicText(quote.text, style = TextStyle(color = Color.White, fontSize = 22.sp, fontStyle = FontStyle.Italic, textAlign = TextAlign.Center))
                Spacer(Modifier.height(16.dp))
                BasicText("- " + quote.author, style = TextStyle(color = Color.LightGray, fontSize = 16.sp))
            }

            Spacer(Modifier.height(24.dp))

            MyButton("Next Quote", Color(0xFFE94560), Modifier.fillMaxWidth()) {
                val list = if (category == "All") quotes else quotes.filter { it.category == category }
                quote = list.random()
            }

            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MyButton("Favorite", Color(0xFF0F3460), Modifier.weight(1f)) {
                    if (!favorites.contains(quote)) favorites = favorites + quote
                }
                MyButton("Share", Color(0xFF0F3460), Modifier.weight(1f)) {
                    val intent = Intent(Intent.ACTION_SEND)
                    intent.type = "text/plain"
                    intent.putExtra(Intent.EXTRA_TEXT, quote.text + " - " + quote.author)
                    context.startActivity(Intent.createChooser(intent, "Share Quote"))
                }
            }
        }

        Spacer(Modifier.height(30.dp))

        MyButton(
            if (showFavorites) "Back to Quotes" else "View Favorites (" + favorites.size + ")",
            Color(0xFF16213E), Modifier.fillMaxWidth()
        ) { showFavorites = !showFavorites }
    }
}