# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.11.0] - 2026-12-18

### Added
- **Editing and planning sprints (#23):** the sprint sheet has «Writing», «Editing» and «Planning». Editing and planning run on time alone, timed or open-ended, with no ghost and no word count; at the end the minutes go down as editing or planning and earn coins.
- **More of the same on the desk (#22):** every bought mug, plant, lamp or charm has «+ one more»; «Also on the desk» lists the extras, each can be taken off and moved. Up to 12.
- **New things (#22):** an anglepoise lamp and a mushroom lamp, a cappuccino cup, a rubber duck, and a new «Bits» section: fountain pen, notebook, pencil cup, inkwell – any number of each.

### Changed
- **Real sizes (#22):** the sleeping cat and the banker's lamp are as big as they'd be next to a mug; the candle and the globe grew a little.
- **Shop cards:** every thing fills the same box on its card, so a pen and a lamp look alike in the shop.

<!-- tg
Спринты теперь бывают не только на слова: правка и план идут по времени, минуты записываются сами
На стол можно поставить несколько одинаковых вещей – хоть три кружки
Новые вещи: две лампы, чашка капучино, резиновая уточка и раздел «Мелочи» с ручкой, блокнотом, карандашами и чернильницей
Кот и лампа стали нормального размера
-->

## [1.10.0] - 2026-12-08

### Added
- **The book's total for an earlier day (#18):** «Log an earlier day» has «Added» and «Book total»; the total as it stood that evening puts the difference on that day, later days stay as they were.
- **Delete a book (#19):** at the bottom of «The book on the desk», asked twice; its entries go with it and another book takes the desk.

### Changed
- **A clearer average (#20, #21):** «words per writing day» in the totals now reads «average on a day you wrote».

<!-- tg
В записи за прошлый день можно ввести, сколько всего было в книге к вечеру, – Клавишка сама посчитает прибавку
Книгу можно удалить: внизу «Книги на столе», с переспросом
В итогах понятнее подписано среднее: «в среднем за день, когда писали»
-->

## [1.9.0] - 2026-12-04

### Added
- **The lamp (#13).** The sprint sheet has a «No limit – just light the lamp» choice: no timer and no ghost, Keyling only keeps the time. Write as long as it goes, then tap the clock and say how much came out; the lamp can also be put out without logging.
- **When a new day begins (#12).** Workshop → «A new day begins»: at midnight or at 1–5 am. Words written before that hour count for the day before, so the goal and the streak don't break in the middle of a night's writing.
- **Editing and planning on the week card (#17).** The shareable week shows the minutes of editing and planning under each day and in total, and a day of editing or planning keeps the streak like a rest day.

### Fixed
- **Writing past the bell (#16).** When a sprint is over the clock keeps going («+3:20 past the sprint»), and the words are counted against the whole time you wrote, or the sprint's own length if you pick it. Before, words logged half an hour into a 15-minute sprint were taken as written in 15 minutes and pushed the ghost out of reach.

<!-- tg
Лампа: сессия без таймера и призрака – пишете сколько пишется, в конце вписываете слова.
Если писали дольше спринта, время считается дальше, и призрак больше не убегает вперёд.
В Мастерской можно выбрать, во сколько начинается новый день – для тех, кто пишет за полночь.
В карточке недели теперь видны правка и планирование, а такие дни не обрывают серию.
-->

## [1.8.1] - 2026-11-29

### Fixed
- **The village from Google Play sees this app:** Lingvale installed from Google Play is signed with Google's key, and the bridge answered only the one from GitHub, so its house stood with "signed differently". Now both are answered.

<!-- tg
Lingvale из Google Play теперь видит это приложение: раньше дом в деревне стоял с пометкой «собран другим ключом».
-->

## [1.8.0] - 2026-11-29

### Added
- **Planning and research (#11).** The third tab of «What did you do?» is «No words» now: editing, or planning and research – a plot outline, notes, reading up. Logged in minutes and paid like editing; it counts in the time on the book and in the log.

### Changed
- **The ghost runs at your usual pace (#15).** Its speed is the average of your last five sprints, so one odd count no longer sets it out of reach for good; «Chase the record» in the sprint sheet brings back the best sprint. A sprint is now measured against the ghost it started with.

<!-- tg
Появилась запись «План и поиск»: план сюжета, заметки и поиск материала теперь тоже считаются работой над книгой
Призрак в спринтах бежит в вашем обычном темпе – по последним пяти спринтам, а за рекордом можно гнаться по желанию
-->

## [1.7.0] - 2026-11-22

### Added
- **An earlier day can be logged (#9):** «+ Log an earlier day» in «My log» – one of the last six days or any date from the calendar, and the words. They count for that day – the streak, the calendar and the charts – but pay no coins.
- **The last 7 days (#10):** in «Totals», a chart of the real days of the past week with their numbers, today among them.

### Changed
- The weekday chart says it's an average over all weeks (#10): its Thursday is every Thursday you wrote, not last Thursday.

<!-- tg
В «Моих записях» можно добавить слова за прошлый день – они попадут в серию и графики
В «Итогах» появился график последних 7 дней с настоящими числами по дням
График по дням недели теперь подписан как среднее за все недели
-->

## [1.6.0] - 2026-11-18

### Added
- **Lingvale can move Keyling to a new phone:** the village saves the backups of all the -ling apps into one file and loads them back on another phone. It is the same .keyling file the settings make, and Keyling loads it only when you confirm it in Lingvale.

### Fixed
- **A broken file no longer empties the desk:** loading a file that says it is Keyling's but has no settings inside cleared the books before failing. Now such a file is refused and nothing is touched.

<!-- tg
Lingvale теперь умеет переносить Клавишку на новый телефон: одна копия на все приложения семейства.
Испорченный файл копии больше не стирает книги – он просто не загрузится.
-->

## [1.5.0] - 2026-11-17

### Added
- **A book without a goal (#4):** the book sheet has «No goal – just count the words». Then the desk, the totals and the share card show the total and what the week added instead of a bar and a finish date.
- **Any daily goal (#5):** tap today's ring on the desk to set it – type any number or pick 300 to 2 000. In the settings it can be typed too, not only stepped by 100.
- **Words in the file at a sprint's start (#6):** type how many words the file had when the sprint began; at the end type how many it has now, and Keyling works out the difference. The next sprint offers the last count as its start, for sprints in a row in one file.
- **Keys clattering during a sprint (#8):** a switch in the sprint sheet plays your switch typing in bursts and pauses for the whole sprint, also while you write in another app. A notification shows the time left and can stop the sound.
- **Moving things in the workshop (#7):** on the desk preview in the workshop, hold a thing and drag it, as on the desk itself; «Put back» returns everything to its place. After buying a thing, a hint says how to move it.

<!-- tg
Цель для книги теперь можно не ставить: тогда Клавишка просто покажет, сколько всего написано и сколько прибавилось за неделю.
Дневную норму можно задать любым числом – нажмите на кольцо «сегодня» на столе.
В спринте можно вписать, сколько слов было в файле на старте, а разницу Клавишка посчитает сама. Ещё спринт может идти под стук клавиш, даже если вы пишете в другом приложении.
Вещи на столе теперь двигаются и в мастерской: удерживайте вещь и тяните.
-->

## [1.4.0] - 2026-11-16

### Added
- **Lingvale, the village of the pets from all our apps:** Keyling now has a small read-only bridge, so in Lingvale you can build the writing desk and its residents move in with their days. The bridge answers only Lingvale signed with our key; it changes nothing and nothing leaves the phone.

<!-- tg
Питомцы Keyling теперь могут жить в Lingvale – общей деревне наших приложений.
В Lingvale для них можно построить письменный стол, и жильцы переедут туда сами вместе со своими днями.
Данные остаются в Keyling: деревня их только читает.
-->

## [1.3.0] - 2026-11-13

- My log: every sitting by day, newest first. Tap one to fix its number, mark or unmark a finished chapter, or delete it; coins follow the fix. Open it from «My log ›» in the «What did you do?» sheet on the desk, or from Totals → Books.
- Fixed: the sprint timer and the ghost froze a few seconds in and only moved again after reopening the app. They now count down on their own.

<!-- tg
Новое: «Мои записи» – все записи по дням, любую можно исправить или удалить, буквицы пересчитаются
Открыть: «Мои записи ›» в окне «Что сделано?» на столе или Итоги → Книги
Исправлен таймер спринта: он больше не застывает через пару секунд
-->

## [1.2.0] - 2026-11-12

- Everything on the desk is drawn anew: the notebook, the sticky note, the eraser, all five mugs, the plants, the lamp, the cat, the candle and the globe. A photo on the plain mug now wraps round it.
- The desk and the residents' screen are three times finer: smooth wood and light, rounded keycaps with clear legends, and the residents drawn in much finer detail on the desk, at home and in the list.
- The keyboard on the residents' screen is the same as the one on the desk.
- The desk shows at once instead of after a dark pause.
- Fixed: a sprint stopped a few seconds in if you left the desk or switched to another app to write. It now keeps going, and asks how it went when you come back.

<!-- tg
Всё на столе нарисовано заново: блокнот, кружки, растения, лампа, кот, свеча и глобус
Стол и жители стали в три раза детальнее, пикселей почти не видно
Стол открывается сразу, без чёрного экрана
Исправлен спринт: он больше не слетает, если уйти со стола или писать в другом приложении
-->

## [1.1.0] - 2026-11-11

- All seven residents are drawn anew, and each one grows through four looks: baby, youngster, grown and ancient. Spacelet gathers letter tiles, the heron gets a monocle, the frog a crown, the snail a second suitcase.
- Residents blink and hop as they chew in their new looks, on the desk and at home under their keys.
- A new icon: Spacelet with its letter tile, on its own.

<!-- tg
Все семь жителей нарисованы заново
Теперь каждый растёт в четырёх обликах: малыш, подросток, взрослый, древний
Новая иконка: Пробельчик с буквой
-->

## [1.0.1] - 2026-11-10

- A new icon: a block of keycaps, with the dormouse peeking out from under a lifted one.

<!-- tg skip -->

## [1.0.0] - 2026-11-10

- A writing desk with a mechanical keyboard: log words (or the total from your editor), and letters fall onto the keys for the resident under the space bar.
- Seven key residents – a dormouse, a heron, an eraser, a frog, an inchworm, an owl and a snail – each fed by its own part of writing: words, chapters, editing, sprints, the plan, nights and days off. Levels, stages and an ability while it lives on the desk.
- Sprints against your best-sprint ghost, typo bugs to catch, dust after a week away.
- Totals: a year goal with pace and forecast, a writing calendar, books, records, a road of milestones and nearly forty awards.
- Share cards for the year, month, week, book, streak, calendar, records, a resident or an award, with a preview.
- The workshop: coins buy desk things (try them on first; make a mug from your photo), keycap sets that wear with use and three recorded switch sounds. Things on the desk can be moved.
- Light and dark themes, English and Russian, words or characters, several books, moving progress to another phone. No ads, no account, offline.

<!-- tg
Клавишка – для тех, кто пишет книги, рассказы или диплом. Записывайте, сколько написали, и жители клавиатуры будут есть ваши слова и расти.
Семь жителей под клавишами, у каждого своя еда и своя способность на столе. Спринты с призраком, цель на год, рекорды, награды и открытки со статистикой.
Стол обставляется за буквицы, вещи можно двигать, а клавиши щёлкают звуками настоящих переключателей.
-->
