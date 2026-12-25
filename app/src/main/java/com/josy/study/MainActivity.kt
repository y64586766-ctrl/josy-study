package com.josy.study

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class Lesson(
    val id: String,
    val subject: String,
    val unit: String,
    val title: String,
    val summary: String,
    val points: List<String>,
    val questions: List<String>
)

private val lessons = listOf(
    Lesson("h1", "History", "Unit 1", "The Discipline of History and Human Evolution",
        "History is the systematic study of the human past. It helps us understand how societies changed and how earlier events shaped the present.",
        listOf("Prehistory refers to periods before written records.", "Primary sources come directly from the period studied; secondary sources interpret evidence later.", "Historians compare sources, check context and distinguish evidence from opinion.", "Archaeology, fossils and material remains help us study early humans and the Stone Age."),
        listOf("Give two examples of primary historical sources.", "Why should historians compare more than one source?")),
    Lesson("h2", "History", "Unit 2", "Ancient World Civilizations up to c. 500 AD",
        "Ancient civilizations developed in Africa, Asia, Europe and the Americas. Farming, rivers, trade, government, belief systems and writing supported their growth.",
        listOf("Egypt and Nubia developed along the Nile.", "Mesopotamia, Persia, India and China developed influential political and cultural traditions.", "The Maya, Inca and Aztec built complex societies in the Americas.", "Greek and Roman ideas influenced later law, politics and culture; Christianity spread beyond its place of origin."),
        listOf("Name two ancient civilizations of Africa.", "How did rivers support early civilizations?")),
    Lesson("h3", "History", "Unit 3", "Peoples and States in Ethiopia and the Horn to the end of the 13th Century",
        "Ethiopia and the Horn have long been home to diverse peoples, languages and religions. Trade, settlement and political change shaped the region's early states.",
        listOf("The region includes Afro-Asiatic and Nilo-Saharan language super-families.", "Pre-Aksumite states were connected to their geographical setting and trade.", "Aksum developed coinage, inscriptions, long-distance trade and strong institutions.", "The Zagwe dynasty is especially remembered for the rock-hewn churches of Lalibela; the Sultanate of Shewa was another important state."),
        listOf("Mention two achievements of the Aksumite Kingdom.", "Why were trade routes important to early states?")),
    Lesson("h4", "History", "Unit 4", "The Middle Ages and Early Modern World, c. 500 to 1750s",
        "The medieval and early modern periods experienced major political, religious, economic and intellectual changes in different regions of the world.",
        listOf("Feudal relationships shaped landholding and social obligations in parts of medieval Europe.", "The Byzantine Empire preserved and developed important Roman and Greek traditions.", "Islam expanded through religious, political and commercial networks.", "The Renaissance, Reformation, exploration and industrial change helped transform the early modern world."),
        listOf("What is meant by feudalism?", "Give one example of a major change in the early modern world.")),
    Lesson("h5", "History", "Unit 5", "Peoples and States of Africa to 1500",
        "Africa had diverse peoples, languages and political systems. States and empires grew through agriculture, trade, migration, cultural exchange and control of resources.",
        listOf("African languages belong to several broad language families.", "North, West, Central, Eastern and Southern Africa developed varied political communities.", "Trans-Saharan trade connected communities across the Sahara.", "Trade, religious exchange and migration linked African societies with one another and with other regions."),
        listOf("Name two broad language families found in Africa.", "How did trans-Saharan trade connect different communities?")),
    Lesson("h6", "History", "Unit 6", "Africa and the Outside World, 1500–1880s",
        "From the 16th to the 19th century, Africa's relationships with outside powers changed through trade, exploration, missionary activity, settlement and the expansion of slavery.",
        listOf("Contacts with outside regions involved trade and cultural exchange.", "The transatlantic slave trade had devastating effects on African communities.", "The growth of so-called legitimate trade changed some export patterns but did not end unequal relationships.", "European exploration and missionary activities increased during this period."),
        listOf("Mention two forms of contact between Africa and outside regions.", "What were some effects of the slave trade on African societies?")),
    Lesson("h7", "History", "Unit 7", "States, Principalities and Interactions in Ethiopia, 13th to Mid-16th Century",
        "The period included the Solomonic Christian Kingdom, Muslim principalities, relations with the Sultanate of Adal, southern and central states and major population movements.",
        listOf("The Christian Kingdom and Muslim principalities interacted through trade, diplomacy and conflict.", "The relationship between the Christian Kingdom and Adal changed over time.", "Population movement and integration reshaped settlement and political relationships.", "The Gadaa system and other local institutions organized social and political life."),
        listOf("Name two types of political communities in Ethiopia during this period.", "What role could traditional institutions play in society?")),
    Lesson("h8", "History", "Unit 8", "Political, Social and Economic Processes in Ethiopia, Mid-16th to Mid-19th Century",
        "Ethiopia experienced recovery, regional political change and the growth of different local states. The period also included the Gondarine era and the Zemene Mesafint.",
        listOf("Different communities developed local political and economic institutions.", "Gondar became an important political and cultural center during the Gondarine period.", "During the Zemene Mesafint, regional rulers competed for political power.", "Local histories show the diversity of political organization in Ethiopia."),
        listOf("What does Zemene Mesafint refer to?", "Name one reason local states developed different institutions.")),
    Lesson("h9", "History", "Unit 9", "The Age of Revolutions, 1750s–1815",
        "The Age of Revolutions brought major changes to production, government and political ideas. Industrialization changed how goods were made, while revolutions challenged older systems of authority.",
        listOf("The Industrial Revolution began in Britain and expanded machinery and factory production.", "The French Revolution challenged the old political and social order in France.", "The Napoleonic era reshaped politics across much of Europe.", "The American War of Independence led to the creation of an independent United States."),
        listOf("State one effect of the Industrial Revolution.", "What political change followed the American War of Independence?")),
    Lesson("c1", "Citizenship", "Unit 1", "Ethical Values",
        "Ethics concerns principles that guide decisions about right and wrong. Ethical values help citizens act responsibly and respect the rights of others.",
        listOf("Honesty means telling the truth and acting without deception.", "Responsibility means accepting duties and the consequences of one's actions.", "Respect recognizes the dignity, rights and differences of other people.", "Fairness requires impartial treatment and equal consideration."),
        listOf("Why is honesty important in public life?", "Give an example of responsible citizenship at school.")),
    Lesson("c2", "Citizenship", "Unit 2", "The Culture of Using Digital Technology",
        "Digital technology helps people learn, communicate and share information. Responsible use requires respectful communication and attention to privacy and reliable information.",
        listOf("Use respectful language when communicating through digital media.", "Protect personal information and respect the privacy of others.", "Check the source and evidence before sharing information.", "Avoid cyberbullying, plagiarism and spreading misleading content."),
        listOf("List two rules for responsible digital communication.", "Why should online information be checked before sharing?")),
    Lesson("c3", "Citizenship", "Unit 3", "Constitution and Constitutionalism",
        "A constitution establishes the basic rules and institutions of a state. Constitutionalism means public power must be exercised according to the constitution and limited by law.",
        listOf("A constitution describes the structure and powers of government.", "It can recognize rights, freedoms and responsibilities of citizens.", "Constitutionalism requires the rule of law and limits arbitrary use of power.", "Public institutions and citizens both have roles in respecting constitutional rules."),
        listOf("What is the difference between a constitution and constitutionalism?", "Why is the rule of law important?")),
    Lesson("c4", "Citizenship", "Unit 4", "Understanding Indigenous Knowledge",
        "Indigenous knowledge is knowledge developed and passed between generations within communities. It can support problem solving, environmental care, livelihoods and social cooperation.",
        listOf("Indigenous knowledge is often connected to local experience and environment.", "Community institutions can help settle disputes and organize shared responsibilities.", "Knowledge should be studied respectfully and evaluated in context.", "Preserving useful knowledge supports cultural continuity and community development."),
        listOf("Give one example of indigenous knowledge in a community.", "How can local institutions help solve community problems?")),
    Lesson("c5", "Citizenship", "Unit 5", "Multiculturalism in Ethiopia",
        "Multiculturalism recognizes that people with different languages, beliefs, customs and identities can live together with mutual respect.",
        listOf("Culture includes shared values, practices, language, knowledge and traditions.", "Diversity can be seen in language, religion, food, art and ways of life.", "Mutual respect and equal treatment help build inclusive communities.", "Dialogue and cooperation reduce prejudice and strengthen social trust."),
        listOf("What does multiculturalism mean?", "Name two ways to show respect for cultural diversity.")),
    Lesson("c6", "Citizenship", "Unit 6", "National Unity Through Diversity",
        "Unity in diversity means people can work toward shared goals while keeping different identities and traditions. Managing diversity fairly helps build a sense of belonging.",
        listOf("Shared citizenship and respect for rights can unite people with different backgrounds.", "Fair representation and equal opportunities support inclusion.", "Dialogue and cooperation help communities address disagreements peacefully.", "Diversity management should protect dignity and avoid discrimination."),
        listOf("Explain the idea of unity in diversity.", "Mention one way to strengthen unity in a diverse society.")),
    Lesson("c7", "Citizenship", "Unit 7", "Problem-Solving Skills",
        "Problem solving is a process for understanding a challenge, considering possible responses and choosing a reasoned solution.",
        listOf("Identify and clearly describe the problem.", "Collect relevant information and consider different viewpoints.", "Develop possible solutions and compare likely consequences.", "Choose a suitable option, act responsibly and evaluate the outcome."),
        listOf("List the main steps in solving a problem.", "Why is it useful to consider more than one solution?")),
    Lesson("c8", "Citizenship", "Unit 8", "Ethiopia's Foreign Relations in East Africa",
        "Foreign relations are the ways a country communicates and cooperates with other countries. Foreign policy guides how a state pursues its interests and responds to regional issues.",
        listOf("Diplomacy is an important peaceful instrument of foreign relations.", "Countries cooperate through trade, dialogue, agreements and regional organizations.", "Foreign policy can address security, economic development and shared challenges.", "Good-neighbour relations depend on communication, respect and cooperation."),
        listOf("What is foreign policy?", "Give two peaceful instruments of foreign relations.")),
    Lesson("g1", "Geography", "Unit 1", "Geological History and Topography of Ethiopia",
        "Geography studies places, environments and relationships between people and the natural world. Ethiopia's location, geological history and landforms influence life across the country.",
        listOf("Absolute location uses latitude and longitude; relative location describes a place in relation to other places.", "Ethiopia is a landlocked country in the Horn of Africa.", "Tectonic movement and volcanic processes helped shape the Ethiopian landscape.", "The Ethiopian Highlands, Rift Valley and lowlands are major landform regions."),
        listOf("Distinguish absolute location from relative location.", "Name two major landform regions of Ethiopia.")),
    Lesson("g2", "Geography", "Unit 2", "Climate of Ethiopia",
        "Weather describes short-term atmospheric conditions, while climate describes longer-term patterns. Temperature, rainfall, wind, humidity and pressure are important elements.",
        listOf("Altitude, latitude, relief and winds influence climate.", "Ethiopia has seasonal rainfall patterns that vary from region to region.", "Weather instruments measure temperature, rainfall, wind and air pressure.", "Climate influences agriculture, water availability, settlement and daily activities."),
        listOf("What is the difference between weather and climate?", "Mention two factors that influence Ethiopia's climate.")),
    Lesson("g3", "Geography", "Unit 3", "Natural Resource Base of Ethiopia",
        "Natural resources are materials and features from the environment that people use. Water, soil, minerals, forests, wildlife and energy resources support livelihoods and development.",
        listOf("A drainage basin is an area drained by a river and its tributaries.", "Ethiopia has several major river systems and lakes.", "Soil, mineral and biological resources should be managed sustainably.", "Conservation helps protect resources for future generations."),
        listOf("Define a natural resource.", "Why is sustainable resource management important?")),
    Lesson("g4", "Geography", "Unit 4", "Population and Demographic Characteristics of Ethiopia",
        "Population geography studies where people live, how populations change and how people are distributed. Demographic characteristics include age, fertility, mortality and migration.",
        listOf("Population distribution is uneven because physical, economic and social factors vary.", "Births, deaths and migration contribute to population change.", "Population data helps plan schools, health services, housing and transport.", "Population density compares the number of people with the area they occupy."),
        listOf("What is population density?", "Mention two factors that influence population distribution.")),
    Lesson("g5", "Geography", "Unit 5", "Major Economic and Cultural Activities in Ethiopia",
        "People use natural, human and capital resources to produce goods and services. Economic activities include primary, secondary and tertiary activities.",
        listOf("Agriculture is an important livelihood and source of raw materials.", "Industry transforms raw materials into useful products.", "Services include trade, transport, education, health and tourism.", "Culture influences livelihoods, food, housing, crafts and settlement."),
        listOf("Give one example of a primary, secondary and tertiary activity.", "How can culture influence economic activities?")),
    Lesson("g6", "Geography", "Unit 6", "Human–Natural Environment Interactions",
        "People depend on the natural environment for water, food, land and other resources. Poorly managed activities can also cause environmental problems.",
        listOf("Deforestation, soil erosion and pollution can damage ecosystems.", "Conservation, reforestation and careful land management reduce environmental pressure.", "People and ecosystems influence one another.", "Sustainable development considers present needs and future generations."),
        listOf("Give two examples of human impact on the environment.", "Suggest one way to reduce soil erosion.")),
    Lesson("g7", "Geography", "Unit 7", "Contemporary Geographic Issues and Public Concerns",
        "Geographic issues affect people and places at local, national and global scales. Understanding where an issue occurs, who is affected and what causes it helps communities plan responses.",
        listOf("Issues can involve environmental change, urban growth and unequal access to resources.", "Maps and data help identify the location and scale of a problem.", "Solutions often require community participation and cooperation.", "Reliable evidence is important when evaluating public concerns."),
        listOf("Why is location important when studying a public issue?", "How can maps help decision makers?")),
    Lesson("g8", "Geography", "Unit 8", "Geographic Inquiry Skills and Techniques",
        "Geographic inquiry is a systematic way to ask questions about places and environments, gather information and communicate findings.",
        listOf("Begin with a clear geographic question.", "Choose suitable data sources and collect information carefully.", "Use maps, tables, graphs and calculations to organize evidence.", "Present conclusions clearly and acknowledge limitations in the data."),
        listOf("List two ways to collect geographic data.", "Why should a map include a title and key?"))
)

private val subjects = listOf("History", "Geography", "Citizenship")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JosyStudyApp() }
    }
}

@Composable
private fun JosyStudyApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("josy_study", Context.MODE_PRIVATE) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
    var tab by remember { mutableStateOf("Home") }
    var selectedSubject by remember { mutableStateOf("All") }
    var opened by remember { mutableStateOf<Lesson?>(null) }
    val saved = remember {
        mutableStateListOf<String>().apply {
            addAll(prefs.getStringSet("saved_lessons", emptySet()) ?: emptySet())
        }
    }

    BackHandler(enabled = opened != null) { opened = null }

    val scheme = if (dark) {
        darkColorScheme(
            primary = Color(0xFF83B8FF),
            secondary = Color(0xFF9ACBFF),
            background = Color(0xFF0B1220),
            surface = Color(0xFF172238)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF1769C2),
            secondary = Color(0xFF397FC4),
            background = Color(0xFFF3F6FC),
            surface = Color.White
        )
    }

    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (opened == null) {
                    NavigationBar {
                        val tabs = listOf("Home", "Lessons", "Search", "Saved", "PDF")
                        val icons = listOf(Icons.Default.Home, Icons.Default.MenuBook, Icons.Default.Search, Icons.Default.Bookmark, Icons.Default.PictureAsPdf)
                        tabs.forEachIndexed { index, label ->
                            NavigationBarItem(
                                selected = tab == label,
                                onClick = { tab = label },
                                icon = { Icon(icons[index], contentDescription = label) },
                                label = { Text(label, fontSize = 9.sp) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                val lesson = opened
                if (lesson != null) {
                    LessonDetail(
                        lesson = lesson,
                        isSaved = saved.contains(lesson.id),
                        onBack = { opened = null },
                        onSave = {
                            if (saved.contains(lesson.id)) saved.remove(lesson.id) else saved.add(lesson.id)
                            prefs.edit().putStringSet("saved_lessons", saved.toSet()).apply()
                        }
                    )
                } else {
                    when (tab) {
                        "Home" -> HomeScreen(
                            onSubject = { selectedSubject = it; tab = "Lessons" },
                            onOpen = { opened = it },
                            onDark = {
                                dark = it
                                prefs.edit().putBoolean("dark", it).apply()
                            },
                            dark = dark
                        )
                        "Lessons" -> LessonsScreen(
                            selectedSubject = selectedSubject,
                            onSubject = { selectedSubject = it },
                            onOpen = { opened = it }
                        )
                        "Search" -> SearchScreen(onOpen = { opened = it })
                        "Saved" -> SavedScreen(
                            lessons = lessons.filter { saved.contains(it.id) },
                            onOpen = { opened = it }
                        )
                        else -> PdfReaderScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    onSubject: (String) -> Unit,
    onOpen: (Lesson) -> Unit,
    onDark: (Boolean) -> Unit,
    dark: Boolean
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("𝖏𝖔𝖘𝖞 𝖘𝖙𝖚𝖉𝖞", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("GRADE 9 • 9ኛ ክፍል", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = { onDark(!dark) }) {
                Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Change theme")
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF15366B))
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("WELCOME TO YOUR STUDY SPACE", color = Color(0xFFBFD5FF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Learn at your own pace.", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("Notes, lesson search, bookmarks and PDF reading — built for offline study.", color = Color.White, fontSize = 13.sp)
                Text("● OFFLINE LESSONS READY", color = Color(0xFFBCE8D0), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text("Your subjects • የትምህርት ዓይነቶች", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        subjects.forEach { subject ->
            val count = lessons.count { it.subject == subject }
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onSubject(subject) },
                shape = RoundedCornerShape(17.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    val icon = when (subject) {
                        "History" -> Icons.Default.History
                        "Geography" -> Icons.Default.Public
                        else -> Icons.Default.Gavel
                    }
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), modifier = Modifier.size(48.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(subject, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(count.toString() + " study units", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }
        }
        Text("Continue learning • ቀጥል", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        lessons.take(4).forEach { LessonCard(it) { onOpen(it) } }
        Text("Use your school textbook for complete explanations and class activities.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LessonsScreen(
    selectedSubject: String,
    onSubject: (String) -> Unit,
    onOpen: (Lesson) -> Unit
) {
    val filtered = if (selectedSubject == "All") lessons else lessons.filter { it.subject == selectedSubject }
    Column(Modifier.fillMaxSize().padding(top = 14.dp)) {
        Text("Lessons • ትምህርቶች", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (listOf("All") + subjects).forEach { subject ->
                FilterChip(
                    selected = selectedSubject == subject,
                    onClick = { onSubject(subject) },
                    label = { Text(subject) }
                )
            }
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered) { lesson -> LessonCard(lesson) { onOpen(lesson) } }
        }
    }
}

@Composable
private fun SearchScreen(onOpen: (Lesson) -> Unit) {
    var query by remember { mutableStateOf("") }
    val results = if (query.isBlank()) emptyList() else lessons.filter {
        it.title.contains(query, true) || it.subject.contains(query, true) ||
            it.summary.contains(query, true) || it.unit.contains(query, true) ||
            it.points.any { point -> point.contains(query, true) }
    }
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("Search • ፈልግ", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Find a topic in History, Geography or Citizenship.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Search lesson or topic...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
        )
        Spacer(Modifier.height(12.dp))
        if (query.isBlank()) {
            Text("Try: Aksum, climate, ethics, constitution or population.", fontSize = 13.sp)
        } else if (results.isEmpty()) {
            Text("No lessons found. Try another word.", fontSize = 14.sp)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(results) { lesson -> LessonCard(lesson) { onOpen(lesson) } }
            }
        }
    }
}

@Composable
private fun SavedScreen(lessons: List<Lesson>, onOpen: (Lesson) -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("Saved lessons • የተቀመጡ", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Bookmarks stay on this phone.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        if (lessons.isEmpty()) {
            Text("No saved lessons yet. Open a lesson and tap Save.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(lessons) { lesson -> LessonCard(lesson, saved = true) { onOpen(lesson) } }
            }
        }
    }
}

@Composable
private fun LessonCard(lesson: Lesson, saved: Boolean = false, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            val icon = when (lesson.subject) {
                "History" -> Icons.Default.History
                "Geography" -> Icons.Default.Public
                else -> Icons.Default.Gavel
            }
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), modifier = Modifier.size(43.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(lesson.subject.uppercase() + " • " + lesson.unit.uppercase(), color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(lesson.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(lesson.summary, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 2)
            }
            if (saved) Icon(Icons.Default.Bookmark, contentDescription = "Saved", tint = MaterialTheme.colorScheme.primary)
            else Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}

@Composable
private fun LessonDetail(lesson: Lesson, isSaved: Boolean, onBack: () -> Unit, onSave: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Back")
            }
            OutlinedButton(onClick = onSave) {
                Icon(if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, contentDescription = null)
                Spacer(Modifier.width(5.dp))
                Text(if (isSaved) "Saved" else "Save")
            }
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Text(lesson.subject.uppercase() + "  •  " + lesson.unit.uppercase(), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text(lesson.title, fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
            Text(lesson.summary, fontSize = 15.sp, lineHeight = 23.sp)
            Text("Key points • ዋና ሐሳቦች", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            lesson.points.forEachIndexed { index, point ->
                Card(shape = RoundedCornerShape(13.dp)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.Top) {
                        Text((index + 1).toString() + ".", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(9.dp))
                        Text(point, fontSize = 14.sp, lineHeight = 21.sp)
                    }
                }
            }
            Text("Check your understanding • ራስህን ፈትሽ", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            lesson.questions.forEachIndexed { index, question ->
                Text((index + 1).toString() + ". " + question, fontSize = 14.sp, lineHeight = 22.sp)
            }
            Text("These are concise starter notes. Use your teacher's instructions and the full student textbook for complete study.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(18.dp))
        }
    }
}

private data class PdfResult(val bitmap: Bitmap, val count: Int)

private fun renderPdf(context: Context, uri: Uri, index: Int): PdfResult {
    val descriptor: ParcelFileDescriptor = context.contentResolver.openFileDescriptor(uri, "r")
        ?: throw IllegalStateException("Could not open this PDF.")
    val renderer = PdfRenderer(descriptor)
    try {
        val count = renderer.pageCount
        if (count < 1) throw IllegalStateException("This PDF has no pages.")
        val page = renderer.openPage(index.coerceIn(0, count - 1))
        try {
            val scale = minOf(2.0f, 1600.0f / maxOf(page.width, page.height).toFloat())
            val bitmap = Bitmap.createBitmap(
                (page.width * scale).toInt().coerceAtLeast(1),
                (page.height * scale).toInt().coerceAtLeast(1),
                Bitmap.Config.ARGB_8888
            )
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            return PdfResult(bitmap, count)
        } finally {
            page.close()
        }
    } finally {
        renderer.close()
        descriptor.close()
    }
}

@Composable
private fun PdfReaderScreen() {
    val context = LocalContext.current
    var uri by remember { mutableStateOf<Uri?>(null) }
    var page by remember { mutableIntStateOf(0) }
    var pageCount by remember { mutableIntStateOf(0) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { picked ->
        if (picked != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(picked, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            uri = picked
            page = 0
            bitmap = null
            error = null
        }
    }

    LaunchedEffect(uri, page) {
        val selected = uri
        if (selected != null) {
            loading = true
            error = null
            try {
                val result = withContext(Dispatchers.IO) { renderPdf(context, selected, page) }
                bitmap = result.bitmap
                pageCount = result.count
            } catch (exception: Exception) {
                error = exception.message ?: "Could not read this PDF."
            }
            loading = false
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("PDF Reader • የPDF አንባቢ", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Choose a textbook PDF saved on your phone. It can be read offline.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = { picker.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.FolderOpen, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (uri == null) "Choose PDF" else "Choose another PDF")
        }
        if (uri == null) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                    Text("Open your textbook", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Select a PDF from Downloads or another folder on your device.", fontSize = 13.sp)
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(onClick = { page = (page - 1).coerceAtLeast(0) }, enabled = page > 0) { Text("Previous") }
                Text("Page " + (page + 1) + " / " + pageCount, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { page = (page + 1).coerceAtMost(pageCount - 1) }, enabled = pageCount > 0 && page < pageCount - 1) { Text("Next") }
            }
            if (loading) Box(Modifier.fillMaxWidth().height(250.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            bitmap?.let {
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "PDF page " + (page + 1),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 650.dp).padding(8.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }
    }
}
