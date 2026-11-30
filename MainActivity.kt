package com.houda.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

private val Emerald = Color(0xFF103D32)
private val EmeraldLight = Color(0xFF1D5B49)
private val Gold = Color(0xFFD8BC78)
private val Cream = Color(0xFFF7F5EF)
private val Ink = Color(0xFF18352D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val player = ExoPlayer.Builder(this).build()
        setContent { HoudaApp(player) }
    }
}

data class Section(val title: String, val subtitle: String, val icon: ImageVector)
data class Dhikr(val text: String, val count: Int, val source: String)
data class Surah(val number: Int, val name: String, val ayahs: Int)

private val sections = listOf(
    Section("القرآن الكريم", "السور والقراء والاستماع", Icons.Default.MenuBook),
    Section("تحميلاتي", "استمع دون إنترنت", Icons.Default.Download),
    Section("الأذان", "أصوات مؤذنين متعددة", Icons.Default.NotificationsActive),
    Section("مواقيت الصلاة", "مواعيد الصلوات اليومية", Icons.Default.AccessTime),
    Section("القبلة", "اتجاه الكعبة المشرفة", Icons.Default.Explore),
    Section("الأذكار", "الصباح والمساء والنوم", Icons.Default.AutoAwesome),
    Section("السبحة", "عداد التسبيح", Icons.Default.Fingerprint),
    Section("الأحاديث", "مصادر وتخريج وشرح", Icons.Default.MenuBook),
    Section("المكتبة الإسلامية", "السيرة والتفسير والفقه", Icons.Default.LibraryBooks),
    Section("التقويم الهجري", "المناسبات الإسلامية", Icons.Default.CalendarMonth)
)

private val morningAzkar = listOf(
    Dhikr("أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ", 1, "ذكر الصباح"),
    Dhikr("اللَّهُمَّ بِكَ أَصْبَحْنَا وَبِكَ أَمْسَيْنَا وَبِكَ نَحْيَا وَبِكَ نَمُوتُ وَإِلَيْكَ النُّشُورُ", 1, "أبو داود والترمذي"),
    Dhikr("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", 100, "صحيح مسلم")
)
private val eveningAzkar = listOf(
    Dhikr("أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ", 1, "ذكر المساء"),
    Dhikr("اللَّهُمَّ بِكَ أَمْسَيْنَا وَبِكَ أَصْبَحْنَا وَبِكَ نَحْيَا وَبِكَ نَمُوتُ وَإِلَيْكَ الْمَصِيرُ", 1, "أبو داود والترمذي"),
    Dhikr("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", 100, "صحيح مسلم")
)

@Composable
fun HoudaApp(player: ExoPlayer) {
    var selected by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableStateOf("الرئيسية") }
    var nowPlaying by remember { mutableStateOf("") }
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Emerald, secondary = Gold, background = Cream,
        surface = Color.White, onPrimary = Color.White, onBackground = Ink
    )) {
        Scaffold(
            containerColor = Cream,
            topBar = {
                TopAppBar(title = {
                    Column {
                        Text("هُدى | Houda", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("رفيقك إلى القرآن والصلاة", fontSize = 11.sp, color = Gold)
                    }
                }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Emerald))
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("الرئيسية", "القرآن", "الأذكار", "السبحة").forEach { item ->
                        val icon = when(item) {
                            "الرئيسية" -> Icons.Default.Home
                            "القرآن" -> Icons.Default.MenuBook
                            "الأذكار" -> Icons.Default.AutoAwesome
                            else -> Icons.Default.Fingerprint
                        }
                        NavigationBarItem(selected = tab == item, onClick = { tab = item; selected = null },
                            icon = { Icon(icon, null) }, label = { Text(item) })
                    }
                }
            }
        ) { padding ->
            when {
                selected != null -> SectionScreen(Modifier.padding(padding), selected!!) { selected = null }
                tab == "الأذكار" -> AzkarScreen(Modifier.padding(padding))
                tab == "السبحة" -> TasbihScreen(Modifier.padding(padding))
                tab == "القرآن" -> QuranScreen(Modifier.padding(padding), player) { nowPlaying = it }
                else -> HomeScreen(Modifier.padding(padding)) { selected = it.title }
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier, onSelect: (Section) -> Unit) {
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Emerald), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", color = Gold, fontSize = 21.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text("وَاذْكُر رَّبَّكَ كَثِيرًا", color = Color.White, fontSize = 17.sp)
                Spacer(Modifier.height(8.dp))
                Text("ابدأ يومك بذكر الله", color = Color(0xFFD9E8DF), fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("اكتشف هُدى", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 14.dp)) {
            items(sections) { section ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onSelect(section) },
                    shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(section.icon, null, tint = Emerald, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(section.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(section.subtitle, color = Color.Gray, fontSize = 11.sp)
                        }
                        Icon(Icons.Default.ChevronLeft, null, tint = Gold)
                    }
                }
            }
            item {
                Text("صدقة جارية عن والدتي رحمها الله", color = Emerald, fontSize = 13.sp,
                    fontWeight = FontWeight.Medium, modifier = Modifier.fillMaxWidth().padding(12.dp), textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun AzkarScreen(modifier: Modifier = Modifier) {
    var category by remember { mutableStateOf("الصباح") }
    val data = if (category == "الصباح") morningAzkar else eveningAzkar
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("الأذكار اليومية", color = Emerald, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("الصباح", "المساء").forEach {
                FilterChip(selected = category == it, onClick = { category = it }, label = { Text("أذكار $it") })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 12.dp)) {
            items(data) { dhikr ->
                var count by remember(dhikr.text, category) { mutableIntStateOf(0) }
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(dhikr.text, color = Ink, fontSize = 19.sp, lineHeight = 34.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        Text("المصدر: ${dhikr.source} • العدد المستهدف: ${dhikr.count}", color = Color.Gray, fontSize = 11.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("$count / ${dhikr.count}", color = Emerald, fontWeight = FontWeight.Bold)
                            Button(onClick = { if (count < dhikr.count) count++ }, colors = ButtonDefaults.buttonColors(containerColor = Emerald)) {
                                Text(if (count >= dhikr.count) "اكتمل" else "تسبيح")
                            }
                            TextButton(onClick = { count = 0 }) { Text("إعادة") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TasbihScreen(modifier: Modifier = Modifier) {
    var count by remember { mutableIntStateOf(0) }
    var phrase by remember { mutableStateOf("سُبْحَانَ اللَّهِ") }
    Column(modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("السبحة الإلكترونية", color = Emerald, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        listOf("سُبْحَانَ اللَّهِ", "الْحَمْدُ لِلَّهِ", "اللَّهُ أَكْبَرُ", "أَسْتَغْفِرُ اللَّهَ").forEach {
            FilterChip(selected = phrase == it, onClick = { phrase = it }, label = { Text(it) })
        }
        Spacer(Modifier.height(22.dp))
        Text(phrase, color = Ink, fontSize = 23.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
        Box(Modifier.size(190.dp).background(Emerald, CircleShape).clickable { count++ }, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(count.toString(), color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                Text("اضغط للتسبيح", color = Gold, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        OutlinedButton(onClick = { count = 0 }) { Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(6.dp)); Text("تصفير العداد") }
    }
}

@Composable
private fun QuranScreen(modifier: Modifier = Modifier, player: ExoPlayer, onPlaying: (String) -> Unit) {
    val surahs = listOf(
        Surah(1,"الفاتحة",7), Surah(2,"البقرة",286), Surah(3,"آل عمران",200),
        Surah(4,"النساء",176), Surah(5,"المائدة",120), Surah(6,"الأنعام",165),
        Surah(7,"الأعراف",206), Surah(8,"الأنفال",75), Surah(9,"التوبة",129),
        Surah(10,"يونس",109), Surah(11,"هود",123), Surah(12,"يوسف",111),
        Surah(13,"الرعد",43), Surah(14,"إبراهيم",52), Surah(15,"الحجر",99),
        Surah(16,"النحل",128), Surah(17,"الإسراء",111), Surah(18,"الكهف",110),
        Surah(19,"مريم",98), Surah(20,"طه",135), Surah(21,"الأنبياء",112),
        Surah(22,"الحج",78), Surah(23,"المؤمنون",118), Surah(24,"النور",64),
        Surah(25,"الفرقان",77), Surah(26,"الشعراء",227), Surah(27,"النمل",93),
        Surah(28,"القصص",88), Surah(29,"العنكبوت",69), Surah(30,"الروم",60)
    )
    var query by remember { mutableStateOf("") }
    var selectedReader by remember { mutableStateOf("مشاري العفاسي") }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("اختر سورة لتشغيل تلاوتها عبر الإنترنت") }
    val readers = listOf(
        "مشاري العفاسي" to "ar.alafasy",
        "عبد الرحمن السديس" to "ar.abdurrahmaansudais",
        "ماهر المعيقلي" to "ar.mahermuaiqly",
        "محمود خليل الحصري" to "ar.husary",
        "محمد صديق المنشاوي" to "ar.minshawi",
        "عبد الباسط عبد الصمد" to "ar.abdulbasitmurattal",
        "سعد الغامدي" to "ar.saoodshuraym",
        "ياسر الدوسري" to "ar.yasseraldossari"
    )
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("القرآن الكريم", color = Emerald, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text("ابحث عن سورة") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
        Spacer(Modifier.height(8.dp))
        Text("القارئ", color = Ink, fontWeight = FontWeight.Bold)
        var expanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(value = selectedReader, onValueChange = {}, readOnly = true,
                modifier = Modifier.menuAnchor().fillMaxWidth(), trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) })
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                readers.forEach { reader ->
                    DropdownMenuItem(text = { Text(reader.first) }, onClick = { selectedReader = reader.first; expanded = false })
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(message, color = EmeraldLight, fontSize = 12.sp)
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Emerald)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                if (player.isPlaying) player.pause() else player.play()
            }, modifier = Modifier.weight(1f)) {
                Icon(if (player.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null)
                Text(if (player.isPlaying) "إيقاف مؤقت" else "استكمال")
            }
            OutlinedButton(onClick = { player.stop(); message = "تم إيقاف التلاوة" }) {
                Icon(Icons.Default.Stop, null); Text("إيقاف")
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items(surahs.filter { it.name.contains(query.trim()) }) { surah ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(surah.number.toString(), color = Gold, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("سورة ${surah.name}", color = Ink, fontWeight = FontWeight.Bold)
                            Text("${surah.ayahs} آية", color = Color.Gray, fontSize = 10.sp)
                        }
                        IconButton(onClick = {
                            val edition = readers.firstOrNull { it.first == selectedReader }?.second ?: "ar.alafasy"
                            loading = true
                            message = "جارٍ تجهيز سورة ${surah.name}..."
                            // AlQuran Cloud audio URL convention: full-surah recitation by edition.
                            val url = "https://cdn.islamic.network/quran/audio-surah/128/$edition/${surah.number}.mp3"
                            player.setMediaItem(MediaItem.fromUri(url))
                            player.prepare()
                            player.playWhenReady = true
                            loading = false
                            message = "يتم تشغيل سورة ${surah.name} بصوت $selectedReader"
                            onPlaying("سورة ${surah.name}")
                        }) {
                            Icon(Icons.Default.PlayCircle, null, tint = Emerald, modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionScreen(modifier: Modifier = Modifier, title: String, onBack: () -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp)) {
        TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Spacer(Modifier.width(6.dp)); Text("العودة للرئيسية") }
        Spacer(Modifier.height(20.dp))
        Text(title, color = Emerald, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("القسم قيد التطوير والربط", color = Ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("سيتم إضافة المحتوى الموثوق والوظائف الكاملة، مع تنزيل المحتوى المتاح للاستخدام دون إنترنت. لا نعرض مواقيت أو أحاديث غير موثقة على أنها بيانات نهائية.", color = Color.DarkGray, lineHeight = 23.sp)
            }
        }
    }
}
