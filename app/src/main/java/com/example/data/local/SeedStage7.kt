package com.example.data.local

import com.example.data.model.DifficultyLevel.BASIS
import com.example.data.model.DifficultyLevel.MEISTER
import com.example.data.model.DifficultyLevel.WERKSTATT
import com.example.data.model.ProcessStage.STAGE_7
import com.example.data.model.TermTag.MATERIAL
import com.example.data.model.TermTag.PRACTICE
import com.example.data.model.TermTag.PRODUCT
import com.example.data.model.TermTag.TOOL
import com.example.data.model.WordCategory
import com.example.data.model.WordEntity
import com.example.data.model.WordType.DAS
import com.example.data.model.WordType.DER
import com.example.data.model.WordType.DIE

/**
 * Stage 7: Сдача и ремонт (Abnahme & Wartung).
 */
internal object SeedStage7 {
    fun words(nowMillis: Long): List<WordEntity> = listOf(
        // ==================== EXISTING NOUNS (4) ====================
        SeedHelpers.noun(
            german = "Abnahmeprotokoll", type = DAS, plural = "Pl: -e",
            ru = "акт сдачи-приёмки работ", stage = STAGE_7, tag = PRACTICE, difficulty = BASIS,
            exDe = "Nach dem Lichttest unterschreibt der Filialleiter das Abnahmeprotokoll.",
            exRu = "После проверки подсветки управляющий подписывает акт приёмки.",
            workshop = "Montageschein / Übergabe", breakdown = "Abnahme + das Protokoll",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Wartung", type = DIE, plural = "Pl: -en",
            ru = "техническое обслуживание / сервис", stage = STAGE_7, tag = PRACTICE, difficulty = BASIS,
            exDe = "Wir machen einmal im Jahr die Wartung der gesamten Lichtwerbeanlage.",
            exRu = "Раз в год мы проводим техобслуживание всей световой вывески.",
            workshop = "Service / Inspektion", breakdown = "warten + -ung (суффикс -ung → всегда die)",
            schematic = "mounting_led", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Farbabplatzer", type = DER, plural = "Pl: -",
            ru = "скол краски / дефект покрытия", stage = STAGE_7, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Bei der Abnahme haben wir einen kleinen Farbabplatzer am Rahmen ausgebessert.",
            exRu = "При сдаче мы подкрасили небольшой скол краски на раме.",
            workshop = "Lackfehler / Macke", breakdown = "Farbe + abplatzen + -er (→ der)",
            schematic = "leuchtkasten_3d", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Spannungsprüfer", type = DER, plural = "Pl: -",
            ru = "индикатор напряжения / тестер", stage = STAGE_7, tag = TOOL, difficulty = WERKSTATT,
            exDe = "Prüf mit dem Spannungsprüfer, ob am Ausgang 12 Volt anliegen.",
            exRu = "Проверь тестером напряжения, есть ли на выходе 12 вольт.",
            workshop = "Duspol / Phasenprüfer", breakdown = "Spannung + -s- + der Prüfer (-er → der)",
            schematic = "multimeter", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),

        // ==================== NEW NOUNS (18) ====================
        SeedHelpers.noun(
            german = "Rechnung", type = DIE, plural = "Pl: -en",
            ru = "счёт на оплату", stage = STAGE_7, tag = PRACTICE, difficulty = BASIS,
            exDe = "Nach der unterschriebenen Abnahme schickt das Büro die Rechnung an den Kunden.",
            exRu = "После подписанной приёмки офис отправляет счёт клиенту.",
            workshop = "Schlussrechnung / Faktura", breakdown = "rechnen + -ung (→ всегда die)",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Reklamation", type = DIE, plural = "Pl: -en",
            ru = "рекламация / претензия по качеству", stage = STAGE_7, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Wegen einer gelösten Folienkante haben wir heute eine Reklamation bearbeitet.",
            exRu = "Из-за отклеившегося края плёнки мы сегодня отработали рекламацию.",
            workshop = "Mängelrüge / Beschwerde", breakdown = "die Reklamation (-ion → всегда die)",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Korrosion", type = DIE, plural = "Sg",
            ru = "коррозия / ржавление контактов или металла", stage = STAGE_7, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Durch eingedrungene Feuchtigkeit gab es starke Korrosion an den Klemmen.",
            exRu = "Из-за попавшей внутрь влаги на клеммах появилась сильная коррозия.",
            workshop = "Rost / Oxidation", breakdown = "die Korrosion (-ion → всегда die)",
            schematic = "electrical_panel", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Lieferschein", type = DER, plural = "Pl: -e",
            ru = "товарная накладная (при доставке)", stage = STAGE_7, tag = PRACTICE, difficulty = BASIS,
            exDe = "Bitte lassen Sie den Lieferschein direkt an der Warenannahme abstempeln.",
            exRu = "Пожалуйста, поставьте печать на накладной прямо на приёмке товара.",
            workshop = "Übergabeschein", breakdown = "liefern + der Schein",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Stundenzettel", type = DER, plural = "Pl: -",
            ru = "табель учёта рабочего времени / наряд-отчёт", stage = STAGE_7, tag = PRACTICE, difficulty = BASIS,
            exDe = "Trag bitte Fahrzeit und Montagezeit sauber auf dem Stundenzettel ein.",
            exRu = "Запиши, пожалуйста, время в пути и время монтажа аккуратно в табель.",
            workshop = "Regiebericht / Rapport", breakdown = "Stunde + -n- + der Zettel",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Übergabe", type = DIE, plural = "Pl: -n",
            ru = "передача готовой работы заказчику", stage = STAGE_7, tag = PRACTICE, difficulty = BASIS,
            exDe = "Bei der Übergabe erklären wir dem Kunden auch die Bedienung der Zeitschaltuhr.",
            exRu = "При передаче объекта мы также объясняем клиенту настройку таймера.",
            workshop = "Abnahme / Projektübergabe", breakdown = "übergeben → die Übergabe",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Mangel", type = DER, plural = "Pl: Mängel",
            ru = "дефект / замечание при приёмке", stage = STAGE_7, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Alle kleinen Mängel wurden sofort vor Ort behoben.",
            exRu = "Все мелкие замечания были сразу устранены на месте.",
            workshop = "Beanstandung / Fehler", breakdown = "der Mangel (Pl: Mängel)",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Garantie", type = DIE, plural = "Pl: -n",
            ru = "гарантия (добровольная от производителя/фирмы)", stage = STAGE_7, tag = PRACTICE, difficulty = BASIS,
            exDe = "Auf die Marken-LED-Module und das Netzteil geben wir fünf Jahre Garantie.",
            exRu = "На фирменные LED-модули и блок питания мы даём пять лет гарантии.",
            workshop = "Herstellergarantie", breakdown = "die Garantie (-ie → всегда die)",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Gewährleistung", type = DIE, plural = "Pl: -en",
            ru = "гарантийные обязательства по закону Германии (VOB/BGB)", stage = STAGE_7, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Die gesetzliche Gewährleistung für fest montierte Werbeanlagen beträgt bis zu fünf Jahre.",
            exRu = "Законная гарантия на стационарно смонтированные вывески составляет до пяти лет.",
            workshop = "Mängelhaftung", breakdown = "Gewähr + die Leistung (-ung → die)",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Wasserschaden", type = DER, plural = "Pl: Wasserschäden",
            ru = "повреждение от попадания воды / залитие", stage = STAGE_7, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Der Ausfall des Netzteils entstand durch einen Wasserschaden im Kabelkanal.",
            exRu = "Выход блока питания из строя произошёл из-за попадания воды в кабель-канал.",
            workshop = "Feuchtigkeitsschaden", breakdown = "Wasser + der Schaden",
            schematic = "electrical_panel", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Kurzschluss", type = DER, plural = "Pl: Kurzschlüsse",
            ru = "короткое замыкание", stage = STAGE_7, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Ein eingeklemmtes Kabel hat einen Kurzschluss ausgelöst und die Sicherung geworfen.",
            exRu = "Пережатый кабель вызвал короткое замыкание и выбил автомат.",
            workshop = "Kurzer", breakdown = "kurz + der Schluss",
            schematic = "electrical_panel", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Wackelkontakt", type = DER, plural = "Pl: -e",
            ru = "плохой / отходящий контакт (мигает подсветка)", stage = STAGE_7, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Der letzte Buchstabe flackert — wahrscheinlich ist an der Klemme ein Wackelkontakt.",
            exRu = "Последняя буква мигает — вероятно, на клемме плохой контакт.",
            workshop = "loser Kontakt", breakdown = "wackeln + der Kontakt",
            schematic = "wago_klemme", category = WordCategory.ELECTRICAL, nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Lackstift", type = DER, plural = "Pl: -e",
            ru = "корректирующий карандаш с краской RAL (для подкраски сколов)", stage = STAGE_7, tag = TOOL, difficulty = WERKSTATT,
            exDe = "Wir haben immer einen passenden Lackstift in RAL 7016 für kleine Montagespuren im Auto.",
            exRu = "У нас всегда есть в машине подходящий корректор RAL 7016 для мелких царапин при монтаже.",
            workshop = "Ausbesserungslack", breakdown = "Lack + der Stift",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Ersatzteil", type = DAS, plural = "Pl: -e",
            ru = "запчасть / сменный компонент", stage = STAGE_7, tag = PRODUCT, difficulty = BASIS,
            exDe = "Das Ersatzteil kommt morgen per Express, dann tauschen wir den Trafo sofort aus.",
            exRu = "Запчасть придёт завтра экспресс-доставкой, и мы сразу заменим блок питания.",
            workshop = "Austauschteil", breakdown = "Ersatz + das Teil (→ das!)",
            schematic = "electrical_panel", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Wartungsvertrag", type = DER, plural = "Pl: Wartungsverträge",
            ru = "договор на регулярное техобслуживание", stage = STAGE_7, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Viele Filialketten schließen einen jährlichen Wartungsvertrag für ihre Pylone ab.",
            exRu = "Многие сетевые магазины заключают годовой договор на обслуживание своих пилонов.",
            workshop = "Servicevertrag", breakdown = "Wartung + -s- + der Vertrag",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Endkontrolle", type = DIE, plural = "Pl: -n",
            ru = "финальная проверка качества (перед сдачей)", stage = STAGE_7, tag = PRACTICE, difficulty = BASIS,
            exDe = "Bei der Endkontrolle prüfen wir alle Kanten, Schrauben und die gleichmäßige Ausleuchtung.",
            exRu = "На финальной проверке мы осматриваем все кромки, винты и равномерность засветки.",
            workshop = "Qualitätskontrolle / QS", breakdown = "Ende + die Kontrolle",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Entsorgung", type = DIE, plural = "Sg",
            ru = "утилизация (старой вывески, электроники, ламп)", stage = STAGE_7, tag = PRACTICE, difficulty = WERKSTATT,
            exDe = "Alte Leuchtstoffröhren und Netzteile gehören zur fachgerechten Elektro-Entsorgung.",
            exRu = "Старые люминесцентные лампы и блоки питания подлежат правильной утилизации электроники.",
            workshop = "Wertstoffhof / Rückbau", breakdown = "entsorgen + -ung (→ всегда die)",
            schematic = "safety_psa", nowMillis = nowMillis
        ),
        SeedHelpers.noun(
            german = "Ausleuchtung", type = DIE, plural = "Pl: -en",
            ru = "равномерность засветки световой вывески", stage = STAGE_7, tag = PRACTICE, difficulty = MEISTER,
            exDe = "Die Ausleuchtung des Leuchtkastens ist sehr homogen — es gibt keine dunklen Schatten.",
            exRu = "Засветка лайтбокса очень равномерная — нет никаких тёмных пятен.",
            workshop = "Lichtverteilung / Lichtbild", breakdown = "ausleuchten + -ung (→ всегда die)",
            schematic = "leuchtkasten_3d", nowMillis = nowMillis
        ),

        // ==================== EXISTING VERBS (7) ====================
        SeedHelpers.verb(
            german = "prüfen", perfekt = "hat geprüft",
            ru = "проверять (подсветку, напряжение, крепёж)", stage = STAGE_7, difficulty = BASIS,
            exDe = "Vor der Übergabe prüfen wir alle LED-Module und messen die Spannung.",
            exRu = "Перед передачей мы проверяем все LED-модули и измеряем напряжение.",
            workshop = "durchprüfen / Funktionstest machen", breakdown = "prüfen (базовый глагол)",
            schematic = "multimeter", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "abnehmen", perfekt = "hat abgenommen",
            ru = "принимать работу / снимать крышку короба", stage = STAGE_7, difficulty = BASIS,
            exDe = "Der Kunde nimmt die fertige Lichtwerbeanlage ohne Mängel ab.",
            exRu = "Клиент принимает готовую световую вывеску без замечаний.",
            workshop = "Abnahme machen", breakdown = "ab- (отделяемая) + nehmen",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "unterschreiben", perfekt = "hat unterschrieben",
            ru = "подписывать (акт приёмки, накладную)", stage = STAGE_7, difficulty = BASIS,
            exDe = "Könnten Sie bitte hier das Abnahmeprotokoll unterschreiben?",
            exRu = "Не могли бы вы подписать здесь акт сдачи-приёмки?",
            workshop = "gegenzeichnen", breakdown = "unter- (неотделяемая!) + schreiben",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "ausbessern", perfekt = "hat ausgebessert",
            ru = "подправлять / подкрашивать мелкий дефект", stage = STAGE_7, difficulty = WERKSTATT,
            exDe = "Den kleinen Kratzer am Alurahmen können wir mit Lackstift ausbessern.",
            exRu = "Небольшую царапину на алюминиевой раме мы можем подкрасить корректором.",
            workshop = "austupfen / retuschieren", breakdown = "aus- (отделяемая) + besser",
            schematic = "tools_kit", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "austauschen", perfekt = "hat ausgetauscht",
            ru = "заменять (перегоревший блок питания или модуль)", stage = STAGE_7, difficulty = BASIS,
            exDe = "Das defekte Netzteil ist verbrannt — wir müssen es komplett austauschen.",
            exRu = "Неисправный блок питания сгорел — его нужно полностью заменить.",
            workshop = "wechseln / erneuern", breakdown = "aus- (отделяемая) + tauschen",
            schematic = "electrical_panel", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "warten", perfekt = "hat gewartet",
            ru = "обслуживать технически (не только «ждать»!)", stage = STAGE_7, difficulty = WERKSTATT,
            exDe = "Unsere Firma wartet die gesamte Leuchtreklame alle zwölf Monate.",
            exRu = "Наша фирма проводит техобслуживание всей световой рекламы каждые 12 месяцев.",
            workshop = "Wartung durchführen", breakdown = "warten + Akk (обслуживать) vs warten auf (ждать)",
            schematic = "mounting_led", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "demontieren", perfekt = "hat demontiert",
            ru = "демонтировать / снимать старую вывеску", stage = STAGE_7, difficulty = BASIS,
            exDe = "Zuerst demontieren wir den alten Leuchtkasten und entsorgen ihn fachgerecht.",
            exRu = "Сначала мы демонтируем старый лайтбокс и правильно утилизируем его.",
            workshop = "abbauen / rückbauen", breakdown = "de- + montieren (-ieren → без ge-)",
            schematic = "mounting_led", nowMillis = nowMillis
        ),

        // ==================== NEW VERBS (3) ====================
        SeedHelpers.verb(
            german = "reklamieren", perfekt = "hat reklamiert",
            ru = "предъявлять претензию / оформлять рекламацию", stage = STAGE_7, difficulty = WERKSTATT,
            exDe = "Der Kunde hat eine kleine Luftblase im Schaufenster reklamiert.",
            exRu = "Клиент предъявил претензию из-за небольшого пузыря на витрине.",
            workshop = "beanstanden", breakdown = "Reklamation + -ieren (без ge- в Perfekt)",
            schematic = "dokument", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "nachbessern", perfekt = "hat nachgebessert",
            ru = "дорабатывать / устранять замечания по рекламации", stage = STAGE_7, difficulty = WERKSTATT,
            exDe = "Wir fahren morgen noch einmal hin und bessern die Silikonfuge sauber nach.",
            exRu = "Мы съездим туда завтра ещё раз и аккуратно переделаем силиконовый шов.",
            workshop = "Mangel beheben", breakdown = "nach- (отделяемая) + besser",
            schematic = "fasteners_drill", nowMillis = nowMillis
        ),
        SeedHelpers.verb(
            german = "entsorgen", perfekt = "hat entsorgt",
            ru = "утилизировать (старый пластик, лампы, металл)", stage = STAGE_7, difficulty = BASIS,
            exDe = "Wir entsorgen die demontierten Alureste und alten Trafos getrennt nach Vorschrift.",
            exRu = "Мы раздельно утилизируем демонтированный алюминий и старые трансформаторы по правилам.",
            workshop = "fachgerecht entsorgen", breakdown = "ent- (неотделяемая) + sorgen",
            schematic = "safety_psa", nowMillis = nowMillis
        ),

        // ==================== NEW ADJECTIVES (4) ====================
        SeedHelpers.adj(
            german = "defekt", ru = "неисправный / сломанный",
            stage = STAGE_7, difficulty = BASIS,
            exDe = "Das Netzteil liefert 0 Volt — es ist definitiv defekt und muss neu.",
            exRu = "Блок питания выдаёт 0 вольт — он точно неисправен и подлежит замене.",
            workshop = "kaputt / ausgefallen", breakdown = "defekt (антоним: funktionsfähig)",
            schematic = "adj_defect", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "flackernd", ru = "мигающий / мерцающий (о LED-подсветке)",
            stage = STAGE_7, difficulty = WERKSTATT,
            exDe = "Eine flackernde Buchstabenreihe deutet oft auf ein überlastetes Netzteil hin.",
            exRu = "Мерцающий ряд букв часто указывает на перегруженный блок питания.",
            workshop = "blinkend / instabil", breakdown = "flackern + -d",
            schematic = "adj_electric", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "verblichen", ru = "выцветший / выгоревший на солнце",
            stage = STAGE_7, difficulty = WERKSTATT,
            exDe = "Nach acht Jahren ohne UV-Laminat ist das rote Logo stark verblichen.",
            exRu = "Через восемь лет без УФ-ламината красный логотип сильно выгорел.",
            workshop = "ausgeblichen / verblasst", breakdown = "verbleichen (Partizip II: verblichen)",
            schematic = "adj_defect", nowMillis = nowMillis
        ),
        SeedHelpers.adj(
            german = "mängelfrei", ru = "без дефектов / без замечаний",
            stage = STAGE_7, difficulty = MEISTER,
            exDe = "Der Kunde bestätigt im Protokoll, dass die Werbeanlage mängelfrei übergeben wurde.",
            exRu = "Клиент подтверждает в акте, что вывеска передана без замечаний.",
            workshop = "einwandfrei / ohne Beanstandung", breakdown = "Mängel + frei",
            schematic = "adj_wrap", nowMillis = nowMillis
        ),

        // ==================== NEW PHRASES (2) ====================
        SeedHelpers.phrase(
            german = "ohne Mängel abnehmen", ru = "принять работу без замечаний",
            stage = STAGE_7, difficulty = BASIS,
            exDe = "Nach dem gemeinsamen Lichttest hat der Filialleiter die Anlage ohne Mängel abgenommen.",
            exRu = "После совместного теста подсветки управляющий принял вывеску без замечаний.",
            workshop = "mängelfrei abnehmen", breakdown = "ohne Mängel + abnehmen",
            schematic = "phrase_handover", nowMillis = nowMillis
        ),
        SeedHelpers.phrase(
            german = "auf Garantie tauschen", ru = "заменить по гарантии",
            stage = STAGE_7, difficulty = WERKSTATT,
            exDe = "Das Netzteil ist erst ein Jahr alt — wir tauschen es kostenlos auf Garantie aus.",
            exRu = "Блоку питания всего год — мы заменим его бесплатно по гарантии.",
            workshop = "Garantiefall / Kulanz", breakdown = "auf Garantie + tauschen",
            schematic = "phrase_handover", nowMillis = nowMillis
        )
    )
}
