package app.keyling.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.keyling.container
import app.keyling.data.Book
import app.keyling.data.Settings
import app.keyling.domain.PERSONAS
import app.keyling.domain.GHOST_OF
import app.keyling.domain.Stats
import app.keyling.domain.fmt
import app.keyling.domain.tr
import app.keyling.ui.components.Click
import app.keyling.ui.components.Gap
import app.keyling.ui.components.Keycap
import app.keyling.ui.components.Tabs
import app.keyling.ui.theme.K
import app.keyling.ui.theme.T
import kotlin.math.max
import kotlin.math.min
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import app.keyling.domain.words
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sheet(onClose: () -> Unit, content: @Composable () -> Unit) {
    val p = K.pal
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = p.surface,
        dragHandle = { Box(Modifier.padding(top = 10.dp, bottom = 6.dp).size(40.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(p.dim)) }) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(bottom = 22.dp).navigationBarsPadding()) { content() }
    }
}

@Composable
fun NumField(value: String, hint: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    val p = K.pal
    Box(modifier.clip(RoundedCornerShape(12.dp)).background(p.bg).border(1.dp, p.line, RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 13.dp)) {
        if (value.isEmpty()) Text(hint, style = T.body, color = p.mute)
        BasicTextField(value, { v -> onChange(v.filter { it.isDigit() }.take(7)) }, textStyle = T.body.copy(color = p.ink), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), cursorBrush = SolidColor(p.acc), modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun TextField1(value: String, hint: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    val p = K.pal
    Box(modifier.clip(RoundedCornerShape(12.dp)).background(p.bg).border(1.dp, p.line, RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 13.dp)) {
        if (value.isEmpty()) Text(hint, style = T.body, color = p.mute)
        BasicTextField(value, { onChange(it.take(60)) }, textStyle = T.body.copy(color = p.ink), singleLine = true, cursorBrush = SolidColor(p.acc), modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun Chip(text: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = K.pal; val c = LocalContext.current.container
    Text(text, style = T.body, color = if (on) p.acc else p.ink, modifier = modifier.clip(RoundedCornerShape(12.dp)).background(if (on) p.accSoft else p.surface2)
        .border(1.dp, if (on) p.acc else p.surface2, RoundedCornerShape(12.dp)).clickable { c.sound.click(Click.sw); onClick() }.padding(horizontal = 12.dp, vertical = 9.dp))
}

@Composable
fun BigButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val p = K.pal
    Keycap(modifier.fillMaxWidth().height(54.dp), accent = enabled, key = "enter", onClick = { if (enabled) onClick() }) { Text(text, style = T.btn, color = if (enabled) p.xLeg else p.mute) }
}

/** Logging a sitting: words added, the manuscript's total now, or minutes of editing. */
@Composable
fun WriteSheet(st: Stats, s: Settings, start: Int, chapterPre: Boolean = false, onLog: (() -> Unit)? = null, onClose: () -> Unit, onDone: (Int, String) -> Unit) {
    val c = LocalContext.current.container; val p = K.pal
    var mode by remember { mutableIntStateOf(start) }
    var plan by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    var chapter by remember { mutableStateOf(chapterPre) }
    val n = text.toIntOrNull() ?: 0
    val book = st.books.firstOrNull { it.id == s.book } ?: st.books.firstOrNull()
    val bookWords = book?.let { st.bookWords(it) } ?: 0
    Sheet(onClose) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Что сделано?", "What did you do?"), style = T.h2, color = p.ink, modifier = Modifier.weight(1f))
            if (onLog != null) Text(tr("Мои записи ›", "My log ›"), style = T.smallB, color = p.acc, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onLog).padding(horizontal = 6.dp, vertical = 6.dp))
        }
        Gap(12.dp)
        Tabs(listOf(tr("Прибавилось", "Added"), tr("Всего в книге", "Book total"), tr("Без слов", "No words")), mode) { mode = it; text = "" }
        Gap(14.dp)
        when (mode) {
            0 -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { for (v in listOf(100, 250, 500, 1000)) Chip("+$v", n == v, Modifier.weight(1f)) { text = v.toString() } }
                Gap(10.dp); NumField(text, tr("Своё число слов", "Your own number"), Modifier.fillMaxWidth()) { text = it }
                Gap(10.dp); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip("✓ " + tr("Глава закончена", "Chapter finished"), chapter) { chapter = !chapter }
                    Chip(tr("Сегодня выходной", "Day off today"), false) { c.write { restDay() }; onDone(0, PERSONAS.getValue("esc").line(0)); onClose() } }
                Gap(12.dp)
                val after = st.todayWords + n; val left = app.keyling.domain.Ability.normAt(s.pet, s.norm) - after
                Text(if (n > 0) tr("Станет ${fmt(bookWords + n)} слов в книге · ", "The book will have ${fmt(bookWords + n)} words · ") +
                        (if (left > 0) tr("до нормы ещё ${fmt(left)}", "${fmt(left)} to today's goal") else tr("норма выполнена", "goal reached")) + " · +${app.keyling.domain.Ability.wordCoins(s.pet, n, "add", java.time.LocalTime.now().hour) + (if (chapter) app.keyling.domain.Ability.chapterCoins(s.pet) else 0)} " + tr("буквиц", "coins")
                    else tr("Сегодня ${fmt(st.todayWords)} из ${fmt(s.norm)} · буквица за каждые 25 слов", "Today ${fmt(st.todayWords)} of ${fmt(s.norm)} · a coin for every 25 words"),
                    style = T.small, color = p.mute, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(p.surface2).padding(12.dp))
                Gap(14.dp)
                BigButton(tr("Скормить", "Feed it"), enabled = n > 0) { c.write { addWords(n, chapter) }
                    onDone(n, if (chapter) PERSONAS.getValue("enter").line(0) else PERSONAS.getValue(s.pet).line(Random.nextInt(9))); onClose() }
            }
            1 -> {
                NumField(text, tr("Например, ${fmt(bookWords + 640)}", "For example ${fmt(bookWords + 640)}"), Modifier.fillMaxWidth()) { text = it }
                Gap(8.dp); Text(tr("Посмотрите счётчик в Word или Google Docs и введите итог – Клавишка сама посчитает, сколько прибавилось.",
                    "Look at the counter in Word or Google Docs and type the total – Keyling works out what's new."), style = T.small, color = p.mute)
                Gap(14.dp)
                BigButton(tr("Учесть", "Count it"), enabled = n > 0) { val d = n - bookWords
                    c.write { setTotal(n) }
                    onDone(max(0, d), if (d < 0) PERSONAS.getValue("bksp").line(0) else if (d == 0) tr("Ничего не прибавилось. Бывает!", "Nothing new. It happens!") else PERSONAS.getValue(s.pet).line(Random.nextInt(9))); onClose() }
            }
            else -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { for ((v, l) in listOf(15 to "15 мин", 30 to "30 мин", 60 to tr("1 час", "1 h"), 120 to tr("2 часа", "2 h")))
                    Chip(if (v < 60) tr(l, "$v min") else l, n == v, Modifier.weight(1f)) { text = v.toString() } }
                // what the time went on: editing, or planning and research – a plan, notes, reading up (#11)
                Gap(10.dp); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip(tr("Правка", "Editing"), !plan, Modifier.weight(1f)) { plan = false }
                    Chip(tr("План и поиск", "Planning, research"), plan, Modifier.weight(1f)) { plan = true }
                }
                Gap(10.dp); Text(if (plan) tr("План сюжета, заметки, поиск материала – тоже работа над книгой. Кормит Затирыша, как и правка.", "A plot outline, notes, research – work on the book too. It feeds Erasel, like editing.")
                    else tr("Правка кормит Затирыша: слов не прибавляется, но работа идёт.", "Editing feeds Erasel: no new words, but the work goes on."), style = T.small, color = p.mute)
                Gap(14.dp)
                BigButton(if (plan) tr("Записать", "Log it") else tr("Записать правку", "Log editing"), enabled = n > 0) { c.write { logEdit(n, if (plan) "plan" else "edit") }; onDone(0, PERSONAS.getValue("bksp").line(2)); onClose() }
            }
        }
    }
}

@Composable
fun SprintStart(s: Settings, ghost: Int, onClose: () -> Unit, onGo: (Int, Int, Boolean, String) -> Unit) {
    val c = LocalContext.current.container
    val p = K.pal; var m by remember { mutableIntStateOf(15) }
    var from by remember { mutableStateOf(if (s.lastFile > 0) s.lastFile.toString() else "") }
    var sound by remember { mutableStateOf(s.sprintSound) }
    // what the sprint is for (#23): new text counts words; editing and planning count only minutes
    var kind by remember { mutableStateOf(s.sprintKind) }
    val timeOnly = kind != "write"
    Sheet(onClose) {
        Text(tr("Спринт", "Sprint"), style = T.h2, color = p.ink); Gap(10.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(tr("Текст", "Writing"), kind == "write", Modifier.weight(1f)) { kind = "write" }
            Chip(tr("Правка", "Editing"), kind == "edit", Modifier.weight(1f)) { kind = "edit" }
            Chip(tr("План", "Planning"), kind == "plan", Modifier.weight(1f)) { kind = "plan" }
        }
        Gap(10.dp)
        if (timeOnly) Text(if (kind == "edit") tr("Правьте, вычитывайте, переписывайте – слова считать не нужно. Клавишка засечёт время, а минуты пойдут в правку, как будто вы записали её вручную.",
                "Edit, proofread, rewrite – no words to count. Keyling keeps time, and the minutes go down as editing, just as if you logged it by hand.")
            else tr("План, заметки, поиск материала – слова считать не нужно. Клавишка засечёт время, а минуты пойдут в план и поиск.",
                "Outlining, notes, research – no words to count. Keyling keeps time, and the minutes go down as planning."), style = T.body, color = p.mute)
        else Text(if (m == 0) tr("Пишите где удобно, Клавишка засечёт время.", "Write wherever you like, Keyling keeps time.")
            else if (s.ghostBest) tr("Пишите где удобно, Клавишка засечёт время. Призрак – это ваш лучший спринт: попробуйте его обогнать.",
                "Write wherever you like, Keyling keeps time. The ghost is your best sprint: try to beat it.")
            else tr("Пишите где удобно, Клавишка засечёт время. Призрак пишет в вашем обычном темпе – по последним $GHOST_OF спринтам: попробуйте его обогнать.",
                "Write wherever you like, Keyling keeps time. The ghost writes at your usual pace – your last $GHOST_OF sprints: try to beat it."), style = T.body, color = p.mute)
        Gap(14.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { for (v in listOf(10, 15, 25, 45)) Chip(tr("$v мин", "$v min"), m == v, Modifier.weight(1f)) { m = v } }
        Gap(8.dp)
        // the lamp (#13): no limit, no ghost – light it, write, and say how much when you're done
        Chip("🕯 " + tr("Без срока – просто зажечь лампу", "No limit – just light the lamp"), m == 0, Modifier.fillMaxWidth()) { m = 0 }
        Gap(10.dp)
        if (timeOnly) { if (m == 0) Text(tr("Без таймера: когда закончите, нажмите на часы – Клавишка запишет, сколько прошло.", "No timer: when you're done, tap the clock and Keyling logs how long it was."), style = T.small, color = p.mute) }
        else if (m == 0) Text(tr("Ни таймера, ни призрака: пишите сколько пишется, а когда закончите, нажмите на часы и впишите, сколько вышло. Время Клавишка засечёт сама.",
            "No timer, no ghost: write as long as it goes, then tap the clock and say how much came out. Keyling keeps the time."), style = T.small, color = p.mute)
        else Text(if (ghost > 0) tr("Призрак пишет ${ghost / 10} слов в минуту – это ${ghost * m / 10} слов за $m минут.", "The ghost writes ${ghost / 10} words a minute: ${ghost * m / 10} in $m minutes.")
            else tr("Первый спринт задаст призрака.", "Your first sprint sets the ghost."), style = T.small, color = p.mute)
        // the record instead, for those who'd rather chase it (#15)
        if (!timeOnly && s.bestSprint > 0 && m > 0) Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { c.write { settings.update { it.copy(ghostBest = !it.ghostBest) } } }.padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text((if (s.ghostBest) "☑ " else "☐ ") + tr("Гнаться за рекордом (${s.bestSprint / 10} слов/мин)", "Chase the record (${s.bestSprint / 10} wpm)"), style = T.small, color = p.ink)
        }
        if (!timeOnly) {
            Gap(14.dp)
            Text(tr("Сейчас в файле, слов", "Words in the file now"), style = T.small, color = p.mute); Gap(4.dp)
            NumField(from, "0", Modifier.fillMaxWidth()) { from = it }
            Gap(4.dp)
            Text(tr("Можно не заполнять. Если вписать, в конце хватит ввести, сколько стало, – разницу Клавишка посчитает сама.",
                "Optional. If you fill it in, at the end just type how many there are – Keyling works out the difference."), style = T.tiny, color = p.mute)
        }
        Gap(12.dp)
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { sound = !sound }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tr("Стук клавиш, пока идёт время", "Keys clattering while the clock runs"), style = T.bodyB, color = p.ink)
                Text(tr("Играет и когда пишете в другом приложении", "Plays while you write in another app too"), style = T.small, color = p.mute)
            }
            KSwitch(sound) { sound = it }
        }
        Gap(14.dp); BigButton(if (m == 0 && !timeOnly) tr("Зажечь лампу", "Light the lamp") else tr("Начать", "Start")) {
            c.write { settings.update { it.copy(sprintKind = kind) } }
            onGo(m, if (timeOnly) 0 else from.toIntOrNull()?.coerceAtLeast(0) ?: 0, sound, kind) }
    }
}

@Composable
fun SprintEnd(s: Settings, sp: Sprint?, onClose: () -> Unit, onDone: (String) -> Unit) {
    val c = LocalContext.current.container; val p = K.pal; var text by remember { mutableStateOf("") }
    // the clock goes on while the sheet is open: one often finishes the sentence first
    var tick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { kotlinx.coroutines.delay(5_000); tick = System.currentTimeMillis() } }
    val planned = sp?.minutes ?: 15
    val elapsed = sp?.let { max(1, ((tick - it.startAt) / 60_000L).toInt()) } ?: 15
    val lamp = sp?.lamp == true
    // written on past the bell (#16): count the whole time, unless the phone just lay there for hours
    val over = !lamp && elapsed > planned
    var whole by remember { mutableStateOf<Boolean?>(null) }
    val useWhole = whole ?: (elapsed <= planned * 3)
    val minutes = when { lamp -> elapsed; over && useWhole -> elapsed; else -> min(elapsed, planned) }
    val from = s.sprintFrom
    val typed = text.toIntOrNull() ?: 0
    // with a start count, the field holds the file's words now and the sprint is the difference
    val n = if (from > 0) typed - from else typed
    if (sp?.timeOnly == true) { TimeSprintEnd(sp, planned, elapsed, onClose, onDone); return }
    Sheet(onClose) {
        Text(if (from > 0) tr("Сколько слов в файле сейчас?", "How many words in the file now?") else if (lamp) tr("Сколько написано при лампе?", "How much did you write by the lamp?")
            else tr("Сколько написано за спринт?", "How much did you write?"), style = T.h2, color = p.ink); Gap(12.dp)
        if (over) {
            Text(tr("Спринт был на $planned мин, а прошло уже $elapsed. Сколько времени вы писали?", "The sprint was $planned min, and $elapsed have gone by. How long did you write?"), style = T.small, color = p.mute)
            Gap(8.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip(tr("$elapsed мин – всё время", "$elapsed min – all of it"), useWhole, Modifier.weight(1f)) { whole = true }
                Chip(tr("$planned мин", "$planned min"), !useWhole, Modifier.weight(1f)) { whole = false }
            }
            Gap(10.dp)
        }
        NumField(text, if (from > 0) tr("Было ${fmt(from)}", "Was ${fmt(from)}") else tr("Слов за $minutes мин", "Words in $minutes min"), Modifier.fillMaxWidth()) { text = it }
        if (from > 0 && text.isNotEmpty()) {
            Gap(6.dp)
            Text(if (n > 0) tr("Написано за спринт: ${fmt(n)}", "Written in the sprint: ${fmt(n)}") else tr("Это не больше, чем было на старте (${fmt(from)})", "That's no more than at the start (${fmt(from)})"),
                style = T.bodyB, color = if (n > 0) p.acc else p.mute)
        }
        Gap(14.dp)
        BigButton(tr("Готово", "Done"), enabled = n > 0) {
            if (lamp) {
                c.write { settings.update { it.copy(sprintEnds = 0, sprintFrom = 0, sprintAt = 0, lastFile = if (from > 0) typed else 0) }; addWords(n, minutes = minutes) }
                app.keyling.ui.SprintSound.stop(c.app)
                onDone(tr("Лампа погашена: ${words(n)} за $minutes мин.", "The lamp is out: ${words(n)} in $minutes min.")); onClose(); return@BigButton
            }
            // against the ghost this sprint ran with (#15), not the record
            val pace = if (s.sprintGhost > 0) s.sprintGhost else s.bestSprint
            val wpm10 = n * 10 / minutes; val ghost = pace * minutes / 10; val won = s.bestSprint > 0 && n > ghost
            c.write { settings.update { it.copy(sprints = it.sprints + 1, bestSprint = max(it.bestSprint, wpm10), ghostWins = it.ghostWins + if (won) 1 else 0, sprintEnds = 0,
                lastFile = if (from > 0) typed else 0, sprintFrom = 0, sprintAt = 0) }; addWords(n, kind = "sprint", minutes = minutes) }
            app.keyling.ui.SprintSound.stop(c.app)
            onDone(if (won) tr("Призрак обогнан на ${n - ghost} слов! Горлан поёт.", "You beat the ghost by ${n - ghost} words! Shouter sings.") else if (s.bestSprint == 0) tr("Призрак родился. Теперь есть кого догонять.", "The ghost is born. Now there's someone to chase.")
                else tr("Призрак был на ${ghost - n} слов впереди. В следующий раз!", "The ghost was ${ghost - n} words ahead. Next time!"))
            onClose()
        }
        if (lamp) {
            Gap(6.dp)
            Text(tr("Погасить без записи", "Put it out without logging"), style = T.bodyB, color = p.mute, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                c.write { settings.update { it.copy(sprintEnds = 0, sprintFrom = 0, sprintAt = 0) } }; app.keyling.ui.SprintSound.stop(c.app); onClose() }.padding(vertical = 10.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

/** The end of an editing or planning sprint (#23): only the minutes, which go down as editing or planning. */
@Composable
private fun TimeSprintEnd(sp: Sprint, planned: Int, elapsed: Int, onClose: () -> Unit, onDone: (String) -> Unit) {
    val c = LocalContext.current.container; val p = K.pal
    val over = !sp.lamp && elapsed > planned
    var whole by remember { mutableStateOf<Boolean?>(null) }
    val useWhole = whole ?: (elapsed <= planned * 3)
    val minutes = when { sp.lamp -> elapsed; over && useWhole -> elapsed; else -> min(elapsed, planned) }
    val plan = sp.kind == "plan"
    Sheet(onClose) {
        Text(if (plan) tr("План и поиск: $minutes мин", "Planning: $minutes min") else tr("Правка: $minutes мин", "Editing: $minutes min"), style = T.h2, color = p.ink); Gap(12.dp)
        if (over) {
            Text(tr("Срок был $planned мин, а прошло уже $elapsed. Сколько времени вы работали?", "It was set for $planned min, and $elapsed have gone by. How long did you work?"), style = T.small, color = p.mute)
            Gap(8.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip(tr("$elapsed мин – всё время", "$elapsed min – all of it"), useWhole, Modifier.weight(1f)) { whole = true }
                Chip(tr("$planned мин", "$planned min"), !useWhole, Modifier.weight(1f)) { whole = false }
            }
            Gap(10.dp)
        } else {
            Text(tr("Минуты запишутся в книгу и принесут буквицы, как правка, записанная вручную.", "The minutes go down for the book and earn coins, like editing logged by hand."), style = T.small, color = p.mute)
            Gap(10.dp)
        }
        BigButton(tr("Записать", "Log it")) {
            c.write { settings.update { it.copy(sprintEnds = 0, sprintFrom = 0, sprintAt = 0) }; logEdit(minutes, if (plan) "plan" else "edit") }
            app.keyling.ui.SprintSound.stop(c.app)
            onDone(if (plan) tr("План записан: $minutes мин. Отступ доволен.", "Planning logged: $minutes min. Indent is pleased.") else tr("Правка записана: $minutes мин. Затирыш сыт.", "Editing logged: $minutes min. Eraser is full."))
            onClose()
        }
        Gap(6.dp)
        Text(tr("Закончить без записи", "Stop without logging"), style = T.bodyB, color = p.mute, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
            c.write { settings.update { it.copy(sprintEnds = 0, sprintFrom = 0, sprintAt = 0) } }; app.keyling.ui.SprintSound.stop(c.app); onClose() }.padding(vertical = 10.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

/** The daily goal: any number, or one of the usual ones. */
@Composable
fun NormSheet(s: Settings, onClose: () -> Unit) {
    val c = LocalContext.current.container; val p = K.pal
    var text by remember { mutableStateOf(s.norm.toString()) }
    Sheet(onClose) {
        Text(tr("Дневная норма", "Daily goal"), style = T.h2, color = p.ink); Gap(6.dp)
        Text(tr("Сколько слов в день вы хотите писать. За выполненную норму – 20 буквиц.", "How many words a day you want to write. The goal reached brings 20 coins."), style = T.body, color = p.mute)
        Gap(12.dp)
        NumField(text, "800", Modifier.fillMaxWidth()) { text = it }
        Gap(10.dp)
        for (row in listOf(listOf(300, 500, 800), listOf(1000, 1500, 2000))) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { for (v in row) Chip(fmt(v), text == v.toString(), Modifier.weight(1f)) { text = v.toString() } }
            Gap(8.dp)
        }
        Gap(6.dp)
        val v = text.toIntOrNull() ?: 0
        BigButton(tr("Сохранить", "Save"), enabled = v in 50..20000) { c.write { settings.update { it.copy(norm = v) }; reconcile(0, false, false) }; onClose() }
    }
}

/** The book on the desk: its name, goal, plan; switch to another, start a new one, finish the draft. */
@Composable
fun BookSheet(st: Stats, s: Settings, onClose: () -> Unit) {
    val c = LocalContext.current.container; val p = K.pal
    val book = st.books.firstOrNull { it.id == s.book } ?: st.books.firstOrNull()
    var title by remember(book?.id) { mutableStateOf(book?.title ?: "") }
    var goal by remember(book?.id) { mutableStateOf((book?.goal ?: 80000).takeIf { it > 0 }?.toString() ?: "80000") }
    var noGoal by remember(book?.id) { mutableStateOf(book?.goal == 0) }
    var planned by remember(book?.id) { mutableStateOf((book?.planned ?: 0).takeIf { it > 0 }?.toString() ?: "") }
    var start by remember { mutableStateOf("") }
    Sheet(onClose) {
        Text(tr("Книга на столе", "The book on the desk"), style = T.h2, color = p.ink); Gap(12.dp)
        TextField1(title, tr("Название", "Title"), Modifier.fillMaxWidth()) { title = it }; Gap(8.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) { Text(tr("Цель, слов", "Goal, words"), style = T.small, color = p.mute); Gap(4.dp)
                if (noGoal) Text(tr("без цели", "no goal"), style = T.body, color = p.mute, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(p.surface2).padding(horizontal = 14.dp, vertical = 13.dp))
                else NumField(goal, "80000", Modifier.fillMaxWidth()) { goal = it } }
            Column(Modifier.weight(1f)) { Text(tr("Глав в плане", "Planned chapters"), style = T.small, color = p.mute); Gap(4.dp); NumField(planned, "0", Modifier.fillMaxWidth()) { planned = it } }
        }
        Gap(8.dp)
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { noGoal = !noGoal }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tr("Без цели – просто считать слова", "No goal – just count the words"), style = T.bodyB, color = p.ink)
                Text(tr("Вместо полосы будет видно, сколько всего написано и сколько прибавилось за неделю", "Instead of a bar you'll see the total and what the week added"), style = T.small, color = p.mute)
            }
            KSwitch(noGoal) { noGoal = it }
        }
        Gap(8.dp); Text(tr("Написано до Клавишки (слов) – учтётся в книге, но жителей не накормит", "Written before Keyling (words) – counts for the book, feeds nobody"), style = T.small, color = p.mute)
        Gap(4.dp); NumField(start, "0", Modifier.fillMaxWidth()) { start = it }
        Gap(14.dp)
        BigButton(tr("Сохранить", "Save"), enabled = title.isNotBlank()) {
            c.write {
                val b = book ?: return@write
                dao.update(b.copy(title = title.trim(), goal = if (noGoal) 0 else goal.toIntOrNull()?.coerceAtLeast(1000) ?: b.goal.takeIf { it > 0 } ?: 80000, planned = planned.toIntOrNull() ?: 0, startWords = b.startWords + (start.toIntOrNull() ?: 0)))
                reconcile(0, false, false)
            }; onClose()
        }
        Gap(18.dp)
        Text(tr("Другие книги", "Other books"), style = T.sec, color = p.mute); Gap(6.dp)
        for (b in st.books.filter { it.id != book?.id }) Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { c.write { settings.update { it.copy(book = b.id) } }; onClose() }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(26.dp, 34.dp).clip(RoundedCornerShape(3.dp)).background(COVERS[b.color % COVERS.size]))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Text(b.title, style = T.bodyB, color = p.ink); Text("${fmt(st.bookWords(b))} ${tr("слов", "words")} · " + statusName(b.status), style = T.small, color = p.mute) }
        }
        Gap(8.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("+ " + tr("Новая книга", "New book"), false, Modifier.weight(1f)) { c.write { val id = dao.insert(Book(title = tr("Новая книга", "New book"), created = today(), color = st.books.size)); settings.update { it.copy(book = id) } }; onClose() }
            if (book != null && book.status != "done") Chip("✓ " + tr("Черновик дописан", "Draft finished"), false, Modifier.weight(1f)) {
                c.write { dao.update(book.copy(status = "done", finished = today())); reconcile(100, false, false); news.tryEmit(tr("Конец! Книга переплетена · +100 буквиц", "The End! The book is bound · +100 coins")) }; onClose() }
            else if (book != null) Chip(tr("Новая редакция", "New draft"), false, Modifier.weight(1f)) { c.write { dao.update(book.copy(status = "active", drafts = book.drafts + 1, finished = 0)); reconcile(0, false, false) }; onClose() }
        }
        // a book can go for good (#19), asked twice: its words leave the totals with it
        if (book != null) {
            var sure by remember(book.id) { mutableStateOf(false) }
            Gap(18.dp)
            if (!sure) Text(tr("Удалить эту книгу…", "Delete this book…"), style = T.small, color = p.mute,
                modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { sure = true }.padding(vertical = 8.dp))
            else {
                Text(tr("Удалить «%s» вместе со всеми записями? Её слова уйдут и из итогов. Вернуть не получится.", "Delete “%s” with all its entries? Its words leave the totals too. This can't be undone.").format(book.title), style = T.small, color = p.ink)
                Gap(8.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip(tr("Оставить", "Keep it"), false, Modifier.weight(1f)) { sure = false }
                    Chip(tr("Удалить", "Delete"), false, Modifier.weight(1f)) {
                        c.write {
                            dao.deleteEntriesOf(book.id); dao.deleteBook(book.id)
                            val next = dao.bookList().let { all -> all.firstOrNull { it.status == "active" } ?: all.firstOrNull() }
                            if (next != null) settings.update { it.copy(book = next.id) } else currentBook()
                            reconcile(0, false, false)
                        }; onClose()
                    }
                }
            }
        }
    }
}

val COVERS = listOf(androidx.compose.ui.graphics.Color(0xFF2F4F8F), androidx.compose.ui.graphics.Color(0xFF3F7A6A), androidx.compose.ui.graphics.Color(0xFF7A4A8A),
    androidx.compose.ui.graphics.Color(0xFFB0583A), androidx.compose.ui.graphics.Color(0xFFC8913A), androidx.compose.ui.graphics.Color(0xFF4A5560))
fun statusName(s: String) = when (s) { "done" -> tr("дописана", "finished"); "paused" -> tr("на паузе", "paused"); else -> tr("в работе", "in progress") }

/** A switch in the app's own colours: clearly off (grey) or on (the accent). */
@Composable
fun KSwitch(on: Boolean, onChange: (Boolean) -> Unit) {
    val p = K.pal
    androidx.compose.material3.Switch(on, onChange, colors = androidx.compose.material3.SwitchDefaults.colors(
        checkedThumbColor = androidx.compose.ui.graphics.Color.White, checkedTrackColor = p.acc,
        uncheckedThumbColor = p.mute, uncheckedTrackColor = p.surface2, uncheckedBorderColor = p.line))
}
