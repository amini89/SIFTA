package com.sifta.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID

private val Ink = Color(0xFF101322)
private val Panel = Color(0xFF1A2033)
private val Muted = Color(0xFF9AA5BD)
private val Violet = Color(0xFF9B8CFF)
private val Mint = Color(0xFF75E2C2)

data class SiftaTask(val id: String, val title: String, val detail: String, val done: Boolean = false)
data class SiftaNote(val id: String, val title: String, val body: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SiftaApp() }
    }
}

@Composable
private fun SiftaApp() {
    var isPersian by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var showTaskDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var taskTitle by remember { mutableStateOf("") }
    var noteTitle by remember { mutableStateOf("") }
    var noteBody by remember { mutableStateOf("") }
    var tasks by remember {
        mutableStateOf(listOf(
            SiftaTask("1", "مرور برنامه امروز", "۱۰ دقیقه · شخصی"),
            SiftaTask("2", "مطالعه و یادداشت‌برداری", "۴۵ دقیقه · یادگیری"),
            SiftaTask("3", "مرتب‌کردن ایده‌های پروژه", "۲۰ دقیقه · کار")
        ))
    }
    var notes by remember {
        mutableStateOf(listOf(
            SiftaNote("1", "ایده‌های مهم", "هر ایده‌ای ارزش ثبت‌کردن دارد؛ بعداً می‌توان آن را به یک برنامه تبدیل کرد."),
            SiftaNote("2", "هدف این هفته", "تمرکز روی کارهای مهم، نه فقط شلوغ‌بودن.")
        ))
    }
    val rtl = isPersian
    val direction = if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val t: (String, String) -> String = { fa, en -> if (rtl) fa else en }

    val siftaFont = if (isPersian) FontFamily(Font(R.font.vazirmatn)) else FontFamily(Font(R.font.inter))
    val baseTypography = Typography()
    val siftaTypography = Typography(
        headlineMedium = baseTypography.headlineMedium.copy(fontFamily = siftaFont, fontWeight = FontWeight.Bold),
        titleLarge = baseTypography.titleLarge.copy(fontFamily = siftaFont, fontWeight = FontWeight.Bold),
        titleMedium = baseTypography.titleMedium.copy(fontFamily = siftaFont, fontWeight = FontWeight.SemiBold),
        bodyLarge = baseTypography.bodyLarge.copy(fontFamily = siftaFont),
        bodyMedium = baseTypography.bodyMedium.copy(fontFamily = siftaFont),
        labelLarge = baseTypography.labelLarge.copy(fontFamily = siftaFont, fontWeight = FontWeight.SemiBold)
    )
    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Violet, secondary = Mint,
        onBackground = Color(0xFFF5F4FF), onSurface = Color(0xFFF5F4FF)
    ), typography = siftaTypography) {
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            Column(Modifier.fillMaxSize().background(Ink)) {
                TopBar(isPersian = rtl, onLanguage = { isPersian = !isPersian })
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (selectedTab) {
                        0 -> Dashboard(
                            isPersian = rtl, query = query, onQuery = { query = it },
                            tasks = tasks, notes = notes,
                            onToggle = { id -> tasks = tasks.map { if (it.id == id) it.copy(done = !it.done) else it } },
                            onAddTask = { showTaskDialog = true },
                            onAddNote = { showNoteDialog = true }
                        )
                        1 -> NotesScreen(rtl, notes, query, { query = it }, { showNoteDialog = true })
                        else -> TasksScreen(rtl, tasks, { id -> tasks = tasks.map { if (it.id == id) it.copy(done = !it.done) else it } }, { showTaskDialog = true })
                    }
                }
                NavigationBar(containerColor = Color(0xFF151A2A), contentColor = Color.White) {
                    NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Rounded.Dashboard, null) }, label = { Text(t("خانه", "Home")) }, colors = navColors())
                    NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Rounded.StickyNote2, null) }, label = { Text(t("یادداشت‌ها", "Notes")) }, colors = navColors())
                    NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Rounded.CheckCircle, null) }, label = { Text(t("کارها", "Tasks")) }, colors = navColors())
                }
            }

            if (showTaskDialog) {
                AlertDialog(
                    onDismissRequest = { showTaskDialog = false; taskTitle = "" },
                    containerColor = Panel,
                    title = { Text(t("کار جدید", "New task")) },
                    text = { OutlinedTextField(value = taskTitle, onValueChange = { taskTitle = it }, label = { Text(t("عنوان کار", "Task title")) }, singleLine = true) },
                    confirmButton = { TextButton(onClick = {
                        if (taskTitle.isNotBlank()) tasks = listOf(SiftaTask(UUID.randomUUID().toString(), taskTitle.trim(), t("تازه اضافه شده", "Just added"))) + tasks
                        showTaskDialog = false; taskTitle = ""
                    }) { Text(t("افزودن", "Add")) } },
                    dismissButton = { TextButton(onClick = { showTaskDialog = false; taskTitle = "" }) { Text(t("لغو", "Cancel")) } }
                )
            }
            if (showNoteDialog) {
                AlertDialog(
                    onDismissRequest = { showNoteDialog = false; noteTitle = ""; noteBody = "" },
                    containerColor = Panel,
                    title = { Text(t("یادداشت جدید", "New note")) },
                    text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = noteTitle, onValueChange = { noteTitle = it }, label = { Text(t("عنوان", "Title")) }, singleLine = true)
                        OutlinedTextField(value = noteBody, onValueChange = { noteBody = it }, label = { Text(t("متن یادداشت", "Note")) }, minLines = 3)
                    } },
                    confirmButton = { TextButton(onClick = {
                        if (noteTitle.isNotBlank()) notes = listOf(SiftaNote(UUID.randomUUID().toString(), noteTitle.trim(), noteBody.trim())) + notes
                        showNoteDialog = false; noteTitle = ""; noteBody = ""
                    }) { Text(t("ذخیره", "Save")) } },
                    dismissButton = { TextButton(onClick = { showNoteDialog = false; noteTitle = ""; noteBody = "" }) { Text(t("لغو", "Cancel")) } }
                )
            }
        }
    }
}

@Composable
private fun navColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = Violet, selectedTextColor = Violet,
    indicatorColor = Violet.copy(alpha = 0.14f),
    unselectedIconColor = Muted, unselectedTextColor = Muted
)

@Composable
private fun TopBar(isPersian: Boolean, onLanguage: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(15.dp))
                .background(Brush.linearGradient(listOf(Violet, Color(0xFF5C7CFA)))),
                contentAlignment = Alignment.Center) { Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White) }
            Column {
                Text("SIFTA", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                Text(if (isPersian) "ذهن دوم تو" else "YOUR SECOND BRAIN", color = Muted, fontSize = 9.sp, letterSpacing = 1.2.sp)
            }
        }
        Surface(shape = CircleShape, color = Panel, modifier = Modifier.clip(CircleShape).clickable(onClick = onLanguage)) {
            Row(Modifier.padding(horizontal = 13.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Language, null, tint = Violet, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isPersian) "EN" else "فا", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun Dashboard(
    isPersian: Boolean, query: String, onQuery: (String) -> Unit,
    tasks: List<SiftaTask>, notes: List<SiftaNote>, onToggle: (String) -> Unit,
    onAddTask: () -> Unit, onAddNote: () -> Unit
) {
    val t: (String, String) -> String = { fa, en -> if (isPersian) fa else en }
    val completed = tasks.count { it.done }
    val progress = if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size
    val animated by animateFloatAsState(progress, label = "progress")
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(t("سلام، آماده‌ای؟", "Hello, ready?"), color = Muted, fontSize = 14.sp)
                Text(t("روزت رو هوشمندانه بساز.", "Make today count."), fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF302B62), Color(0xFF1E3552), Color(0xFF183D43))))
                .padding(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(t("تمرکز امروز", "TODAY'S FOCUS"), color = Color(0xFFCDC7FF), fontSize = 11.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.Bold)
                            Text(if (isPersian) "$completed از " + tasks.size + " کار انجام شده" else "$completed of " + tasks.size + " tasks done",
                                fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
                        }
                        Box(Modifier.size(54.dp).clip(CircleShape).background(Color.White.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Bolt, null, tint = Mint, modifier = Modifier.size(29.dp))
                        }
                    }
                    LinearProgressIndicator(progress = { animated }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                        color = Mint, trackColor = Color.White.copy(alpha = .14f))
                    Text(t("قدم‌های کوچک، نتیجه‌های بزرگ.", "Small steps. Meaningful progress."), color = Color(0xFFD8E1F2), fontSize = 12.sp)
                }
            }
        }
        item {
            OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(t("جست‌وجو در ذهن دوم...", "Search your second brain..."), color = Muted) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Muted) }, shape = RoundedCornerShape(18.dp), singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Panel, focusedContainerColor = Panel,
                    unfocusedBorderColor = Color.Transparent, focusedBorderColor = Violet))
        }
        item {
            Text(t("دسترسی سریع", "QUICK ACTIONS"), color = Muted, fontSize = 11.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction(Modifier.weight(1f), t("یادداشت جدید", "New note"), Icons.Rounded.EditNote, Violet, onAddNote)
                QuickAction(Modifier.weight(1f), t("کار جدید", "New task"), Icons.Rounded.AddTask, Mint, onAddTask)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(t("کارهای پیش‌رو", "UP NEXT"), color = Muted, fontSize = 11.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.Bold)
                Text(t("امروز", "TODAY"), color = Violet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        items(tasks.filter { it.title.contains(query, true) }.take(4), key = { it.id }) { TaskRow(it, onToggle) }
        item { Text(t("یادداشت‌های اخیر", "RECENT NOTES"), color = Muted, fontSize = 11.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.Bold) }
        items(notes.filter { it.title.contains(query, true) || it.body.contains(query, true) }.take(3), key = { it.id }) { NoteCard(it) }
    }
}

@Composable
private fun QuickAction(modifier: Modifier, title: String, icon: ImageVector, tint: Color, onClick: () -> Unit) {
    Surface(modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick), color = Panel, shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(tint.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TaskRow(task: SiftaTask, onToggle: (String) -> Unit) {
    Surface(color = Panel, shape = RoundedCornerShape(17.dp)) {
        Row(Modifier.fillMaxWidth().clickable { onToggle(task.id) }.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = task.done, onCheckedChange = { onToggle(task.id) }, colors = CheckboxDefaults.colors(checkedColor = Mint, uncheckedColor = Muted))
            Spacer(Modifier.width(7.dp))
            Column(Modifier.weight(1f)) {
                Text(task.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = if (task.done) Muted else Color.White)
                Text(task.detail, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
            }
            if (task.done) Icon(Icons.Rounded.CheckCircle, null, tint = Mint, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun NoteCard(note: SiftaNote) {
    Surface(color = Panel, shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.StickyNote2, null, tint = Violet, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Text(note.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text(note.body, color = Muted, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun NotesScreen(isPersian: Boolean, notes: List<SiftaNote>, query: String, onQuery: (String) -> Unit, onAdd: () -> Unit) {
    val t: (String, String) -> String = { fa, en -> if (isPersian) fa else en }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(t("یادداشت‌های من", "My notes"), fontSize = 25.sp, fontWeight = FontWeight.Bold)
            FilledIconButton(onClick = onAdd) { Icon(Icons.Rounded.Add, null) }
        }
        OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(t("جست‌وجو...", "Search...")) }, leadingIcon = { Icon(Icons.Rounded.Search, null) }, singleLine = true)
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(notes.filter { it.title.contains(query, true) || it.body.contains(query, true) }, key = { it.id }) { NoteCard(it) }
        }
    }
}

@Composable
private fun TasksScreen(isPersian: Boolean, tasks: List<SiftaTask>, onToggle: (String) -> Unit, onAdd: () -> Unit) {
    val t: (String, String) -> String = { fa, en -> if (isPersian) fa else en }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(t("فهرست کارها", "Your tasks"), fontSize = 25.sp, fontWeight = FontWeight.Bold)
            FilledIconButton(onClick = onAdd) { Icon(Icons.Rounded.Add, null) }
        }
        Text(if (isPersian) tasks.count { it.done }.toString() + " کار تکمیل شده" else tasks.count { it.done }.toString() + " completed", color = Muted, fontSize = 13.sp)
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(tasks, key = { it.id }) { TaskRow(it, onToggle) }
        }
    }
}
