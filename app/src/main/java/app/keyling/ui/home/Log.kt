package app.keyling.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import app.keyling.container
import app.keyling.data.Entry
import app.keyling.domain.Stats
import app.keyling.domain.fmt
import app.keyling.domain.fmtDay
import app.keyling.domain.tr
import app.keyling.domain.words
import app.keyling.ui.components.Gap
import app.keyling.ui.theme.K
import app.keyling.ui.theme.T
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs

/** What a sitting was, in a few words. */
fun entryLine(e: Entry): String = when (e.kind) {
    "sprint" -> tr("Спринт: ", "Sprint: ") + words(e.words) + (if (e.minutes > 0) tr(" за ${e.minutes} мин", " in ${e.minutes} min") else "")
    "cut" -> tr("Убрано ", "Cut ") + words(-e.words)
    "edit" -> tr("Правка: ${e.minutes} мин", "Editing: ${e.minutes} min")
    "plan" -> tr("Планирование и исследование: ${e.minutes} мин", "Planning and research: ${e.minutes} min")
    "rest" -> tr("Выходной", "Day off")
    "past" -> tr("Написано до Клавишки: ", "Before Keyling: ") + words(e.words)
    else -> "+" + words(e.words)
} + if (e.chapter) tr(" · глава ✓", " · chapter ✓") else ""

private fun dayLabel(day: Long, today: Long): String = when (day) {
    today -> tr("Сегодня", "Today")
    today - 1 -> tr("Вчера", "Yesterday")
    else -> fmtDay(day) + (LocalDate.ofEpochDay(day).year.let { if (it != LocalDate.ofEpochDay(today).year) " $it" else "" })
}

private fun clock(at: Long): String = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).let { "%d:%02d".format(it.hour, it.minute) }

/** Every sitting logged so far, newest first; tap one to fix its number or delete it. */
@Composable
fun LogSheet(st: Stats, onClose: () -> Unit) {
    val p = K.pal
    var shown by remember { mutableIntStateOf(40) }
    var open by remember { mutableStateOf<Entry?>(null) }
    var past by remember { mutableStateOf(false) }
    Sheet(onClose) {
        val e = open
        if (e != null) EntryEdit(st, e) { open = null }
        else if (past) PastDay(st) { past = false }
        else {
            Text(tr("Мои записи", "My log"), style = T.h2, color = p.ink); Gap(4.dp)
            Text(tr("Нажмите на запись, чтобы исправить число или удалить её.", "Tap a sitting to fix its number or delete it."), style = T.small, color = p.mute)
            // forgot to log a day? it can be added afterwards (#9)
            Gap(10.dp); Chip("+ " + tr("Запись за прошлый день", "Log an earlier day"), false, Modifier.fillMaxWidth()) { past = true }
            val list = st.entries.sortedByDescending { it.at }
            val titles = st.books.associate { it.id to it.title }; val manyBooks = list.map { it.bookId }.distinct().size > 1
            if (list.isEmpty()) { Gap(16.dp); Text(tr("Пока ни одной записи. Нажмите «Записать» на столе.", "Nothing logged yet. Tap «Log words» on the desk."), style = T.body, color = p.mute) }
            var lastDay = Long.MIN_VALUE
            for (en in list.take(shown)) {
                if (en.day != lastDay) { lastDay = en.day; Text(dayLabel(en.day, st.today), style = T.sec, color = p.mute, modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 4.dp)) }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { open = en }.padding(horizontal = 4.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(clock(en.at), style = T.small, color = p.mute, modifier = Modifier.width(48.dp))
                    Column(Modifier.weight(1f)) {
                        Text(entryLine(en), style = T.bodyB, color = p.ink)
                        if (manyBooks) titles[en.bookId]?.let { Text(it, style = T.small, color = p.mute, maxLines = 1) }
                    }
                    Text("›", style = T.bodyB, color = p.mute)
                }
            }
            if (list.size > shown) { Gap(10.dp); Chip(tr("Показать ещё", "Show more"), false, Modifier.fillMaxWidth()) { shown += 40 } }
        }
    }
}

/** Words for an earlier day that went unlogged (#9): the day, then the number. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun PastDay(st: Stats, onBack: () -> Unit) {
    val c = LocalContext.current.container; val p = K.pal
    var day by remember { mutableStateOf(st.today - 1) }
    var text by remember { mutableStateOf("") }
    var picking by remember { mutableStateOf(false) }
    val n = text.toIntOrNull() ?: 0
    val loc = if (app.keyling.domain.Lang.ru) java.util.Locale("ru") else java.util.Locale.UK
    fun short(d: Long) = LocalDate.ofEpochDay(d).let { it.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, loc).lowercase(loc).take(2) + " " + it.dayOfMonth }

    Text("‹ " + tr("Все записи", "All sittings"), style = T.smallB, color = p.acc, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onBack).padding(vertical = 6.dp))
    Gap(6.dp)
    Text(tr("Запись за прошлый день", "Log an earlier day"), style = T.h2, color = p.ink)
    Text(dayLabel(day, st.today) + (st.days[day]?.words?.takeIf { it > 0 }?.let { tr(" · уже записано ", " · already logged ") + words(it) } ?: ""), style = T.small, color = p.mute)
    Gap(12.dp)
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
        for (i in 1..6) { val d = st.today - i; Chip(if (i == 1) tr("Вчера", "Yesterday") else short(d), day == d) { day = d } }
        val other = day < st.today - 6
        Chip(if (other) fmtDay(day) else tr("Другой день…", "Another day…"), other) { picking = true }
    }
    Gap(14.dp)
    // as on today's card: the words added, or the book's total as it stood that evening (#18)
    var mode by remember { mutableIntStateOf(0) }
    app.keyling.ui.components.Tabs(listOf(tr("Прибавилось", "Added"), tr("Всего в книге", "Book total")), mode) { mode = it; text = "" }
    Gap(10.dp)
    val book = st.books.firstOrNull { it.id == st.s.book } ?: st.books.firstOrNull()
    val then = book?.let { b -> b.startWords + st.entries.filter { it.bookId == b.id && it.day <= day && it.kind in setOf("add", "sprint", "cut", "past") }.sumOf { it.words } } ?: 0
    if (mode == 0) {
        Text(tr("Слов", "Words"), style = T.small, color = p.mute)
        Gap(4.dp); NumField(text, "0", Modifier.fillMaxWidth()) { text = it }; Gap(10.dp)
        Text(tr("Слова засчитаются в тот день – в серию, календарь и графики. Буквицы за прошлые дни не начисляются.", "The words count for that day – the streak, the calendar and the charts. Earlier days pay no coins."),
            style = T.small, color = p.mute, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(p.surface2).padding(12.dp))
        Gap(14.dp)
        BigButton(tr("Записать", "Log"), enabled = n > 0) { c.write { addOnDay(day, n) }; onBack() }
    } else {
        Text(tr("Слов в книге к концу того дня", "Words in the book by the end of that day"), style = T.small, color = p.mute)
        Gap(4.dp); NumField(text, tr("Сейчас записано ${fmt(then)}", "Logged so far ${fmt(then)}"), Modifier.fillMaxWidth()) { text = it }; Gap(10.dp)
        val d = n - then
        Text(if (n > 0 && d != 0) (if (d > 0) tr("В тот день прибавится ${fmt(d)} слов.", "That day gains ${fmt(d)} words.") else tr("В тот день запишется сокращение на ${fmt(-d)} слов.", "That day gets a cut of ${fmt(-d)} words."))
                + tr(" Следующие дни останутся как были. Буквицы за прошлые дни не начисляются.", " Later days stay as they were. Earlier days pay no coins.")
            else tr("Введите итог из Word или Google Docs на тот вечер – Клавишка сама посчитает, сколько прибавилось в тот день.", "Type the total from Word or Google Docs as it was that evening – Keyling works out what that day added."),
            style = T.small, color = p.mute, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(p.surface2).padding(12.dp))
        Gap(14.dp)
        BigButton(tr("Учесть", "Count it"), enabled = n > 0 && d != 0) { c.write { setTotalOnDay(day, n) }; onBack() }
    }
    Spacer(Modifier.height(4.dp))
    if (picking) {
        val zone = java.time.ZoneOffset.UTC
        val state = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.ofEpochDay(day).atStartOfDay(zone).toInstant().toEpochMilli(),
            selectableDates = object : androidx.compose.material3.SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis / 86_400_000L < st.today
            })
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = { androidx.compose.material3.TextButton(onClick = { state.selectedDateMillis?.let { day = it / 86_400_000L }; picking = false }) { Text(tr("Выбрать", "Pick")) } },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { picking = false }) { Text(tr("Отмена", "Cancel")) } },
        ) { androidx.compose.material3.DatePicker(state) }
    }
}

/** One sitting: its number, the chapter mark, and a way to delete it. */
@Composable
private fun EntryEdit(st: Stats, e: Entry, onBack: () -> Unit) {
    val c = LocalContext.current.container; val p = K.pal
    val minutes = e.kind == "edit" || e.kind == "plan"; val hasNum = e.kind != "rest"; val canChapter = e.kind == "add" || e.kind == "sprint"
    var text by remember(e.id) { mutableStateOf((if (minutes) e.minutes else abs(e.words)).toString()) }
    var chapter by remember(e.id) { mutableStateOf(e.chapter) }
    var sure by remember(e.id) { mutableStateOf(false) }
    val n = text.toIntOrNull() ?: 0
    val fixed = when { minutes -> e.copy(minutes = n); e.kind == "cut" -> e.copy(words = -n); else -> e.copy(words = n) }.copy(chapter = chapter && canChapter)

    Text("‹ " + tr("Все записи", "All sittings"), style = T.smallB, color = p.acc, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onBack).padding(vertical = 6.dp))
    Gap(6.dp)
    Text(entryLine(e), style = T.h2, color = p.ink)
    Text(dayLabel(e.day, st.today) + ", " + clock(e.at) + (st.books.firstOrNull { it.id == e.bookId }?.let { " · " + it.title } ?: ""), style = T.small, color = p.mute)
    Gap(14.dp)
    if (hasNum) {
        Text(when { minutes -> tr("Минут правки", "Minutes of editing"); e.kind == "cut" -> tr("Убрано слов", "Words cut"); else -> tr("Слов", "Words") }, style = T.small, color = p.mute)
        Gap(4.dp); NumField(text, "0", Modifier.fillMaxWidth()) { text = it }; Gap(10.dp)
    }
    if (canChapter) { Chip("✓ " + tr("Глава закончена", "Chapter finished"), chapter) { chapter = !chapter }; Gap(10.dp) }
    Text(tr("Буквицы пересчитаются: за лишнее спишутся, за недостающее добавятся.", "Coins follow the fix: extra ones are taken back, missing ones added."),
        style = T.small, color = p.mute, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(p.surface2).padding(12.dp))
    Gap(14.dp)
    if (hasNum || canChapter) { BigButton(tr("Сохранить", "Save"), enabled = (!hasNum || n > 0) && fixed != e) { c.write { editEntry(e, fixed) }; onBack() }; Gap(10.dp) }
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { if (sure) { c.write { editEntry(e, null) }; onBack() } else sure = true }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
        Text(if (sure) tr("Нажмите ещё раз, чтобы удалить", "Tap again to delete") else tr("Удалить запись", "Delete this sitting"), style = T.bodyB, color = p.bad, textAlign = TextAlign.Center)
    }
    Spacer(Modifier.height(4.dp))
}
