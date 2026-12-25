package com.josy.study

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Lesson(val subject: String, val title: String, val summary: String, val body: String)

private val lessons = listOf(
    Lesson("History", "Introduction to History", "Meaning, sources and importance of history", "History is the study of the human past. It uses evidence to understand people, events and changes over time.\n\nSources of history include written records, oral traditions, artifacts, monuments, coins and photographs.\n\nHistory helps us understand identity, explain change, learn from past experiences and develop critical thinking."),
    Lesson("History", "The Study of the Past", "Historical sources and evidence", "Historians collect, compare and interpret evidence. Primary sources come directly from the period being studied, while secondary sources explain or analyze the past using other evidence.\n\nA careful historian checks the origin, purpose, context and reliability of each source."),
    Lesson("Geography", "The Earth and Its Shape", "Earth as a planet", "Earth is approximately spherical, slightly flattened at the poles and wider around the equator. The equator divides Earth into the Northern and Southern Hemispheres.\n\nLatitude measures distance north or south of the equator. Longitude measures distance east or west of the Prime Meridian."),
    Lesson("Geography", "Maps and Map Reading", "Direction, scale and symbols", "A map is a representation of all or part of Earth's surface. Important map elements include title, scale, direction, legend and grid.\n\nScale shows the relationship between distance on a map and actual ground distance. Symbols represent real features such as roads, rivers and settlements."),
    Lesson("Citizenship", "Democracy", "Meaning and basic principles", "Democracy is a system of government in which people participate in decision-making directly or through elected representatives.\n\nImportant principles include popular sovereignty, political equality, rule of law, accountability, participation and respect for human rights."),
    Lesson("Citizenship", "Rights and Responsibilities", "Being a responsible citizen", "Human rights belong to every person. Examples include the right to life, education, equality and freedom of expression, subject to lawful limits.\n\nCitizens also have responsibilities: respecting the rights of others, obeying the law, protecting public property and participating constructively in society.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JosyStudyApp() }
    }
}

@Composable
fun JosyStudyApp() {
    var dark by remember { mutableStateOf(false) }
    var selectedSubject by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }
    var opened by remember { mutableStateOf<Lesson?>(null) }
    val navy = Color(0xFF101B35)
    val blue = Color(0xFF3978F6)
    val scheme = if (dark) darkColorScheme(primary = Color(0xFF83A9FF), background = Color(0xFF0B1220), surface = Color(0xFF172238)) else lightColorScheme(primary = blue, background = Color(0xFFF4F7FC), surface = Color.White)

    MaterialTheme(colorScheme = scheme) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (opened != null) {
                Column(Modifier.fillMaxSize().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { opened = null }) { Icon(Icons.Default.ArrowBack, "Back") }
                        Text(opened!!.subject, color = blue, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(opened!!.title, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(16.dp))
                    Text(opened!!.body, fontSize = 17.sp, lineHeight = 27.sp)
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxWidth().background(navy).padding(horizontal = 20.dp, vertical = 22.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("𝖏𝖔𝖘𝖞 𝖘𝖙𝖚𝖉𝖞", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                                Text("GRADE 9 • LEARN EVERY DAY", color = Color(0xFFB9CCF5), fontSize = 11.sp, letterSpacing = 1.4.sp)
                            }
                            IconButton(onClick = { dark = !dark }) {
                                Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, "Toggle theme", tint = Color.White)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        OutlinedTextField(
                            value = query, onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search lessons...") },
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF83A9FF), unfocusedBorderColor = Color(0xFF60749A),
                                focusedLeadingIconColor = Color.White, unfocusedLeadingIconColor = Color.White,
                                focusedPlaceholderColor = Color(0xFFB9CCF5), unfocusedPlaceholderColor = Color(0xFFB9CCF5)
                            )
                        )
                    }
                    Text("Study subjects", Modifier.padding(start = 20.dp, top = 20.dp, bottom = 10.dp), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "History", "Geography", "Citizenship").forEach { subject ->
                            FilterChip(selected = selectedSubject == subject, onClick = { selectedSubject = subject }, label = { Text(subject, fontSize = 11.sp) })
                        }
                    }
                    val filtered = lessons.filter {
                        (selectedSubject == "All" || it.subject == selectedSubject) &&
                        (query.isBlank() || it.title.contains(query, true) || it.summary.contains(query, true) || it.subject.contains(query, true))
                    }
                    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), contentPadding = PaddingValues(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1C3970)), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(18.dp)) {
                                    Text("YOUR LEARNING JOURNEY", color = Color(0xFFBBD0FF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Text("Small steps. Big results.", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                    Text("Choose a subject and start learning.", color = Color(0xFFE1E9FF), fontSize = 13.sp)
                                }
                            }
                        }
                        items(filtered) { lesson ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { opened = lesson },
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(44.dp).background(Color(0xFFE8EFFF), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                                        Icon(
                                            when (lesson.subject) {
                                                "History" -> Icons.Default.History
                                                "Geography" -> Icons.Default.Public
                                                else -> Icons.Default.Gavel
                                            }, null, tint = blue
                                        )
                                    }
                                    Spacer(Modifier.width(13.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(lesson.subject.uppercase(), color = blue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text(lesson.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(lesson.summary, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                    }
                                    Icon(Icons.Default.ChevronRight, null)
                                }
                            }
                        }
                        if (filtered.isEmpty()) item { Text("No lessons found.", Modifier.padding(20.dp)) }
                        item {
                            Text("Offline-ready sample lessons • More textbook content and PDF library can be added.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }
        }
    }
}
