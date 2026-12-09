package com.example.data.local

import com.example.data.model.DifficultyLevel.BASIS
import com.example.data.model.DifficultyLevel.MEISTER
import com.example.data.model.DifficultyLevel.WERKSTATT
import com.example.data.model.ProcessStage.STAGE_5
import com.example.data.model.TermTag.MATERIAL
import com.example.data.model.TermTag.PRACTICE
import com.example.data.model.TermTag.PRODUCT
import com.example.data.model.TermTag.TOOL
import com.example.data.model.WordEntity
import com.example.data.model.WordType.DAS
import com.example.data.model.WordType.DER
import com.example.data.model.WordType.DIE

/**
 * Stage 5: Оклейка и авто (Folierung & Verklebung).
 */
internal object SeedStage5 {
    fun words(nowMillis: Long): List<WordEntity> = listOf(
        // ==================== EXISTING NOUNS (6) ====================
        SeedHelpers.noun(
            german = "Rakel", type = DIE, plural = "Pl: -n",
            ru = "ракель", stage = STAGE_5, tag = TOOL, difficulty = BASIS,
            exDe = "Nimm die Filzrakel, damit die Folie nicht verkratzt.",
            exRu = "Возьми фетровый ракель, чтобы не поцарапать плёнку.",
            workshop = "Filzrakel / Squeegee", breakdown = "die Rakel (простое слово)",
            schematic = "rakel", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Heißluftpistole", type = DIE, plural = "Pl: -n",
            ru = "строительный фен", stage = STAGE_5, tag = TOOL, difficulty = BASIS,
            exDe = "Erwärme die Folie leicht mit der Heißluftpistole.",
            exRu = "Слегка прогрей плёнку строительным феном.",
            workshop = "Heißluftfön / Steinel", breakdown = "heiß + Luft + die Pistole",
            schematic = "heissluftpistole", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Selbstklebefolie", type = DIE, plural = "Pl: -n",
            ru = "самоклеящаяся плёнка", stage = STAGE_5, tag = MATERIAL, difficulty = BASIS,
            exDe = "Diese Selbstklebefolie ist für den Außenbereich geeignet.",
            exRu = "Эта самоклеящаяся плёнка подходит для улицы.",
            workshop = "Oracal / Plotterfolie", breakdown = "selbst + kleben + die Folie",
            schematic = "selbstklebefolie", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Nassverklebung", type = DIE, plural = "Pl: -en",
            ru = "оклейка «на мокрую» (на мыльный раствор)", stage = STAGE_5, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Bei großen Glasflächen nutzen wir die Nassverklebung gegen Luftblasen.",
            exRu = "На больших стёклах мы клеим на мокрую, чтобы избежать пузырей.",
            workshop = "Nasskleben", breakdown = "nass + die Verklebung (-ung → всегда die)",
            schematic = "rakel", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Untergrund", type = DER, plural = "Pl: Untergründe",
            ru = "основание / поверхность (под оклейку или монтаж)", stage = STAGE_5, tag = PRACTICE, difficulty = BASIS,
            exDe = "Der Untergrund muss staubfrei, trocken und absolut fettfrei sein.",
            exRu = "Поверхность должна быть без пыли, сухой и абсолютно обезжиренной.",
            workshop = "Klebefläche / Wandaufbau", breakdown = "unter + der Grund",
            schematic = "car_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Kantenversiegelung", type = DIE, plural = "Pl: -en",
            ru = "герметизация краёв плёнки (краевой праймер/лак)", stage = STAGE_5, tag = MATERIAL, difficulty = MEISTER,
            exDe = "Bei Boots- oder LKW-Folierung tragen wir an den Stößen Kantenversiegelung auf.",
            exRu = "При оклейке лодок или грузовиков мы наносим герметик краёв на стыки.",
            workshop = "Edge Sealer / Kantenlack", breakdown = "Kante + -n- + die Versiegelung (-ung → die)",
            schematic = "car_wrap", nowMillis = nowMillis
        ),

        // ==================== NEW NOUNS (25) ====================
        SeedHelpers.noun(
            german = "Sicke", type = DIE, plural = "Pl: -n",
            ru = "выштамповка / углубление кузова фургона", stage = STAGE_5, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "In tiefe Sicken kleben wir nur gegossene 3D-Folie und tempern sie danach bei 90 Grad.",
            exRu = "В глубокие выштамповки мы клеим только литую 3D-плёнку и затем прогреваем при 90°C.",
            workshop = "Vertiefung / Fahrzeugsicke", breakdown = "die Sicke (-e → die)",
            schematic = "car_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Schneideband", type = DAS, plural = "Pl: Schneidebänder",
            ru = "нить для резки плёнки на кузове (Knifeless Tape)", stage = STAGE_5, tag = TOOL, difficulty = MEISTER,
            exDe = "Mit dem Schneideband schneiden wir die Folie direkt auf dem Autolack ohne Messer.",
            exRu = "Режущей нитью мы режем плёнку прямо на лаке авто без ножа.",
            workshop = "Knifeless Tape / 3M Design Line", breakdown = "schneiden + das Band (→ das!)",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Infrarot-Thermometer", type = DAS, plural = "Pl: -",
            ru = "пирометр / бесконтактный термометр (для контроля 90°C)", stage = STAGE_5, tag = TOOL, difficulty = MEISTER,
            exDe = "Prüf beim Tempern mit dem Infrarot-Thermometer, dass die Folie 90 Grad erreicht.",
            exRu = "Проверь при прогреве пирометром, чтобы плёнка достигла 90 градусов.",
            workshop = "IR-Thermometer / Laser-Thermometer", breakdown = "Infrarot + das Thermometer (→ das!)",
            schematic = "heissluftpistole", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Anbauteil", type = DAS, plural = "Pl: -e",
            ru = "навесной элемент кузова (ручка, зеркало, молдинг)", stage = STAGE_5, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Vor einer Vollfolierung bauen wir Türgriffe, Spiegel und andere Anbauteile ab.",
            exRu = "Перед полной оклейкой мы снимаем дверные ручки, зеркала и другие навесные детали.",
            workshop = "Türgriff / Spiegel / Zierleiste", breakdown = "anbauen + das Teil (→ das!)",
            schematic = "car_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Verklebehandschuhe", type = DIE, plural = "Pl.",
            ru = "перчатки для оклейки (бесшовные скользящие)", stage = STAGE_5, tag = TOOL, difficulty = WERKSTATT,
            exDe = "Mit glatten Verklebehandschuhen gleitet die Hand sauber über die warme Folie.",
            exRu = "В гладких перчатках для оклейки рука легко скользит по тёплой плёнке.",
            workshop = "Wrapping-Handschuhe (nur Pl.)", breakdown = "verkleben + die Handschuhe (только Pl.!)",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Luftblase", type = DIE, plural = "Pl: -n",
            ru = "воздушный пузырь под плёнкой", stage = STAGE_5, tag = PRACTICE, difficulty = BASIS,
            exDe = "Wenn eine kleine Luftblase bleibt, stich sie mit der Nadel an und rakel sie aus.",
            exRu = "Если остался маленький пузырь, проколи его иглой и выгони ракелем.",
            workshop = "Blase / Lufteinschluss", breakdown = "Luft + die Blase",
            schematic = "luftblase", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Falte", type = DIE, plural = "Pl: -n",
            ru = "складка / залом плёнки", stage = STAGE_5, tag = PRACTICE, difficulty = BASIS,
            exDe = "Zieh die Folie an der Ecke leicht unter Spannung, damit keine Falte entsteht.",
            exRu = "Слегка натяни плёнку на углу, чтобы не образовалась складка.",
            workshop = "Knitter / Finger", breakdown = "die Falte (-e → die)",
            schematic = "luftblase", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Kante", type = DIE, plural = "Pl: -n",
            ru = "кромка / край детали", stage = STAGE_5, tag = PRACTICE, difficulty = BASIS,
            exDe = "Alle umgelegten Kanten müssen zum Schluss sorgfältig nachgerakelt werden.",
            exRu = "Все подвёрнутые края в конце нужно тщательно прикатать повторно.",
            workshop = "Folienkante / Türkante", breakdown = "die Kante (-e → die)",
            schematic = "car_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Stoß", type = DER, plural = "Pl: Stöße",
            ru = "стык (встык без нахлёста)", stage = STAGE_5, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Bei Milchglasfolie auf Glas kleben wir zwei Bahnen manchmal genau auf Stoß.",
            exRu = "Матовую плёнку на стекле мы иногда клеим двумя полосами ровно встык.",
            workshop = "Folie auf Stoß", breakdown = "der Stoß (Pl: Stöße)",
            schematic = "selbstklebefolie", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Überlappung", type = DIE, plural = "Pl: -en",
            ru = "нахлёст (1–2 см при стыковке полос плёнки)", stage = STAGE_5, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Für große Schaufensterbahnen planen wir 15 mm Überlappung im Druck ein.",
            exRu = "Для больших полос на витрину мы закладываем 15 мм нахлёста в печать.",
            workshop = "Überlappt kleben", breakdown = "überlappen + -ung (→ всегда die)",
            schematic = "selbstklebefolie", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Vollfolierung", type = DIE, plural = "Pl: -en",
            ru = "полная оклейка автомобиля (Car Wrapping)", stage = STAGE_5, tag = PRODUCT, difficulty = WERKSTATT,
            exDe = "Eine komplette Vollfolierung eines Transporters dauert bei zwei Leuten etwa zwei Tage.",
            exRu = "Полная оклейка фургона вдвоём занимает примерно два дня.",
            workshop = "Car Wrapping / Komplettfolierung", breakdown = "voll + die Folierung (-ung → die)",
            schematic = "car_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Teilfolierung", type = DIE, plural = "Pl: -en",
            ru = "частичная оклейка авто (крыша, капот, борта)", stage = STAGE_5, tag = PRODUCT, difficulty = BASIS,
            exDe = "Der Kunde möchte eine Teilfolierung von Motorhaube und Dach in Mattschwarz.",
            exRu = "Клиент хочет частичную оклейку капота и крыши в чёрный матовый.",
            workshop = "Akzentfolierung", breakdown = "Teil + die Folierung (-ung → die)",
            schematic = "car_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Milchglasfolie", type = DIE, plural = "Pl: -n",
            ru = "матовая полупрозрачная плёнка (эффект пескоструя)", stage = STAGE_5, tag = MATERIAL, difficulty = BASIS,
            exDe = "Als Sichtschutz in der Arztpraxis kleben wir Milchglasfolie auf die Glastrennwände.",
            exRu = "Для приватности во врачебной практике мы клеим матовую плёнку на стеклянные перегородки.",
            workshop = "Glasdekorfolie / Sichtschutzfolie", breakdown = "Milch + Glas + die Folie",
            schematic = "materials_sheets", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Lochfolie", type = DIE, plural = "Pl: -n",
            ru = "перфорированная плёнка (One Way Vision)", stage = STAGE_5, tag = MATERIAL, difficulty = WERKSTATT,
            exDe = "Auf die Heckscheibe kleben wir bedruckte Lochfolie mit ABG-Zulassung.",
            exRu = "На заднее стекло мы клеим перфоплёнку с допуском ABG.",
            workshop = "Window-Graphics / One-Way-Vision", breakdown = "Loch + die Folie",
            schematic = "car_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Cast-Folie", type = DIE, plural = "Pl: -n",
            ru = "литая 3D-плёнка (для глубоких выштамповок авто)", stage = STAGE_5, tag = MATERIAL, difficulty = MEISTER,
            exDe = "Für starke Wölbungen und tiefe Sicken ist eine gegossene Cast-Folie unverzichtbar.",
            exRu = "Для сильных изгибов и глубоких выштамповок литая плёнка незаменима.",
            workshop = "gegossene Folie / 3D-Carwrap-Folie", breakdown = "Cast + die Folie",
            schematic = "selbstklebefolie", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Polymerfolie", type = DIE, plural = "Pl: -n",
            ru = "полимерная плёнка (для плоских и слегка изогнутых поверхностей)", stage = STAGE_5, tag = MATERIAL, difficulty = WERKSTATT,
            exDe = "Für Firmenschilder und gerade Seitenwände reicht eine gute 7-Jahres-Polymerfolie.",
            exRu = "Для вывесок и ровных бортов достаточно хорошей 7-летней полимерной плёнки.",
            workshop = "kalandrierte Polymerfolie", breakdown = "Polymer + die Folie",
            schematic = "selbstklebefolie", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Haftvermittler", type = DER, plural = "Pl: -",
            ru = "праймер / усилитель адгезии (например, 3M Primer 94)", stage = STAGE_5, tag = MATERIAL, difficulty = MEISTER,
            exDe = "An schwierigen Kunststoffkanten tragen wir dünn Haftvermittler auf.",
            exRu = "На сложные пластиковые кромки мы тонко наносим праймер-усилитель адгезии.",
            workshop = "Primer 94 / Edge Primer", breakdown = "haften + der Vermittler",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Silikonentferner", type = DER, plural = "Pl: -",
            ru = "антисиликон / очиститель кузова перед оклейкой", stage = STAGE_5, tag = MATERIAL, difficulty = WERKSTATT,
            exDe = "Vor dem Isopropanol waschen wir Wachsreste gründlich mit Silikonentferner ab.",
            exRu = "Перед изопропанолом мы тщательно смываем остатки воска антисиликоном.",
            workshop = "Vorreiniger", breakdown = "Silikon + der Entferner",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Isopropanol", type = DAS, plural = "Sg",
            ru = "изопропиловый спирт (обезжириватель IPA)", stage = STAGE_5, tag = MATERIAL, difficulty = BASIS,
            exDe = "Wisch alle Kanten und Sicken kurz vor dem Kleben mit Isopropanol ab.",
            exRu = "Протри все края и выштамповки изопропанолом прямо перед оклейкой.",
            workshop = "IPA 70% / Spiritus", breakdown = "das Isopropanol (химическое вещество → das)",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Sprühflasche", type = DIE, plural = "Pl: -n",
            ru = "пульверизатор / распылитель (для мокрой оклейки)", stage = STAGE_5, tag = TOOL, difficulty = BASIS,
            exDe = "Füll die Sprühflasche mit Wasser und zwei Tropfen Verklebeflüssigkeit.",
            exRu = "Наполни распылитель водой и добавь две капли концентрата для оклейки.",
            workshop = "Pumpsprüher", breakdown = "sprühen + die Flasche",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Filzstreifen", type = DER, plural = "Pl: -",
            ru = "сменный фетровый буфер для ракеля", stage = STAGE_5, tag = TOOL, difficulty = WERKSTATT,
            exDe = "Tausch den schmutzigen Filzstreifen an der Rakel aus, sonst gibt es Kratzer!",
            exRu = "Поменяй грязную фетровую накладку на ракеле, иначе останутся царапины!",
            workshop = "Filzkante / Rakelfilz", breakdown = "Filz + der Streifen",
            schematic = "rakel", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Haltemagnet", type = DER, plural = "Pl: -e",
            ru = "монтажный магнит (для фиксации плёнки на кузове)", stage = STAGE_5, tag = TOOL, difficulty = BASIS,
            exDe = "Fixiere die große Folienbahn zuerst mit vier Haltemagneten an der Tür.",
            exRu = "Сначала зафиксируй большое полотно плёнки на двери четырьмя магнитами.",
            workshop = "Verklebemagnet / Gripper", breakdown = "halten + der Magnet",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Klebekraft", type = DIE, plural = "Pl: Klebekräfte",
            ru = "сила приклеивания / адгезия", stage = STAGE_5, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Die volle Klebekraft erreicht die Folie erst nach 24 bis 48 Stunden.",
            exRu = "Полную силу адгезии плёнка набирает только через 24–48 часов.",
            workshop = "Endhaftung / Anfangshaftung", breakdown = "kleben + die Kraft",
            schematic = "selbstklebefolie", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Kleberückstand", type = DER, plural = "Pl: Kleberückstände",
            ru = "остаток клея на поверхности после снятия старой плёнки", stage = STAGE_5, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Die alten Kleberückstände lösen wir vorsichtig mit Klebstoffentferner und Kunststoffschaber.",
            exRu = "Старые остатки клея мы аккуратно снимаем смывкой клея и пластиковым скребком.",
            workshop = "Klebereste", breakdown = "kleben + der Rückstand",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Luftkanal", type = DER, plural = "Pl: Luftkanäle",
            ru = "микроканал для отвода воздуха в клеевом слое", stage = STAGE_5, tag = MATERIAL, difficulty = MEISTER,
            exDe = "Folie mit Luftkanälen lässt sich viel leichter trocken und blasenfrei verkleben.",
            exRu = "Плёнку с воздушными каналами гораздо проще клеить на сухую и без пузырей.",
            workshop = "RapidAir / Comply / Air-Free", breakdown = "Luft + der Kanal",
            schematic = "selbstklebefolie", nowMillis = nowMillis
        ),

        // ==================== EXISTING VERBS (9) ====================
        SeedHelpers.verb(
            german = "tempern", perfekt = "hat getempert",
            ru = "прогревать плёнку (снимать эффект памяти при 90°C)", stage = STAGE_5, difficulty = MEISTER,
            exDe = "Nach dem Folieren der Sicken müssen wir die Kanten bei 90 Grad tempern.",
            exRu = "После оклейки выштамповок нужно прогреть края при 90 градусах.",
            workshop = "Nacherhitzen / Post-Heating", breakdown = "tempern (от Temperatur)",
            schematic = "heissluftpistole", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "folieren", perfekt = "hat foliert",
            ru = "оклеивать плёнкой (авто, витрину, мебель)", stage = STAGE_5, difficulty = BASIS,
            exDe = "Morgen folieren wir den Transporter komplett in Mattblau.",
            exRu = "Завтра мы полностью оклеиваем фургон в матовый синий.",
            workshop = "vollfolieren / car wrapping", breakdown = "die Folie + -ieren (без ge- в Perfekt)",
            schematic = "car_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "verkleben", perfekt = "hat verklebt",
            ru = "наносить / приклеивать плёнку (на сухую или мокрую)", stage = STAGE_5, difficulty = BASIS,
            exDe = "Diese Milchglasfolie verkleben wir am besten nass mit Trennmittel.",
            exRu = "Эту матовую плёнку для стекла лучше всего клеить на мокрую.",
            workshop = "nass / trocken verkleben", breakdown = "ver- (неотделяемая) + kleben",
            schematic = "selbstklebefolie", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "rakeln", perfekt = "hat gerakelt",
            ru = "прикатывать ракелем / выгонять воздух и воду", stage = STAGE_5, difficulty = BASIS,
            exDe = "Rakel immer von der Mitte nach außen, damit keine Blasen bleiben.",
            exRu = "Прикатывай ракелем всегда от центра к краям, чтобы не осталось пузырей.",
            workshop = "anrakeln", breakdown = "die Rakel + -n",
            schematic = "rakel", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "entfetten", perfekt = "hat entfettet",
            ru = "обезжиривать поверхность перед оклейкой", stage = STAGE_5, difficulty = BASIS,
            exDe = "Vor dem Folieren müssen wir alle Kanten gründlich mit Isopropanol entfetten.",
            exRu = "Перед оклейкой мы должны тщательно обезжирить все края изопропанолом.",
            workshop = "mit IPA reinigen", breakdown = "ent- (неотделяемая) + das Fett",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "reinigen", perfekt = "hat gereinigt",
            ru = "очищать поверхность (стекло, кузов, панель)", stage = STAGE_5, difficulty = BASIS,
            exDe = "Reinige die Scheibe zuerst mit einem Glasschaber und Silikonentferner.",
            exRu = "Сначала очисти стекло скребком и антисиликоном.",
            workshop = "sauber machen / vorreinigen", breakdown = "rein + -igen",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "erwärmen", perfekt = "hat erwärmt",
            ru = "подогревать плёнку феном (для натяжки)", stage = STAGE_5, difficulty = BASIS,
            exDe = "Erwärme die gegossene Folie leicht, um sie sauber um die Rundung zu legen.",
            exRu = "Слегка прогрей литую плёнку, чтобы аккуратно уложить её на изгиб.",
            workshop = "anfönen / warm machen", breakdown = "er- (неотделяемая) + warm",
            schematic = "heissluftpistole", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "abziehen", perfekt = "hat abgezogen",
            ru = "снимать подложку / монтажную или старую плёнку", stage = STAGE_5, difficulty = BASIS,
            exDe = "Zieh die Übertragungsfolie langsam im flachen Winkel von 180 Grad ab.",
            exRu = "Снимай монтажную плёнку медленно под плоским углом 180 градусов.",
            workshop = "Trägerpapier abziehen / entfolieren", breakdown = "ab- (отделяемая) + ziehen",
            schematic = "uebertragungsfolie", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "anstechen", perfekt = "hat angestochen",
            ru = "прокалывать воздушный пузырь иглой", stage = STAGE_5, difficulty = WERKSTATT,
            exDe = "Stich die kleine Luftblase vorsichtig am Rand an und drück die Luft heraus.",
            exRu = "Аккуратно проколи маленький пузырёк с краю и выдави воздух.",
            workshop = "Blase aufstechen", breakdown = "an- (отделяемая) + stechen",
            schematic = "luftblase", nowMillis = nowMillis
        ),

        // ==================== NEW VERBS (7) ====================
        SeedHelpers.verb(
            german = "ausrakeln", perfekt = "hat ausgerakelt",
            ru = "выгонять воду и воздух из-под плёнки ракелем", stage = STAGE_5, difficulty = WERKSTATT,
            exDe = "Bei der Nassverklebung musst du das Wasser mit viel Druck komplett ausrakeln.",
            exRu = "При мокрой оклейке нужно с хорошим нажимом полностью выгнать воду ракелем.",
            workshop = "Wasser rausrakeln", breakdown = "aus- (отделяемая) + rakeln",
            schematic = "rakel", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "umlegen", perfekt = "hat umgelegt",
            ru = "подворачивать край плёнки за кромку детали", stage = STAGE_5, difficulty = WERKSTATT,
            exDe = "Wir lassen 5 mm Überstand stehen und legen die Folie sauber um die Türkante um.",
            exRu = "Мы оставляем 5 мм запаса и аккуратно подворачиваем плёнку за край двери.",
            workshop = "Kante einschlagen", breakdown = "um- (отделяемая) + legen",
            schematic = "car_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "nachrakeln", perfekt = "hat nachgerakelt",
            ru = "доприкатывать ракелем повторно (после снятия монтажки / прогрева)", stage = STAGE_5, difficulty = WERKSTATT,
            exDe = "Nach dem Abziehen der Übertragungsfolie immer noch einmal alle Buchstaben nachrakeln.",
            exRu = "После снятия монтажной плёнки всегда ещё раз прикатай все буквы ракелем.",
            workshop = "nachdrücken", breakdown = "nach- (отделяемая) + rakeln",
            schematic = "rakel", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "entspannen", perfekt = "hat entspannt",
            ru = "снимать натяжение с плёнки (теплом перед подрезкой)", stage = STAGE_5, difficulty = MEISTER,
            exDe = "Entspanne die Folie an der Radlaufkante kurz mit dem Fön, bevor du schneidest.",
            exRu = "Слегка сними натяжение плёнки на кромке арки феном перед подрезкой.",
            workshop = "Spannung rausnehmen", breakdown = "ent- (неотделяемая) + spannen",
            schematic = "heissluftpistole", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "einschneiden", perfekt = "hat eingeschnitten",
            ru = "делать надрез / прорезать плёнку по зазору или углу", stage = STAGE_5, difficulty = WERKSTATT,
            exDe = "Schneide die Folie im Türspalt erst ein, wenn sie komplett abgekühlt ist.",
            exRu = "Прорезай плёнку в дверном зазоре только тогда, когда она полностью остыла.",
            workshop = "Entlastungsschnitt machen", breakdown = "ein- (отделяемая) + schneiden",
            schematic = "cuttermesser", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "entfernen", perfekt = "hat entfernt",
            ru = "удалять (старую плёнку, клей, загрязнения)", stage = STAGE_5, difficulty = BASIS,
            exDe = "Bevor die neue Werbung draufkommt, müssen wir die alte Folie komplett entfernen.",
            exRu = "Прежде чем клеить новую рекламу, мы должны полностью удалить старую плёнку.",
            workshop = "entfolieren / abmachen", breakdown = "ent- (неотделяемая) + fern",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "entstauben", perfekt = "hat entstaubt",
            ru = "обеспыливать поверхность перед оклейкой", stage = STAGE_5, difficulty = WERKSTATT,
            exDe = "Entstaube die Motorhaube direkt vor dem Auflegen mit einem Mikrofasertuch.",
            exRu = "Обеспыль капот микрофиброй прямо перед укладкой плёнки.",
            workshop = "Staub abwischen", breakdown = "ent- (неотделяемая) + der Staub",
            schematic = "tools_kit", nowMillis = nowMillis
        ),

        // ==================== NEW ADJECTIVES (6) ====================
        SeedHelpers.adj(
            german = "blasenfrei", ru = "без пузырей",
            stage = STAGE_5, difficulty = BASIS,
            exDe = "Die Schaufensterfolie liegt absolut glatt und blasenfrei auf dem Glas.",
            exRu = "Плёнка на витрине лежит абсолютно ровно и без пузырей.",
            workshop = "ohne Lufteinschlüsse", breakdown = "Blase + -n- + frei",
            schematic = "adj_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "faltenfrei", ru = "без складок и заломов",
            stage = STAGE_5, difficulty = BASIS,
            exDe = "Mit etwas Wärme bekommen wir selbst die Stoßstange komplett faltenfrei.",
            exRu = "С небольшим прогревом мы оклеим даже бампер полностью без складок.",
            workshop = "glatt gezogen", breakdown = "Falte + -n- + frei",
            schematic = "adj_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "fettfrei", ru = "обезжиренный / без следов жира и силикона",
            stage = STAGE_5, difficulty = BASIS,
            exDe = "Nur auf einem fettfreien Untergrund hält die Folie dauerhaft an den Kanten.",
            exRu = "Только на обезжиренной поверхности плёнка надёжно держится по краям.",
            workshop = "mit IPA gereinigt", breakdown = "Fett + frei",
            schematic = "adj_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "staubfrei", ru = "без пыли / обеспыленный",
            stage = STAGE_5, difficulty = BASIS,
            exDe = "Die Folierhalle muss sauber, warm und möglichst staubfrei sein.",
            exRu = "Бокс для оклейки должен быть чистым, тёплым и максимально без пыли.",
            workshop = "sauberer Arbeitsbereich", breakdown = "Staub + frei",
            schematic = "adj_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "spröde", ru = "хрупкий / пересохший (о старой плёнке)",
            stage = STAGE_5, difficulty = WERKSTATT,
            exDe = "Nach zehn Jahren Sonne ist die alte Folie extrem spröde und bricht in kleine Stücke.",
            exRu = "После десяти лет на солнце старая плёнка стала очень хрупкой и крошится мелкими кусками.",
            workshop = "brüchig / ausgehärtet", breakdown = "spröde (антоним: dehnbar / flexibel)",
            schematic = "adj_defect", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "dehnbar", ru = "эластичный / хорошо тянущийся (о литой плёнке)",
            stage = STAGE_5, difficulty = WERKSTATT,
            exDe = "Erwärmte Cast-Folie ist sehr dehnbar und passt sich 3D-Formen perfekt an.",
            exRu = "Прогретая литая плёнка очень эластична и идеально повторяет 3D-формы.",
            workshop = "flexibel / 3D-verformbar", breakdown = "dehnen + -bar",
            schematic = "adj_wrap", nowMillis = nowMillis
        ),

        // ==================== NEW PHRASES (4) ====================
        SeedHelpers.phrase(
            german = "in die Sicke einlegen", ru = "укладывать плёнку в выштамповку кузова без перетяжки",
            stage = STAGE_5, difficulty = MEISTER,
            exDe = "Wir erwärmen die Folie nicht zu stark und legen sie spannungsfrei in die Sicke ein.",
            exRu = "Мы не перегреваем плёнку и укладываем её без напряжения в выштамповку.",
            workshop = "spannungsfrei einföhnen", breakdown = "in die Sicke + einlegen",
            schematic = "phrase_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.phrase(
            german = "auf Stoß kleben", ru = "клеить встык (край к краю без нахлёста)",
            stage = STAGE_5, difficulty = WERKSTATT,
            exDe = "Bei Milchglasfolie kleben wir die beiden Bahnen exakt auf Stoß.",
            exRu = "Матовую плёнку мы клеим двумя полосами точно встык.",
            workshop = "Kante an Kante", breakdown = "auf Stoß + kleben",
            schematic = "phrase_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.phrase(
            german = "auf Überlappung kleben", ru = "клеить внахлёст (1–2 см)",
            stage = STAGE_5, difficulty = WERKSTATT,
            exDe = "Im Außenbereich kleben wir große Druckbahnen mit 15 mm auf Überlappung.",
            exRu = "На улице мы клеим большие полотна печати внахлёст 15 мм.",
            workshop = "überlappend verkleben", breakdown = "auf Überlappung + kleben",
            schematic = "phrase_wrap", nowMillis = nowMillis
        ),
        SeedHelpers.phrase(
            german = "nass verkleben", ru = "клеить «на мокрую» (с мыльным раствором)",
            stage = STAGE_5, difficulty = BASIS,
            exDe = "Große Milchglasflächen auf Schaufenstern verkleben wir immer nass.",
            exRu = "Большие участки матовой плёнки на витринах мы всегда клеим на мокрую.",
            workshop = "Nassverklebung machen", breakdown = "nass + verkleben",
            schematic = "phrase_wrap", nowMillis = nowMillis
        )
    )
}
