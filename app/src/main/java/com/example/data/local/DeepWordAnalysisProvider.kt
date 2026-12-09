package com.example.data.local

import com.example.data.model.ProcessStage
import com.example.data.model.WordEntity
import com.example.data.model.WordType

/**
 * Classification of German verb prefix behavior — crucial for B1 word order (Satzklammer)
 * and Perfekt formation in workshop German.
 */
enum class VerbPrefixType(
    val titleRu: String,
    val badgeRu: String,
    val ruleSummaryRu: String
) {
    SEPARABLE(
        titleRu = "Отделяемая приставка",
        badgeRu = "Отдел.",
        ruleSummaryRu = "В настоящем времени и команде приставка уходит в самый конец фразы, а в Perfekt «ge» встаёт между приставкой и корнем (aus-ge-messen)."
    ),
    INSEPARABLE(
        titleRu = "Неотделяемая приставка",
        badgeRu = "Неотдел.",
        ruleSummaryRu = "Приставки be-, emp-, ent-, er-, ge-, miss-, ver-, zer- НИКОГДА не отделяются и в Perfekt НЕ получают «ge-» (hat entgittert, hat verklebt)."
    ),
    IEREN(
        titleRu = "Глагол на -ieren",
        badgeRu = "-ieren",
        ruleSummaryRu = "Профессиональные интернациональные глаголы на -ieren всегда слабые и в Perfekt НИКОГДА не получают «ge-» (hat foliert, hat montiert)."
    ),
    SIMPLE(
        titleRu = "Базовый глагол (без приставки)",
        badgeRu = "Базовый",
        ruleSummaryRu = "Простой корень без приставки. В Perfekt получает «ge-» в начале (hat geplottet, hat gefräst, hat gebohrt)."
    )
}

data class VerbGrammarProfile(
    val prefixType: VerbPrefixType,
    val prefixPart: String?,
    val stemPart: String,
    val praesensIch: String,
    val praesensDu: String,
    val praesensErSieEs: String,
    val praesensWir: String,
    val praeteritumEr: String,
    val perfekt: String,
    val imperativDu: String,
    val imperativSie: String,
    val rektion: String,
    val passivOrModalDe: String,
    val passivOrModalRu: String
)

data class MorphemePart(
    val text: String,
    val roleRu: String,
    val meaningRu: String,
    val isHead: Boolean = false
)

data class CaseDeclensionRow(
    val caseLabel: String,
    val questionRu: String,
    val singularForm: String,
    val pluralForm: String,
    val workshopChunkDe: String
)

data class WordCollocation(
    val phraseDe: String,
    val phraseRu: String
)

data class AdjectiveAnalysisProfile(
    val antonymDe: String?,
    val antonymRu: String?,
    val collocations: List<WordCollocation>,
    val usageTipRu: String
)

data class PhraseAnalysisProfile(
    val literalMeaningRu: String,
    val whenUsedRu: String,
    val registerNoteRu: String
)

data class DeepWordAnalysis(
    val word: WordEntity,
    val morphemes: List<MorphemePart>,
    val isCompound: Boolean,
    val genderRuleTitleRu: String?,
    val genderRuleExplanationRu: String?,
    val genderTrapWarningRu: String?,
    val declensionRows: List<CaseDeclensionRow>,
    val verbProfile: VerbGrammarProfile?,
    val adjectiveProfile: AdjectiveAnalysisProfile? = null,
    val phraseProfile: PhraseAnalysisProfile? = null,
    val wordFamily: List<String>,
    val collocations: List<WordCollocation>,
    val pitfallNoteRu: String,
    val productiveStemTag: String?
)

enum class LexiconPatternFilter(
    val labelRu: String,
    val subtitleRu: String
) {
    ALL("Все слова", "Полный лингвистический срез словаря"),
    KOMPOSITA("Komposita (Сложные)", "Составные термины: последнее слово задаёт род"),
    VERBS_SEPARABLE("Отделяемые глаголы", "Приставка уходит в конец фразы (aus-, ab-, an-, auf-, zu-)"),
    VERBS_INSEPARABLE("Неотделяемые", "be-, ent-, er-, ver-, unter- — без ge- в Perfekt"),
    VERBS_IEREN("Глаголы -ieren", "Интернациональные техглаголы без ge-"),
    GENDER_TRAPS("Ловушки рода (RU≠DE)", "Слова, где немецкий артикль НЕ совпадает с русским родом"),
    SUFFIX_RULES("Суффиксы рода", "Слова с жёстким правилом артикля (-ung, -er, -e, -age)"),
    STEM_FOLIE("Корень -folie", "Все плёнки и материалы с базой die Folie"),
    STEM_PLATTE_KASTEN("Корни -platte/-kasten", "Листовые материалы и конструкции")
}

/**
 * Offline German Linguistic & Werbetechnik Deep Word Analyzer.
 * Works instantaneously without internet for EVERY word in the database (built-in + custom).
 */
object DeepWordAnalysisProvider {

    internal data class CuratedVerbSpec(
        val prefixType: VerbPrefixType,
        val prefix: String?,
        val stem: String,
        val ich: String,
        val du: String,
        val er: String,
        val praet: String,
        val perfekt: String,
        val impDu: String,
        val impSie: String,
        val rektion: String,
        val passivDe: String,
        val passivRu: String,
        val family: List<String>,
        val collocations: List<WordCollocation>,
        val pitfall: String
    )

    private val curatedVerbs: Map<String, CuratedVerbSpec> = mapOf(
        // Stage 1
        "ausmessen" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "aus-", "messen",
            "ich messe aus", "du misst aus", "er misst aus", "maß aus", "hat ausgemessen",
            "Miss das Fenster aus!", "Messen Sie bitte die Fassade aus!",
            "+ Akk (etwas ausmessen)",
            "Das Schaufenster muss genau ausgemessen werden.",
            "Витрина должна быть точно замерена.",
            listOf("das Aufmaß (замер)", "der Messfehler (ошибка замера)", "das Lasermessgerät (лазерный дальномер)"),
            listOf(
                WordCollocation("die Fassade ausmessen", "замерить фасад"),
                WordCollocation("auf den Millimeter genau ausmessen", "замерить с точностью до миллиметра")
            ),
            "Сильный глагол с изменением корневой гласной e → i в du/er (du misst aus) и в Imperativ (Miss aus!)."
        ),
        "aufnehmen" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "auf-", "nehmen",
            "ich nehme auf", "du nimmst auf", "er nimmt auf", "nahm auf", "hat aufgenommen",
            "Nimm alle Maße auf!", "Nehmen Sie die Fotos auf!",
            "+ Akk (Maße / Daten aufnehmen)",
            "Alle Maße werden vor Ort digital aufgenommen.",
            "Все размеры фиксируются на объекте в цифровом виде.",
            listOf("die Aufnahme (снимок / фиксация)", "das Aufmaß (замер)", "abnehmen (принимать работу)"),
            listOf(
                WordCollocation("Maße vor Ort aufnehmen", "снимать размеры на объекте"),
                WordCollocation("den Stromanschluss aufnehmen", "зафиксировать точку электропитания")
            ),
            "Внимание на сильную основу: du nimmst auf, er nimmt auf, Perfekt: hat aufgenommen (двойное m!)."
        ),
        "berechnen" to CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "be-", "rechnen",
            "ich berechne", "du berechnest", "er berechnet", "berechnete", "hat berechnet",
            "Berechne die Fläche!", "Berechnen Sie den Materialbedarf!",
            "+ Akk (Kosten / Fläche berechnen)",
            "Die Anfahrt wird separat berechnet.",
            "Выезд на объект рассчитывается отдельно.",
            listOf("die Berechnung (расчёт)", "die Rechnung (счёт)", "der Rechner (калькулятор)"),
            listOf(
                WordCollocation("die Quadratmeter berechnen", "рассчитать квадратные метры"),
                WordCollocation("die Windlast berechnen", "рассчитать ветровую нагрузку")
            ),
            "Неотделяемая be- → в Perfekt БЕЗ «ge»: hat berechnet. Также означает «выставлять в счёт клиенту»."
        ),
        "planen" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "planen",
            "ich plane", "du planst", "er plant", "plante", "hat geplant",
            "Plan genug Zeit ein!", "Planen Sie die Montage rechtzeitig!",
            "+ Akk (Montage / Projekt planen)",
            "Der Einsatz der Arbeitsbühne muss vorher geplant werden.",
            "Использование подъёмника должно планироваться заранее.",
            listOf("der Plan (план)", "die Planung (планирование)", "einplanen (закладывать в график)"),
            listOf(
                WordCollocation("die Montageroute planen", "спланировать маршрут монтажа"),
                WordCollocation("den Materialverbrauch planen", "спланировать расход материала")
            ),
            "В разговорной речи цеха часто используют отделяемую пару einplanen («заложить время/ресурс»)."
        ),
        "beraten" to CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "be-", "raten",
            "ich berate", "du berätst", "er berät", "beriet", "hat beraten",
            "Berate den Kunden gut!", "Beraten Sie den Kunden zur Folie!",
            "+ Akk (jemanden beraten) + über/zu",
            "Der Kunde wurde ausführlich zur Beleuchtung beraten.",
            "Клиента подробно проконсультировали по подсветке.",
            listOf("die Beratung (консультация)", "der Berater (консультант)", "der Rat (совет)"),
            listOf(
                WordCollocation("den Kunden vor Ort beraten", "консультировать клиента на объекте"),
                WordCollocation("über Materialien beraten", "консультировать по материалам")
            ),
            "После beraten идёт AKKUSATIV (ich berate den Kunden), а не Dativ! В Perfekt без ge: hat beraten."
        ),
        "anbieten" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "an-", "bieten",
            "ich biete an", "du bietest an", "er bietet an", "bot an", "hat angeboten",
            "Biete zwei Varianten an!", "Bieten Sie eine Alternative an!",
            "+ Dat (jemandem) + Akk (etwas)",
            "Dieses Material wird für den Außenbereich angeboten.",
            "Этот материал предлагается для наружного применения.",
            listOf("das Angebot (коммерческое предложение)", "der Anbieter (поставщик)"),
            listOf(
                WordCollocation("ein kostenloses Angebot anbieten", "предложить бесплатную смету"),
                WordCollocation("eine günstigere Lösung anbieten", "предложить более выгодное решение")
            ),
            "Сильный глагол: bieten – bot – hat angeboten. Кому (Dativ) + что (Akkusativ)."
        ),

        // Stage 2
        "entwerfen" to CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ent-", "werfen",
            "ich entwerfe", "du entwirfst", "er entwirft", "entwarf", "hat entworfen",
            "Entwirf ein neues Layout!", "Entwerfen Sie bitte zwei Entwürfe!",
            "+ Akk (ein Layout / Schild entwerfen)",
            "Das komplette Corporate Design wurde neu entworfen.",
            "Весь фирменный стиль был разработан заново.",
            listOf("der Entwurf (эскиз / макет)", "die Entwurfsphase (этап дизайна)"),
            listOf(
                WordCollocation("eine Fahrzeugbeschriftung entwerfen", "разработать дизайн оклейки авто"),
                WordCollocation("einen ersten Entwurf zeigen", "показать первый эскиз")
            ),
            "Неотделяемая ent- и смена гласной e → i: du entwirfst, er entwirft, Perfekt: hat entworfen."
        ),
        "skalieren" to CuratedVerbSpec(
            VerbPrefixType.IEREN, null, "skalieren",
            "ich skaliere", "du skalierst", "er skaliert", "skalierte", "hat skaliert",
            "Skaliere das Logo proportional!", "Skalieren Sie die Datei auf 1:1!",
            "+ Akk (eine Grafik auf + Akk skalieren)",
            "Pixelbilder dürfen nicht zu stark skaliert werden.",
            "Растровые картинки нельзя слишком сильно масштабировать.",
            listOf("die Skalierung (масштабирование)", "skalierbar (масштабируемый)"),
            listOf(
                WordCollocation("proportional skalieren", "масштабировать пропорционально"),
                WordCollocation("im Maßstab 1:10 skalieren", "масштабировать в масштабе 1:10")
            ),
            "Глагол на -ieren → Perfekt БЕЗ «ge»: hat skaliert (не geskaliert!)."
        ),
        "vektorisieren" to CuratedVerbSpec(
            VerbPrefixType.IEREN, null, "vektorisieren",
            "ich vektorisiere", "du vektorisierst", "er vektorisiert", "vektorisierte", "hat vektorisiert",
            "Vektorisiere das Logo sauber!", "Vektorisieren Sie bitte die Schrift!",
            "+ Akk (ein Logo / eine Vorlage vektorisieren)",
            "Das Logo muss vor dem Plotten vektorisiert werden.",
            "Логотип должен быть переведён в вектор перед плоттерной резкой.",
            listOf("die Vektorgrafik (векторная графика)", "die Vektordatei (векторный файл)"),
            listOf(
                WordCollocation("das Kundenlogo vektorisieren", "отрисовать логотип клиента в векторе"),
                WordCollocation("saubere Pfade vektorisieren", "векторизовать чистые контуры")
            ),
            "Все глаголы на -isieren образуют Perfekt без приставки ge-: hat vektorisiert."
        ),
        "anlegen" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "an-", "legen",
            "ich lege an", "du legst an", "er legt an", "legte an", "hat angelegt",
            "Leg 3 mm Beschnitt an!", "Legen Sie die Datei in CMYK an!",
            "+ Akk (Beschnitt / Datei / Ebene anlegen)",
            "Die Druckdatei muss im CMYK-Farbraum angelegt werden.",
            "Файл для печати должен быть создан в цветовом пространстве CMYK.",
            listOf("die Anlage (установка / приложение)", "die Druckanlage (настройка файла)"),
            listOf(
                WordCollocation("3 mm Beschnitt anlegen", "заложить 3 мм вылетов под обрез"),
                WordCollocation("eine Schnittkontur anlegen", "создать контур реза (CutContour)")
            ),
            "У глагола anlegen в Werbetechnik два частых значения: «создать/настроить файл» и «приложить линейку/шаблон»."
        ),
        "spiegeln" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "spiegeln",
            "ich spiegle", "du spiegelst", "er spiegelt", "spiegelte", "hat gespiegelt",
            "Spiegel die Schrift vor dem Plotten!", "Spiegeln Sie das Motiv für Innenklebung!",
            "+ Akk (Motiv / Schrift spiegeln)",
            "Für die Innenverklebung wird die Folie gespiegelt geplottet.",
            "Для внутренней оклейки плёнка режется в зеркальном виде.",
            listOf("der Spiegel (зеркало)", "spiegelverkehrt (зеркально перевёрнутый)"),
            listOf(
                WordCollocation("horizontal spiegeln", "отзеркалить по горизонтали"),
                WordCollocation("spiegelverkehrt plotten", "резать зеркально")
            ),
            "В глаголах на -eln буква e перед l часто выпадает в форме ich: ich spiegle / ich spiegele."
        ),
        "freigeben" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "frei-", "geben",
            "ich gebe frei", "du gibst frei", "er gibt frei", "gab frei", "hat freigegeben",
            "Gib den Auftrag frei!", "Geben Sie bitte den Korrekturabzug frei!",
            "+ Akk (Korrekturabzug / Druck freigeben)",
            "Der Auftrag wurde vom Kunden schriftlich freigegeben.",
            "Заказ был письменно утверждён клиентом.",
            listOf("die Druckfreigabe (утверждение в печать)", "die Freigabe (допуск / разрешение)"),
            listOf(
                WordCollocation("den Korrekturabzug freigeben", "утвердить макет на согласование"),
                WordCollocation("zur Produktion freigeben", "передать/допустить в производство")
            ),
            "Сильный глагол geben (e → i): du gibst frei, er gibt frei, Perfekt: hat freigegeben."
        ),

        // Stage 3
        "plotten" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "plotten",
            "ich plotte", "du plottest", "er plottet", "plottete", "hat geplottet",
            "Plotte die weiße Folie!", "Plotten Sie bitte zwei Bögen!",
            "+ Akk (Folie / Buchstaben plotten)",
            "Die Schriftzüge werden auf dem Summa-Plotter geplottet.",
            "Надписи вырезаются на плоттере Summa.",
            listOf("der Schneideplotter (режущий плоттер)", "die Plotterfolie (плоттерная плёнка)", "der Folienschnitt (резка плёнки)"),
            listOf(
                WordCollocation("Konturschnitt plotten", "вырезать по контуру печати"),
                WordCollocation("einen Testplot machen", "сделать тестовый рез (проверка давления ножа)")
            ),
            "Основа на -t → добавляется соединительная -e-: du plottest, er plottet, hat geplottet."
        ),
        "drucken" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "drucken",
            "ich drucke", "du druckst", "er druckt", "druckte", "hat gedruckt",
            "Druck das Banner zuerst!", "Drucken Sie bitte einen Farbproof!",
            "+ Akk (Banner / Folie / Aufkleber drucken)",
            "Das Motiv wird mit umweltfreundlicher Latextinte gedruckt.",
            "Изображение печатается экологичными латексными чернилами.",
            listOf("der Druck (печать)", "der Großformatdrucker (широкоформатный принтер)", "die Druckerei (типография)"),
            listOf(
                WordCollocation("auf Selbstklebefolie drucken", "печатать на самоклеящейся плёнке"),
                WordCollocation("mit Weißunterdruck drucken", "печатать с белой подложкой")
            ),
            "Классическая ловушка! drucken (без умляута) = печатать, а drücken (с ü) = давить / нажимать!"
        ),
        "laminieren" to CuratedVerbSpec(
            VerbPrefixType.IEREN, null, "laminieren",
            "ich laminiere", "du laminierst", "er laminiert", "laminierte", "hat laminiert",
            "Laminiere den Druck matt!", "Laminieren Sie die Autofolie glänzend!",
            "+ Akk (Digitaldruck / Folie laminieren)",
            "Alle Fahrzeugdrucke müssen zum UV-Schutz laminiert werden.",
            "Вся печать для авто должна ламинироваться для защиты от УФ.",
            listOf("der Laminator (ламинатор)", "das Schutzlaminat (защитный ламинат)", "die Laminierung (ламинация)"),
            listOf(
                WordCollocation("kalt laminieren", "ламинировать холодным способом"),
                WordCollocation("mit UV-Schutzlaminat laminieren", "ламинировать УФ-защитной плёнкой")
            ),
            "Глагол на -ieren → Perfekt без ge-: hat laminiert."
        ),
        "entgittern" to CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ent-", "gittern",
            "ich entgittere", "du entgitterst", "er entgittert", "entgitterte", "hat entgittert",
            "Entgittere die kleinen Buchstaben vorsichtig!", "Entgittern Sie zuerst die Innenflächen!",
            "+ Akk (Folie / Schrift / Logo entgittern)",
            "Nach dem Plotten wird die überschüssige Folie entgittert.",
            "После плоттерной резки лишняя плёнка выбирается (удаляется).",
            listOf("die Entgitterpinzette (пинцет для выборки)", "das Entgittermesser (нож для выборки)", "das Gitter (сетка/облой)"),
            listOf(
                WordCollocation("die Buchstaben sauber entgittern", "аккуратно выбрать буквы"),
                WordCollocation("die Innenflächen entgittern", "выбрать внутренние элементы букв (о, а, е)")
            ),
            "Приставка ent- неотделяемая → в Perfekt БЕЗ «ge»: hat entgittert. Дословно: «убрать лишнюю сетку (Gitter)»."
        ),
        "einlegen" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ein-", "legen",
            "ich lege ein", "du legst ein", "er legt ein", "legte ein", "hat eingelegt",
            "Leg die Rolle gerade ein!", "Legen Sie die Folie in den Plotter ein!",
            "+ Akk + in + Akk (Folie in den Plotter einlegen)",
            "Die Materialrolle muss gerade in den Drucker eingelegt werden.",
            "Рулон материала должен быть ровно заправлен в принтер.",
            listOf("die Einlage (вкладка)", "anlegen (настроить файл)", "auflegen (уложить сверху)"),
            listOf(
                WordCollocation("eine neue Rolle einlegen", "заправить новый рулон"),
                WordCollocation("die Klinge einlegen", "вставить лезвие")
            ),
            "Отделяемая ein- + направление куда? → in + Akkusativ (in den Plotter einlegen)."
        ),
        "aufziehen" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "auf-", "ziehen",
            "ich ziehe auf", "du ziehst auf", "er zieht auf", "zog auf", "hat aufgezogen",
            "Zieh die Folie langsam auf!", "Ziehen Sie das Transferpapier faltenfrei auf!",
            "+ Akk + auf + Akk (Folie auf die Platte aufziehen)",
            "Der Druck wird am Kaschiertisch auf Dibond aufgezogen.",
            "Печать накатывается на дибонд на ламинационном столе.",
            listOf("das Aufziehen (накатка)", "abziehen (снимать плёнку)", "überziehen (перетягивать)"),
            listOf(
                WordCollocation("auf Alu-Verbund aufziehen", "накатать на композитную панель"),
                WordCollocation("Übertragungsfolie aufziehen", "нанести монтажную плёнку")
            ),
            "Сильный глагол: ziehen – zog – gezogen → hat aufgezogen. Антоним: abziehen (снимать)."
        ),
        "zuschneiden" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "zu-", "schneiden",
            "ich schneide zu", "du schneidest zu", "er schneidet zu", "schnitt zu", "hat zugeschnitten",
            "Schneide die Platte auf Maß zu!", "Schneiden Sie die Banner gerade zu!",
            "+ Akk (Platte / Folie auf Maß zuschneiden)",
            "Die Platten werden an der Plattensäge millimetergenau zugeschnitten.",
            "Листы раскраиваются на форматно-раскроечной пиле с точностью до миллиметра.",
            listOf("der Zuschnitt (раскрой)", "der Beschnitt (вылеты)", "das Cuttermesser (макетный нож)"),
            listOf(
                WordCollocation("auf Endformat zuschneiden", "подрезать в конечный формат"),
                WordCollocation("mit dem Stahllineal zuschneiden", "подрезать по стальной линейке")
            ),
            "Сильный глагол с удвоением t: schnitt zu – hat zugeschnitten!"
        ),
        "ablüften" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ab-", "lüften",
            "ich lüfte ab", "du lüftest ab", "er lüftet ab", "lüftete ab", "hat abgelüftet",
            "Lass den Druck gut ablüften!", "Lassen Sie die Folie 24 Stunden ablüften!",
            "Intransitiv (der Druck lüftet ab) / ablüften lassen",
            "Der Druck muss vor dem Laminieren vollständig ablüften.",
            "Печать должна полностью проветриться перед ламинацией.",
            listOf("die Ablüftzeit (время просушки)", "das Ausgasen (дегазация)", "die Luft (воздух)"),
            listOf(
                WordCollocation("24 Stunden ablüften lassen", "дать просохнуть 24 часа"),
                WordCollocation("offen ablüften", "сушить в размотанном виде")
            ),
            "Чаще всего используется в конструкции mit lassen: «Wir lassen den Druck über Nacht ablüften»."
        ),

        // Stage 4
        "fräsen" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "fräsen",
            "ich fräse", "du fräst", "er fräst", "fräste", "hat gefräst",
            "Fräs die Buchstaben aus Acryl!", "Fräsen Sie die Rückwand auf der CNC!",
            "+ Akk (aus + Dat fräsen)",
            "Die Frontplatte wird auf der CNC-Fräse präzise gefräst.",
            "Лицевая панель точно фрезеруется на ЧПУ-фрезере.",
            listOf("die CNC-Fräse (ЧПУ-фрезер)", "der Fräser (фреза)", "der Fräsbuchstabe (фрезерованная буква)"),
            listOf(
                WordCollocation("aus 3 mm Dibond fräsen", "фрезеровать из дибонда 3 мм"),
                WordCollocation("eine Nut fräsen", "профрезеровать паз под гибку")
            ),
            "Основа оканчивается на -s → во 2-м лице только -t (du fräst, а не frässt!)."
        ),
        "sägen" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "sägen",
            "ich säge", "du sägst", "er sägt", "sägte", "hat gesägt",
            "Säg das Profil auf 45 Grad!", "Sägen Sie die Alu-Leiste genau ab!",
            "+ Akk (Profil / Platte sägen)",
            "Das Aluminiumprofil wird auf Gehrung gesägt.",
            "Алюминиевый профиль запиливается под углом 45°.",
            listOf("die Säge (пила)", "das Sägeblatt (пильный диск)", "absägen (отпилить)"),
            listOf(
                WordCollocation("auf Gehrung sägen", "пилить под углом 45 градусов"),
                WordCollocation("sauber ohne Ausrisse sägen", "пилить чисто без сколов")
            ),
            "Не путать с sagen (говорить)! Разница в умляуте: sagen (сказал) vs. sägen (пилить)."
        ),
        "bohren" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "bohren",
            "ich bohre", "du bohrst", "er bohrt", "bohrte", "hat gebohrt",
            "Bohr das Loch mit einem 8er Bohrer!", "Bohren Sie langsam in das Acrylglas!",
            "+ Akk (ein Loch bohren) / in + Akk",
            "Vor dem Verschrauben müssen die Löcher vorgebohrt werden.",
            "Перед свинчиванием отверстия нужно предварительно засверлить.",
            listOf("der Bohrer (сверло)", "die Bohrmaschine (дрель)", "die Bohrschablone (шаблон сверления)"),
            listOf(
                WordCollocation("ein Loch durch die Wand bohren", "просверлить отверстие сквозь стену"),
                WordCollocation("spannungsfrei in Acryl bohren", "сверлить акрил без трещин/напряжения")
            ),
            "Частые производные в цеху: vorbohren (засверлить), durchbohren (просверлить насквозь), aufbohren (рассверлить)."
        ),
        "biegen" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "biegen",
            "ich biege", "du biegst", "er biegt", "bog", "hat gebogen",
            "Bieg das Profil vorsichtig!", "Biegen Sie die Zarge im 90-Grad-Winkel!",
            "+ Akk (Profil / Zarge / Acryl biegen)",
            "Die Aluminiumzarge wird exakt nach der Buchstabenkontur gebogen.",
            "Алюминиевый борт гнётся точно по контуру буквы.",
            listOf("die Biegemaschine (гибочный станок)", "der Biegeradius (радиус гиба)", "verbiegen (погнуть/испортить)"),
            listOf(
                WordCollocation("warm biegen (Acrylglas)", "гнуть акрил с нагревом (термогибка)"),
                WordCollocation("die Aluzarge biegen", "гнуть борт объёмной буквы")
            ),
            "Сильный глагол: biegen – bog – hat gebogen."
        ),
        "entgraten" to CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ent-", "graten",
            "ich entgrate", "du entgratest", "er entgratet", "entgratete", "hat entgratet",
            "Entgrate alle scharfen Kanten!", "Entgraten Sie das Blech vor der Montage!",
            "+ Akk (Kanten / Blech / Buchstaben entgraten)",
            "Alle gefrästen Teile müssen sauber entgratet werden.",
            "Все фрезерованные детали должны быть очищены от заусенцев.",
            listOf("der Grat (заусенец)", "der Entgrater (шабер/фаскосниматель)"),
            listOf(
                WordCollocation("die Kanten entgraten", "снять заусенцы с кромок"),
                WordCollocation("das Aluminiumblech entgraten", "обработать края алюминиевого листа")
            ),
            "Неотделяемая приставка ent- → Perfekt без ge-: hat entgratet."
        ),
        "schleifen" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "schleifen",
            "ich schleife", "du schleifst", "er schleift", "schliff", "hat geschliffen",
            "Schleif die Kante glatt!", "Schleifen Sie die Schweißnaht plan!",
            "+ Akk (Oberfläche / Kante schleifen)",
            "Die Oberfläche wird vor dem Grundieren fein angeschliffen.",
            "Поверхность слегка матируется шлифовкой перед грунтовкой.",
            listOf("das Schleifpapier (наждачка)", "der Exzenterschleifer (орбитальная шлифмашина)"),
            listOf(
                WordCollocation("glatt schleifen", "отшлифовать до гладкости"),
                WordCollocation("die Acrylglas-Kante schleifen", "отшлифовать торец оргстекла")
            ),
            "Сильный глагол в значении «шлифовать/точить»: schliff – hat geschliffen."
        ),
        "kleben" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "kleben",
            "ich klebe", "du klebst", "er klebt", "klebte", "hat geklebt",
            "Kleb die LED-Module gerade ein!", "Kleben Sie das Schild mit Montagekleber!",
            "+ Akk + auf/an + Akk (куда клеим)",
            "Die Acrylglasfront wird mit Spezialkleber verklebt.",
            "Акриловое лицо вклеивается специальным клеем.",
            listOf("der Kleber (клей)", "das Klebeband (скотч)", "die Selbstklebefolie (самоклейка)", "verkleben (наносить плёнку)"),
            listOf(
                WordCollocation("auf Stoß kleben", "клеить встык"),
                WordCollocation("mit doppelseitigem Klebeband kleben", "клеить на двусторонний скотч")
            ),
            "В Werbetechnik для профессиональной оклейки плёнкой чаще говорят «verkleben», а для быстрой фиксации — «kleben / festkleben»."
        ),
        "löten" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "löten",
            "ich löte", "du lötest", "er lötet", "lötete", "hat gelötet",
            "Löte das Kabel sauber an!", "Löten Sie Plus und Minus richtig an!",
            "+ Akk (Kabel / LED-Streifen löten)",
            "Die Kontakte werden gelötet und anschließend abgedichtet.",
            "Контакты пропаиваются и затем герметизируются.",
            listOf("der Lötkolben (паяльник)", "das Lötzinn (припой)", "die Lötstelle (место пайки)"),
            listOf(
                WordCollocation("Kabel an LED-Streifen löten", "припаять кабель к LED-ленте"),
                WordCollocation("eine kalte Lötstelle nachlöten", "пропаять холодную пайку")
            ),
            "Не путать с «leiten» (проводить ток)! Löten = паять."
        ),
        "verkabeln" to CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ver-", "kabeln",
            "ich verkable", "du verkabelst", "er verkabelt", "verkabelte", "hat verkabelt",
            "Verkabel die Buchstaben parallel!", "Verkabeln Sie die Anlage nach Schaltplan!",
            "+ Akk (Leuchtkasten / Buchstaben verkabeln)",
            "Die Profilbuchstaben werden parallel verkabelt.",
            "Объёмные буквы расключаются параллельно.",
            listOf("das Kabel (кабель)", "die Verkabelung (проводка/расключение)", "der Kabelkanal (кабель-канал)"),
            listOf(
                WordCollocation("parallel verkabeln", "расключить параллельно"),
                WordCollocation("sauber im Kasten verkabeln", "аккуратно уложить проводку в коробе")
            ),
            "Неотделяемая приставка ver- → Perfekt БЕЗ «ge»: hat verkabelt."
        ),
        "ösen" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "ösen",
            "ich öse", "du öst", "er öst", "öste", "hat geöst",
            "Öse das Banner alle 50 cm!", "Ösen Sie die Plane rundum!",
            "+ Akk (ein Banner / eine Plane ösen)",
            "Das Banner wird gesäumt und rundum geöst.",
            "Баннер проклеивается по краю и люверсуется по периметру.",
            listOf("die Öse (люверс)", "die Ösenpresse (пресс для люверсов)"),
            listOf(
                WordCollocation("rundum alle 50 cm ösen", "пролюверсовать по периметру каждые 50 см"),
                WordCollocation("mit Metallösen ösen", "поставить металлические люверсы")
            ),
            "Узкопрофессиональный глагол цеха: основа на -s → du öst, er öst, Perfekt: hat geöst."
        ),
        "schweißen" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "schweißen",
            "ich schweiße", "du schweißt", "er schweißt", "schweißte", "hat geschweißt",
            "Schweiß den Rahmen sauber!", "Schweißen Sie die Ecken wasserdicht!",
            "+ Akk (Rahmen / Saum schweißen)",
            "Der Bannersaum wird mit Heißluft verschweißt.",
            "Край баннера проваривается горячим воздухом.",
            listOf("die Schweißnaht (сварной шов)", "das Schweißgerät (сварочный аппарат)", "verschweißen (спаять/проварить)"),
            listOf(
                WordCollocation("einen Alurahmen schweißen", "сварить алюминиевую раму"),
                WordCollocation("den Hohlsaum schweißen", "проварить карман на баннере")
            ),
            "Внимание: schwitzen = потеть, schweißen = сваривать (металл или ПВХ-баннер)."
        ),
        "lackieren" to CuratedVerbSpec(
            VerbPrefixType.IEREN, null, "lackieren",
            "ich lackiere", "du lackierst", "er lackiert", "lackierte", "hat lackiert",
            "Lackier das Gehäuse in RAL 7016!", "Lackieren Sie den Rahmen seidenmatt!",
            "+ Akk (Gehäuse / Rahmen in + Dat lackieren)",
            "Die Zargen werden nach Kundenwunsch in RAL-Farbe lackiert.",
            "Борта красятся по желанию клиента в цвет RAL.",
            listOf("der Lack (лак/краска)", "die Lackierung (покраска)", "der Lackstift (карандаш для подкраски)"),
            listOf(
                WordCollocation("in RAL 9005 Tiefschwarz lackieren", "покрасить в глубокий чёрный RAL 9005"),
                WordCollocation("seidenmatt lackieren", "покрасить в полуматовый")
            ),
            "Глагол на -ieren → Perfekt БЕЗ «ge»: hat lackiert."
        ),

        // Stage 5
        "folieren" to CuratedVerbSpec(
            VerbPrefixType.IEREN, null, "folieren",
            "ich foliere", "du folierst", "er foliert", "folierte", "hat foliert",
            "Foliere die Motorhaube blasenfrei!", "Folieren Sie das komplette Fahrzeug!",
            "+ Akk (Auto / Fenster / Schild folieren)",
            "Der Firmenwagen wird komplett mit gegossener Folie foliert.",
            "Служебная машина полностью оклеивается литой плёнкой.",
            listOf("die Folie (плёнка)", "die Folierung (оклейка)", "der Folierer (оклейщик)", "entfolieren (расклеить авто)"),
            listOf(
                WordCollocation("ein Auto vollfolieren", "полностью оклеить автомобиль"),
                WordCollocation("ein Schaufenster folieren", "оклеить витрину плёнкой")
            ),
            "Глагол на -ieren → Perfekt без ge-: hat foliert. Противоположное действие — entfolieren."
        ),
        "verkleben" to CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ver-", "kleben",
            "ich verklebe", "du verklebst", "er verklebt", "verklebte", "hat verklebt",
            "Verkleb die Milchglasfolie nass!", "Verkleben Sie die Folie nicht unter 10 Grad!",
            "+ Akk (Folie trocken / nass verkleben)",
            "Hochleistungsfolie wird trocken verklebt.",
            "Стойкая плёнка клеится «на сухую».",
            listOf("die Verklebung (оклейка)", "die Nassverklebung (оклейка на мокрую)", "die Trockenverklebung (сухая оклейка)"),
            listOf(
                WordCollocation("nass verkleben", "клеить на мокрую"),
                WordCollocation("blasenfrei und faltenfrei verkleben", "наклеить без пузырей и складок")
            ),
            "Приставка ver- неотделяемая → в Perfekt БЕЗ «ge»: hat verklebt."
        ),
        "rakeln" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "rakeln",
            "ich rakle", "du rakelst", "er rakelt", "rakelte", "hat gerakelt",
            "Rakel von innen nach außen!", "Rakeln Sie mit der Filzkante an!",
            "+ Akk (Folie anrakeln / Wasser herausrakeln)",
            "Das Wasser wird mit der Rakel vollständig herausgerakelt.",
            "Вода полностью выгоняется ракелем из-под плёнки.",
            listOf("die Rakel (ракель — ж.р.!)", "die Filzrakel (фетровый ракель)", "anrakeln (прикатывать)"),
            listOf(
                WordCollocation("mit gleichmäßigem Druck rakeln", "прикатывать с равномерным нажимом"),
                WordCollocation("überlappend rakeln", "прикатывать с перекрытием движений")
            ),
            "Запомните род инструмента: DIE Rakel (женский род, хотя по-русски «ракель» — он!)."
        ),
        "entfetten" to CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ent-", "fetten",
            "ich entfette", "du entfettest", "er entfettet", "entfettete", "hat entfettet",
            "Entfette alle Sicken gründlich!", "Entfetten Sie den Lack mit Isopropanol!",
            "+ Akk (Oberfläche / Lack / Glas entfetten)",
            "Vor jeder Verklebung muss der Untergrund entfettet werden.",
            "Перед любой оклейкой основание должно быть обезжирено.",
            listOf("die Entfettung (обезжиривание)", "fettfrei (обезжиренный)", "das Fett (жир)"),
            listOf(
                WordCollocation("mit Isopropanol entfetten", "обезжирить изопропиловым спиртом"),
                WordCollocation("Kanten und Gummis entfetten", "обезжирить кромки и резинки")
            ),
            "Приставка ent- всегда означает «удаление/избавление» (entfetten = убрать жир) и не получает ge-."
        ),
        "reinigen" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "reinigen",
            "ich reinige", "du reinigst", "er reinigt", "reinigte", "hat gereinigt",
            "Reinige das Glas streifenfrei!", "Reinigen Sie die Fläche vor der Montage!",
            "+ Akk (Scheibe / Untergrund reinigen)",
            "Die Glasfläche wird zuerst mechanisch mit einer Klinge gereinigt.",
            "Стекло сначала механически очищается лезвием.",
            listOf("die Reinigung (очистка)", "der Oberflächenreiniger (очиститель поверхности)", "rein (чистый)"),
            listOf(
                WordCollocation("den Untergrund gründlich reinigen", "тщательно очистить поверхность"),
                WordCollocation("mit Silikonentferner reinigen", "очистить антисиликоном")
            ),
            "Глагол без приставки → в Perfekt обычное ge-: hat gereinigt."
        ),
        "erwärmen" to CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "er-", "wärmen",
            "ich erwärme", "du erwärmst", "er erwärmt", "erwärmte", "hat erwärmt",
            "Erwärme die Folie gleichmäßig!", "Erwärmen Sie die Kante vorsichtig!",
            "+ Akk (Folie mit der Heißluftpistole erwärmen)",
            "Die Folie wird leicht erwärmt, damit sie dehnbar wird.",
            "Плёнка слегка прогревается, чтобы она стала эластичной.",
            listOf("die Wärme (тепло)", "warm (тёплый)", "aufwärmen (разогревать)"),
            listOf(
                WordCollocation("mit dem Heißluftfön erwärmen", "прогреть строительным феном"),
                WordCollocation("nicht überhitzen, nur leicht erwärmen", "не перегревать, только слегка подогреть")
            ),
            "Неотделяемая приставка er- → Perfekt без ge-: hat erwärmt."
        ),
        "tempern" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "tempern",
            "ich tempere", "du temperst", "er tempert", "temperte", "hat getempert",
            "Tempere die Sicken bei 90 Grad!", "Tempern Sie alle Kanten nach dem Folieren!",
            "+ Akk (Sicken / Kanten bei + Dat tempern)",
            "Tiefe Sicken müssen nach der Verklebung bei 90 °C getempert werden.",
            "Глубокие выштамповки после оклейки должны быть прогреты при 90 °C.",
            listOf("die Temperatur (температура)", "das Infrarot-Thermometer (пирометр)", "nacherhitzen (догревать)"),
            listOf(
                WordCollocation("die Folie bei 90 Grad tempern", "прогреть плёнку при 90 градусах"),
                WordCollocation("mit dem Infrarot-Thermometer tempern", "прогревать с контролем пирометром")
            ),
            "Важнейший термин автооклейки: tempern снимает «эффект памяти» (Memory-Effekt), чтобы плёнка не отклеилась."
        ),
        "abziehen" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ab-", "ziehen",
            "ich ziehe ab", "du ziehst ab", "er zieht ab", "zog ab", "hat abgezogen",
            "Zieh das Papier flach ab!", "Ziehen Sie die Schutzfolie erst nach der Montage ab!",
            "+ Akk (Schutzfolie / Trägerpapier abziehen)",
            "Die Übertragungsfolie wird im 180-Grad-Winkel abgezogen.",
            "Монтажная плёнка снимается под углом 180 градусов.",
            listOf("der Abzug (оттиск / снятие)", "aufziehen (накатывать)"),
            listOf(
                WordCollocation("die Schutzfolie abziehen", "снять защитную плёнку"),
                WordCollocation("alte Werbung abziehen", "снять старую плёнку с кузова/стекла")
            ),
            "Отделяемая приставка ab- + сильный корень ziehen (zog – gezogen) → hat abgezogen."
        ),
        "anstechen" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "an-", "stechen",
            "ich steche an", "du stichst an", "er sticht an", "stach an", "hat angestochen",
            "Stich die Blase am Rand an!", "Stechen Sie Luftblasen nur mit einer feinen Nadel an!",
            "+ Akk (eine Luftblase anstechen)",
            "Kleine Luftblasen werden seitlich angestochen und ausgerakelt.",
            "Мелкие пузыри воздуха прокалываются сбоку и выгоняются ракелем.",
            listOf("der Stich (укол/прокол)", "die Entlüftungsnadel (игла для прокола пузырей)"),
            listOf(
                WordCollocation("eine Luftblase anstechen", "проколоть воздушный пузырь"),
                WordCollocation("schräg am Rand anstechen", "проколоть под углом у самого края")
            ),
            "Сильный глагол с изменением гласной e → i: du stichst an, Imperativ: Stich an!, Perfekt: hat angestochen."
        ),

        // Stage 6
        "montieren" to CuratedVerbSpec(
            VerbPrefixType.IEREN, null, "montieren",
            "ich montiere", "du montierst", "er montiert", "montierte", "hat montiert",
            "Montiere das Schild waagerecht!", "Montieren Sie den Kasten über dem Eingang!",
            "+ Akk + an/auf + Dat (где) / Akk (куда)",
            "Die Leuchtanlage wird in vier Metern Höhe montiert.",
            "Световая вывеска монтируется на высоте 4 метров.",
            listOf("die Montage (монтаж)", "der Monteur (монтажник)", "demontieren (демонтировать)"),
            listOf(
                WordCollocation("an der Fassade montieren", "монтировать на фасаде"),
                WordCollocation("mit Hubsteiger montieren", "монтировать с автовышки")
            ),
            "Глагол на -ieren → Perfekt БЕЗ «ge»: hat montiert."
        ),
        "befestigen" to CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "be-", "festigen",
            "ich befestige", "du befestigst", "er befestigt", "befestigte", "hat befestigt",
            "Befestige die Halterung sicher!", "Befestigen Sie die Banner mit Spanngummis!",
            "+ Akk + an/mit + Dat",
            "Die Profilbuchstaben werden mit Gewindestangen befestigt.",
            "Объёмные буквы крепятся на резьбовые шпильки.",
            listOf("die Befestigung (крепление)", "das Befestigungsmaterial (крепёж)", "fest (прочный)"),
            listOf(
                WordCollocation("mit Verbundmörtel befestigen", "закрепить на химический анкер"),
                WordCollocation("sturmsicher befestigen", "закрепить ветроустойчиво")
            ),
            "Неотделяемая be- → в Perfekt без ge-: hat befestigt."
        ),
        "ausrichten" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "aus-", "richten",
            "ich richte aus", "du richtest aus", "er richtet aus", "richtete aus", "hat ausgerichtet",
            "Richte die Buchstaben gerade aus!", "Richten Sie das Schild mit der Wasserwaage aus!",
            "+ Akk (Schild / Schrift waagerecht ausrichten)",
            "Vor dem Bohren wird die Schablone mit dem Laser ausgerichtet.",
            "Перед сверлением шаблон выравнивается по лазеру.",
            listOf("die Ausrichtung (выравнивание)", "gerade (ровно)", "waagerecht (горизонтально)"),
            listOf(
                WordCollocation("mit der Wasserwaage ausrichten", "выровнять по пузырьковому уровню"),
                WordCollocation("mittig über dem Eingang ausrichten", "отцентровать ровно над входом")
            ),
            "Отделяемая aus- + корень на -t: du richtest aus, Perfekt: hat ausgerichtet."
        ),
        "dübeln" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "dübeln",
            "ich düble", "du dübelst", "er dübelt", "dübelte", "hat gedübelt",
            "Dübel die Schiene sauber an!", "Dübeln Sie die Halterung in den Beton!",
            "+ Akk + in + Akk (в стену)",
            "Bei Ziegelmauerwerk wird mit Siebhülsen gedübelt.",
            "В пустотелый кирпич крепление выполняется с сетчатыми гильзами.",
            listOf("der Dübel (дюбель)", "andübeln (придюбелить)", "der Schwerlastdübel (силовой анкер)"),
            listOf(
                WordCollocation("in Beton dübeln", "крепить на дюбели в бетон"),
                WordCollocation("mit 10er Dübeln befestigen", "закрепить на дюбели-десятки")
            ),
            "Глагол от существительного der Dübel (м.р.). Perfekt: hat gedübelt."
        ),
        "verschrauben" to CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "ver-", "schrauben",
            "ich verschraube", "du verschraubst", "er verschraubt", "verschraubte", "hat verschraubt",
            "Verschraube alle vier Ecken!", "Verschrauben Sie die Abdeckung sicher!",
            "+ Akk + mit + Dat",
            "Der Deckel des Leuchtkastens wird seitlich verschraubt.",
            "Крышка лайтбокса прикручивается сбоку винтами.",
            listOf("die Schraube (винт/саморез)", "der Akkuschrauber (шуруповёрт)", "die Verschraubung (винтовое соединение)"),
            listOf(
                WordCollocation("mit Edelstahlschrauben verschrauben", "скрутить винтами из нержавейки"),
                WordCollocation("fest mit der Unterkonstruktion verschrauben", "надёжно прикрутить к раме")
            ),
            "Приставка ver- неотделяемая → без ge- в Perfekt: hat verschraubt."
        ),
        "anschließen" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "an-", "schließen",
            "ich schließe an", "du schließt an", "er schließt an", "schloss an", "hat angeschlossen",
            "Schließ das Netzteil richtig an!", "Schalten Sie erst die Spannung ab, dann schließen Sie an!",
            "+ Akk + an + Akk (Netzteil an 230V anschließen)",
            "Die Lichtwerbung darf nur von einer Elektrofachkraft angeschlossen werden.",
            "Световая реклама может подключаться к 230В только квалифицированным электриком.",
            listOf("der Stromanschluss (подключение питания)", "die Anschlussleitung (питающий кабель)"),
            listOf(
                WordCollocation("das Netzteil an 230V anschließen", "подключить блок питания к 230В"),
                WordCollocation("polrichtig anschließen", "подключить с соблюдением полярности (+/-)")
            ),
            "Сильный глагол schließen (schloss – geschlossen) → hat angeschlossen."
        ),
        "absperren" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ab-", "sperren",
            "ich sperre ab", "du sperrst ab", "er sperrt ab", "sperrte ab", "hat abgesperrt",
            "Sperr den Gehweg unten ab!", "Sperren Sie die Arbeitszone mit Hütchen ab!",
            "+ Akk (Bereich / Gehweg absperren)",
            "Der Gefahrenbereich unter dem Steiger muss immer abgesperrt werden.",
            "Опасная зона под автовышкой всегда должна быть огорожена.",
            listOf("die Absperrung (ограждение)", "das Absperrband (сигнальная лента)", "der Leitkegel (дорожный конус)"),
            listOf(
                WordCollocation("den Gehweg mit Absperrband absperren", "огородить тротуар сигнальной лентой"),
                WordCollocation("den Arbeitsbereich absperren", "огородить зону монтажа")
            ),
            "Отделяемая приставка ab- → Perfekt: hat abgesperrt. Важно для охраны труда (BG Bau)."
        ),
        "abdichten" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ab-", "dichten",
            "ich dichte ab", "du dichtest ab", "er dichtet ab", "dichtete ab", "hat abgedichtet",
            "Dichte alle Bohrlöcher ab!", "Dichten Sie den Kabeleingang mit Silikon ab!",
            "+ Akk + mit + Dat",
            "Alle Durchdringungen in der Außenwand müssen wasserdicht abgedichtet werden.",
            "Все проходки в наружной стене должны быть водонепроницаемо загерметизированы.",
            listOf("die Abdichtung (герметизация)", "die Dichtung (уплотнитель)", "wasserdicht (водонепроницаемый)"),
            listOf(
                WordCollocation("mit neutralem Silikon abdichten", "загерметизировать нейтральным силиконом"),
                WordCollocation("gegen Regenwasser abdichten", "загерметизировать от дождевой воды")
            ),
            "Отделяемая приставка ab- + основа на -t → du dichtest ab, Perfekt: hat abgedichtet."
        ),

        // Stage 7
        "prüfen" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "prüfen",
            "ich prüfe", "du prüfst", "er prüft", "prüfte", "hat geprüft",
            "Prüf die Ausleuchtung!", "Prüfen Sie alle Befestigungen!",
            "+ Akk (Funktion / Spannung / Ausleuchtung prüfen)",
            "Nach der Montage wird die gleichmäßige Ausleuchtung geprüft.",
            "После монтажа проверяется равномерность засветки.",
            listOf("die Prüfung (проверка)", "der Spannungsprüfer (тестер напряжения)", "überprüfen (проконтролировать)"),
            listOf(
                WordCollocation("die Funktion der LEDs prüfen", "проверить работу светодиодов"),
                WordCollocation("auf Festigkeit prüfen", "проверить на прочность крепления")
            ),
            "Базовый глагол: hat geprüft. С приставкой über- (überprüfen) — неотделяемый (hat überprüft)."
        ),
        "abnehmen" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "ab-", "nehmen",
            "ich nehme ab", "du nimmst ab", "er nimmt ab", "nahm ab", "hat abgenommen",
            "Nimm die Haube vorsichtig ab!", "Nehmen Sie die Anlage bitte heute ab!",
            "+ Akk (Anlage / Arbeit / Haube abnehmen)",
            "Die fertige Werbeanlage wurde ohne Mängel abgenommen.",
            "Готовая рекламная установка была принята без замечаний.",
            listOf("die Abnahme (приёмка)", "das Abnahmeprotokoll (акт приёмки)"),
            listOf(
                WordCollocation("die Montage abnehmen", "принять монтажные работы"),
                WordCollocation("die Acrylhaube abnehmen", "снять акриловую крышку короба")
            ),
            "Внимание на два рабочих значения: 1) принимать работу (у заказчика), 2) снимать крышку/элемент."
        ),
        "unterschreiben" to CuratedVerbSpec(
            VerbPrefixType.INSEPARABLE, "unter-", "schreiben",
            "ich unterschreibe", "du unterschreibst", "er unterschreibt", "unterschrieb", "hat unterschrieben",
            "Unterschreib bitte hier!", "Unterschreiben Sie bitte das Protokoll!",
            "+ Akk (Abnahmeprotokoll / Lieferschein unterschreiben)",
            "Der Montageschein muss vom Kunden vor Ort unterschrieben werden.",
            "Монтажный лист должен быть подписан клиентом на объекте.",
            listOf("die Unterschrift (подпись)", "schreiben (писать)"),
            listOf(
                WordCollocation("das Abnahmeprotokoll unterschreiben", "подписать акт сдачи-приёмки"),
                WordCollocation("den Lieferschein unterschreiben", "подписать накладную")
            ),
            "Ловушка B1! Приставка unter- в unterschreiben НЕОТДЕЛЯЕМАЯ (ударение на schreib) → Perfekt БЕЗ «ge»: hat unterschrieben!"
        ),
        "ausbessern" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "aus-", "bessern",
            "ich bessere aus", "du besserst aus", "er bessert aus", "besserte aus", "hat ausgebessert",
            "Bessere den kleinen Kratzer aus!", "Bessern Sie die Lackstelle kurz aus!",
            "+ Akk (Kratzer / Farbabplatzer ausbessern)",
            "Kleine Transportschäden können vor Ort ausgebessert werden.",
            "Мелкие следы транспортировки можно подправить на объекте.",
            listOf("die Ausbesserung (исправление/подкраска)", "nachbessern (устранить дефект по гарантии)"),
            listOf(
                WordCollocation("einen Farbabplatzer ausbessern", "подкрасить скол краски"),
                WordCollocation("mit RAL-Lackstift ausbessern", "подправить корректором в цвет RAL")
            ),
            "Отделяемая приставка aus- → Perfekt: hat ausgebessert."
        ),
        "austauschen" to CuratedVerbSpec(
            VerbPrefixType.SEPARABLE, "aus-", "tauschen",
            "ich tausche aus", "du tauschst aus", "er tauscht aus", "tauschte aus", "hat ausgetauscht",
            "Tausch das defekte Netzteil aus!", "Tauschen Sie alle alten Leuchtstoffröhren aus!",
            "+ Akk (Netzteil / Modul gegen + Akk austauschen)",
            "Alte Leuchtstoffröhren werden heute gegen sparsame LEDs ausgetauscht.",
            "Старые люминесцентные лампы сегодня заменяются на экономичные LED.",
            listOf("der Austausch (замена)", "wechseln (менять)"),
            listOf(
                WordCollocation("ein defektes Netzteil austauschen", "заменить неисправный блок питания"),
                WordCollocation("auf LED austauschen / umrüsten", "перевести/заменить на светодиоды")
            ),
            "Отделяемая aus- + tauschen → hat ausgetauscht. Частый синоним в цеху: wechseln."
        ),
        "warten" to CuratedVerbSpec(
            VerbPrefixType.SIMPLE, null, "warten",
            "ich warte", "du wartest", "er wartet", "wartete", "hat gewartet",
            "Warte die Anlage einmal jährlich!", "Warten Sie die Lichtreklame regelmäßig!",
            "+ Akk (обслуживать!) vs. auf + Akk (ждать)",
            "Die gesamte Lichtwerbeanlage wird einmal im Jahr gewartet.",
            "Вся световая вывеска проходит техобслуживание раз в год.",
            listOf("die Wartung (техобслуживание)", "der Wartungsvertrag (договор на сервис)", "wartungsarm (не требующий частого сервиса)"),
            listOf(
                WordCollocation("eine Lichtwerbeanlage warten", "обслуживать световую вывеску"),
                WordCollocation("auf die Druckfreigabe warten", "ждать утверждения макета")
            ),
            "Огромная ловушка B1! warten + AKK (без предлога) = технически обслуживать! warten + AUF + Akk = ждать."
        ),
        "demontieren" to CuratedVerbSpec(
            VerbPrefixType.IEREN, null, "demontieren",
            "ich demontiere", "du demontierst", "er demontiert", "demontierte", "hat demontiert",
            "Demontiere den alten Kasten!", "Demontieren Sie zuerst die Stromversorgung!",
            "+ Akk (alte Anlage / Schild demontieren)",
            "Die alte Werbeanlage wird fachgerecht demontiert und entsorgt.",
            "Старая рекламная конструкция грамотно демонтируется и утилизируется.",
            listOf("die Demontage (демонтаж)", "montieren (монтировать)", "entsorgen (утилизировать)"),
            listOf(
                WordCollocation("eine alte Leuchtreklame demontieren", "демонтировать старую вывеску"),
                WordCollocation("rückstandslos demontieren", "демонтировать без следов")
            ),
            "Глагол на -ieren → Perfekt без ge-: hat demontiert."
        )
    ) + DeepExtraSpecs.extraCuratedVerbs

    /**
     * Curated Russian→German gender traps (where Russian noun gender differs from German article).
     */
    private val curatedGenderTraps: Map<String, String> = mapOf(
        "rakel" to "В русском «ракель» — муж. рода (он), а в немецком строго DIE Rakel (женский род)!",
        "banner" to "В русском «баннер» — муж. рода (он), а в немецком DAS Banner (средний род)!",
        "led-modul" to "В русском «модуль» — муж. рода (он), а в немецком DAS Modul (средний род)!",
        "netzteil" to "В русском «блок питания» — муж. рода, но корень das Teil (деталь) даёт DAS Netzteil!",
        "aufmaß" to "В русском «замер» — муж. рода, но корень das Maß (мера) даёт DAS Aufmaß!",
        "lasermessgerät" to "В русском «дальномер» — муж. рода, но корень das Gerät (прибор) всегда даёт DAS!",
        "cuttermesser" to "В русском «нож» — муж. рода, но das Messer в немецком среднего рода → DAS Cuttermesser!",
        "acrylglas" to "В русском «акрил» — муж. рода, но базовое слово das Glas (стекло) → DAS Acrylglas!",
        "heißluftpistole" to "В русском «фен» — муж. рода, но базовое слово die Pistole → DIE Heißluftpistole!",
        "entgitterpinzette" to "В русском «пинцет» — муж. рода, но die Pinzette (на -e) → DIE Entgitterpinzette!",
        "abnahmeprotokoll" to "В русском «акт / протокол» — муж. рода, но в немецком DAS Protokoll (средний род)!",
        "rollgerüst" to "В русском «леса» (мн.ч.) или «вышка-тура» (ж.р.), а в немецком DAS Gerüst (средний род)!",
        "fassade" to "В русском «фасад» — муж. рода, а в немецком DIE Fassade (женский род, окончание -e)!",
        "bohrschablone" to "В русском «шаблон / трафарет» — муж. рода, а в немецком DIE Schablone (женский род)!",
        "fotomontage" to "В русском «фотомонтаж» — муж. рода, но суффикс -age всегда даёт DIE Fotomontage!"
    ) + DeepExtraSpecs.extraGenderTraps

    private val curatedNounMorphemes: Map<String, List<MorphemePart>> = mapOf(
        "aufmaß" to listOf(
            MorphemePart("auf", "Приставка", "на / фиксация вверх"),
            MorphemePart("das Maß", "Корень (Grundwort)", "мера, размер → задаёт род DAS", isHead = true)
        ),
        "lasermessgerät" to listOf(
            MorphemePart("Laser", "Определяющее слово", "лазерный"),
            MorphemePart("mess(en)", "Глагольный корень", "измерять"),
            MorphemePart("das Gerät", "Корень (Grundwort)", "прибор → задаёт род DAS", isHead = true)
        ),
        "kostenvoranschlag" to listOf(
            MorphemePart("Kosten", "Сущ. во мн.ч.", "расходы, затраты"),
            MorphemePart("vor", "Приставка", "предварительно"),
            MorphemePart("der Anschlag", "Корень (Grundwort)", "прикидка, смета → род DER", isHead = true)
        ),
        "korrekturabzug" to listOf(
            MorphemePart("Korrektur", "Определяющее слово", "корректура, правка"),
            MorphemePart("der Abzug", "Корень (Grundwort)", "оттиск, контрольная копия → DER", isHead = true)
        ),
        "vektorgrafik" to listOf(
            MorphemePart("Vektor", "Определяющее слово", "вектор (кривые)"),
            MorphemePart("die Grafik", "Корень (Grundwort)", "графика → род DIE", isHead = true)
        ),
        "schneideplotter" to listOf(
            MorphemePart("schneid(en)", "Глагольный корень", "резать"),
            MorphemePart("-e-", "Соединительный элемент", "Fugenelement"),
            MorphemePart("der Plotter", "Корень (Grundwort)", "плоттер (-er → DER)", isHead = true)
        ),
        "großformatdrucker" to listOf(
            MorphemePart("Groß-", "Прилагательное", "большой, широкий"),
            MorphemePart("Format", "Существительное", "формат"),
            MorphemePart("der Drucker", "Корень (Grundwort)", "принтер (-er → DER)", isHead = true)
        ),
        "entgitterpinzette" to listOf(
            MorphemePart("entgittern", "Глагол", "выбирать плёнку"),
            MorphemePart("die Pinzette", "Корень (Grundwort)", "пинцет (-e → DIE)", isHead = true)
        ),
        "übertragungsfolie" to listOf(
            MorphemePart("Übertragung", "Существительное", "перенос"),
            MorphemePart("-s-", "Соединительный -s-", "после -ung всегда ставится -s-"),
            MorphemePart("die Folie", "Корень (Grundwort)", "плёнка → род DIE", isHead = true)
        ),
        "cuttermesser" to listOf(
            MorphemePart("Cutter", "Англицизм", "резак"),
            MorphemePart("das Messer", "Корень (Grundwort)", "нож → род DAS", isHead = true)
        ),
        "acrylglas" to listOf(
            MorphemePart("Acryl", "Материал", "акрил (ПММА)"),
            MorphemePart("das Glas", "Корень (Grundwort)", "стекло → род DAS", isHead = true)
        ),
        "alu-verbundplatte" to listOf(
            MorphemePart("Alu-", "Сокращение", "алюминий"),
            MorphemePart("Verbund", "Существительное", "композит / сэндвич"),
            MorphemePart("die Platte", "Корень (Grundwort)", "плита, лист → род DIE", isHead = true)
        ),
        "leuchtkasten" to listOf(
            MorphemePart("leucht(en)", "Глагольный корень", "светиться"),
            MorphemePart("der Kasten", "Корень (Grundwort)", "короб, ящик → род DER", isHead = true)
        ),
        "profilbuchstaben" to listOf(
            MorphemePart("Profil", "Определяющее слово", "профиль (борт буквы)"),
            MorphemePart("die Buchstaben", "Корень (Pl)", "буквы (мн.ч. → всегда DIE)", isHead = true)
        ),
        "led-modul" to listOf(
            MorphemePart("LED", "Аббревиатура", "светодиод"),
            MorphemePart("das Modul", "Корень (Grundwort)", "модуль → род DAS", isHead = true)
        ),
        "netzteil" to listOf(
            MorphemePart("Netz", "Существительное", "электросеть"),
            MorphemePart("das Teil", "Корень (Grundwort)", "узел, деталь → род DAS", isHead = true)
        ),
        "heißluftpistole" to listOf(
            MorphemePart("heiß", "Прилагательное", "горячий"),
            MorphemePart("Luft", "Существительное", "воздух"),
            MorphemePart("die Pistole", "Корень (Grundwort)", "пистолет → род DIE", isHead = true)
        ),
        "selbstklebefolie" to listOf(
            MorphemePart("selbst", "Наречие", "само-"),
            MorphemePart("klebe(n)", "Глагольный корень", "клеиться"),
            MorphemePart("die Folie", "Корень (Grundwort)", "плёнка → род DIE", isHead = true)
        ),
        "nassverklebung" to listOf(
            MorphemePart("nass", "Прилагательное", "мокрый"),
            MorphemePart("verkleb(en)", "Глагол", "приклеивать"),
            MorphemePart("-ung", "Суффикс рода", "100% женский род → DIE", isHead = true)
        ),
        "verbundmörtel" to listOf(
            MorphemePart("Verbund", "Существительное", "связующий состав"),
            MorphemePart("der Mörtel", "Корень (Grundwort)", "раствор / анкерная масса → DER", isHead = true)
        ),
        "hubsteiger" to listOf(
            MorphemePart("Hub", "Существительное", "подъём"),
            MorphemePart("der Steiger", "Корень (Grundwort)", "подъёмник (-er → DER)", isHead = true)
        ),
        "absturzsicherung" to listOf(
            MorphemePart("Absturz", "Существительное", "падение с высоты"),
            MorphemePart("die Sicherung", "Корень (Grundwort)", "страховка (-ung → DIE)", isHead = true)
        ),
        "abnahmeprotokoll" to listOf(
            MorphemePart("Abnahme", "Существительное", "приёмка работ"),
            MorphemePart("das Protokoll", "Корень (Grundwort)", "акт, протокол → DAS", isHead = true)
        ),
        "farbabplatzer" to listOf(
            MorphemePart("Farb(e)", "Существительное", "краска"),
            MorphemePart("abplatz(en)", "Глагол", "отскакивать, отслаиваться"),
            MorphemePart("-er", "Суффикс результата", "скол (-er → DER)", isHead = true)
        ),
        "bohrschablone" to listOf(
            MorphemePart("bohr(en)", "Глагольный корень", "сверлить"),
            MorphemePart("die Schablone", "Корень (Grundwort)", "шаблон (-e → DIE)", isHead = true)
        ),
        "abstandshalter" to listOf(
            MorphemePart("Abstand", "Существительное", "дистанция, отступ"),
            MorphemePart("-s-", "Соединительный -s-", "Fugenelement"),
            MorphemePart("der Halter", "Корень (Grundwort)", "держатель (-er → DER)", isHead = true)
        ),
        "akkuschrauber" to listOf(
            MorphemePart("Akku", "Сокращение", "аккумулятор"),
            MorphemePart("der Schrauber", "Корень (Grundwort)", "шуруповёрт (-er → DER)", isHead = true)
        ),
        "untergrund" to listOf(
            MorphemePart("unter", "Предлог/приставка", "под, нижний слой"),
            MorphemePart("der Grund", "Корень (Grundwort)", "основание, грунт → DER", isHead = true)
        ),
        "fotomontage" to listOf(
            MorphemePart("Foto", "Существительное", "фотография объекта"),
            MorphemePart("die Montage", "Корень (Grundwort)", "монтаж (-age → DIE)", isHead = true)
        ),
        "druckfreigabe" to listOf(
            MorphemePart("Druck", "Существительное", "печать"),
            MorphemePart("frei", "Прилагательное", "свободно / разрешено"),
            MorphemePart("die Gabe", "Корень (Grundwort)", "выдача, разрешение → DIE", isHead = true)
        ),
        "spannungsprüfer" to listOf(
            MorphemePart("Spannung", "Существительное", "напряжение (В)"),
            MorphemePart("-s-", "Соединительный -s-", "после -ung всегда -s-"),
            MorphemePart("der Prüfer", "Корень (Grundwort)", "тестер (-er → DER)", isHead = true)
        ),
        "kantenversiegelung" to listOf(
            MorphemePart("Kante", "Существительное", "край плёнки"),
            MorphemePart("-n-", "Соединительный -n-", "Fugenelement"),
            MorphemePart("die Versiegelung", "Корень (Grundwort)", "герметизация (-ung → DIE)", isHead = true)
        ),
        "rollgerüst" to listOf(
            MorphemePart("roll(en)", "Глагольный корень", "катиться (на колёсах)"),
            MorphemePart("das Gerüst", "Корень (Grundwort)", "строительные леса → DAS", isHead = true)
        )
    )

    private val separablePrefixes = listOf(
        "zurück", "zusammen", "weiter", "vorbei", "heraus", "herein", "hinaus",
        "auf", "aus", "ein", "vor", "weg", "ab", "an", "um", "zu", "bei", "mit", "nach", "frei", "fest", "los"
    )
    private val inseparablePrefixes = listOf("emp", "ent", "ver", "zer", "miss", "be", "er", "ge")

    fun analyze(word: WordEntity): DeepWordAnalysis {
        val key = word.germanWord.trim().lowercase()
        val type = word.parsedType

        return when (type) {
            WordType.VERB -> buildVerbAnalysis(word, key)
            WordType.ADJECTIVE -> buildAdjectiveAnalysis(word, key)
            WordType.PHRASE -> buildPhraseAnalysis(word, key)
            else -> buildNounOrPhraseAnalysis(word, key, type)
        }
    }

    private fun buildAdjectiveAnalysis(word: WordEntity, key: String): DeepWordAnalysis {
        val morphemes = deriveFallbackMorphemes(word)
        val curated = DeepExtraSpecs.curatedAdjectives[key]
        val profile = curated ?: AdjectiveAnalysisProfile(
            antonymDe = null,
            antonymRu = null,
            collocations = listOfNotNull(
                word.exampleDe.takeIf { it.isNotBlank() }?.let { WordCollocation(it, word.exampleRu) }
            ),
            usageTipRu = "Используется как характеристика качества поверхности, материала или состояния на этапе «${word.parsedStage.shortChipRu}»."
        )
        return DeepWordAnalysis(
            word = word,
            morphemes = morphemes,
            isCompound = morphemes.size >= 2,
            genderRuleTitleRu = null,
            genderRuleExplanationRu = null,
            genderTrapWarningRu = null,
            declensionRows = emptyList(),
            verbProfile = null,
            adjectiveProfile = profile,
            phraseProfile = null,
            wordFamily = listOfNotNull(
                word.workshopTerm.takeIf { it.isNotBlank() }?.let { "В цеху: $it" },
                profile.antonymDe?.let { "Антоним: $it" }
            ),
            collocations = profile.collocations,
            pitfallNoteRu = profile.usageTipRu,
            productiveStemTag = "Прил."
        )
    }

    private fun buildPhraseAnalysis(word: WordEntity, key: String): DeepWordAnalysis {
        val morphemes = deriveFallbackMorphemes(word)
        val curated = DeepExtraSpecs.curatedPhrases[key]
        val profile = curated ?: PhraseAnalysisProfile(
            literalMeaningRu = word.russianTranslation,
            whenUsedRu = "Живое рабочее выражение на этапе «${word.parsedStage.titleRu}».",
            registerNoteRu = "Устойчивая цеховая связка — запоминайте целиком с предлогом и глаголом."
        )
        return DeepWordAnalysis(
            word = word,
            morphemes = morphemes,
            isCompound = morphemes.size >= 2,
            genderRuleTitleRu = null,
            genderRuleExplanationRu = null,
            genderTrapWarningRu = null,
            declensionRows = emptyList(),
            verbProfile = null,
            adjectiveProfile = null,
            phraseProfile = profile,
            wordFamily = listOfNotNull(
                word.workshopTerm.takeIf { it.isNotBlank() }?.let { "Синоним в цеху: $it" }
            ),
            collocations = listOfNotNull(
                word.exampleDe.takeIf { it.isNotBlank() }?.let { WordCollocation(it, word.exampleRu) }
            ),
            pitfallNoteRu = profile.registerNoteRu,
            productiveStemTag = "Фраза"
        )
    }

    private fun buildVerbAnalysis(word: WordEntity, key: String): DeepWordAnalysis {
        val spec = curatedVerbs[key]
        if (spec != null) {
            val morphemes = buildList {
                if (!spec.prefix.isNullOrBlank()) {
                    add(
                        MorphemePart(
                            text = spec.prefix,
                            roleRu = spec.prefixType.titleRu,
                            meaningRu = prefixMeaningRu(spec.prefix)
                        )
                    )
                }
                add(
                    MorphemePart(
                        text = spec.stem,
                        roleRu = "Основной глагол",
                        meaningRu = word.russianTranslation,
                        isHead = true
                    )
                )
            }
            val profile = VerbGrammarProfile(
                prefixType = spec.prefixType,
                prefixPart = spec.prefix,
                stemPart = spec.stem,
                praesensIch = spec.ich,
                praesensDu = spec.du,
                praesensErSieEs = spec.er,
                praesensWir = "wir ${word.germanWord}",
                praeteritumEr = "er/es ${spec.praet}",
                perfekt = spec.perfekt,
                imperativDu = spec.impDu,
                imperativSie = spec.impSie,
                rektion = spec.rektion,
                passivOrModalDe = spec.passivDe,
                passivOrModalRu = spec.passivRu
            )
            return DeepWordAnalysis(
                word = word,
                morphemes = morphemes,
                isCompound = !spec.prefix.isNullOrBlank(),
                genderRuleTitleRu = null,
                genderRuleExplanationRu = null,
                genderTrapWarningRu = null,
                declensionRows = emptyList(),
                verbProfile = profile,
                wordFamily = spec.family,
                collocations = spec.collocations,
                pitfallNoteRu = spec.pitfall,
                productiveStemTag = spec.prefixType.badgeRu
            )
        }

        // Fallback rule-based German verb grammar analyzer for custom verbs
        val clean = word.germanWord.trim()
        val lower = clean.lowercase()
        val isIeren = lower.endsWith("ieren")
        val sepPrefix = if (!isIeren) separablePrefixes.firstOrNull { lower.startsWith(it) && lower.length > it.length + 2 } else null
        val insepPrefix = if (!isIeren && sepPrefix == null) {
            inseparablePrefixes.firstOrNull { lower.startsWith(it) && lower.length > it.length + 2 }
        } else null

        val prefixType = when {
            isIeren -> VerbPrefixType.IEREN
            sepPrefix != null -> VerbPrefixType.SEPARABLE
            insepPrefix != null -> VerbPrefixType.INSEPARABLE
            else -> VerbPrefixType.SIMPLE
        }
        val activePrefix = sepPrefix ?: insepPrefix
        val baseVerb = if (activePrefix != null) clean.drop(activePrefix.length) else clean
        val stem = when {
            baseVerb.endsWith("en") -> baseVerb.dropLast(2)
            baseVerb.endsWith("n") -> baseVerb.dropLast(1)
            else -> baseVerb
        }
        val needsE = stem.endsWith("t") || stem.endsWith("d") || stem.endsWith("chn")
        val endDu = if (stem.endsWith("s") || stem.endsWith("ß") || stem.endsWith("z")) "t" else if (needsE) "est" else "st"
        val endEr = if (needsE) "et" else "t"

        val fullStem = if (insepPrefix != null) "$insepPrefix$stem" else stem
        val ichForm = if (sepPrefix != null) "ich ${stem}e $sepPrefix" else "ich ${fullStem}e"
        val duForm = if (sepPrefix != null) "du $stem$endDu $sepPrefix" else "du $fullStem$endDu"
        val erForm = if (sepPrefix != null) "er $stem$endEr $sepPrefix" else "er $fullStem$endEr"
        val praetForm = if (sepPrefix != null) "er ${stem}${if (needsE) "ete" else "te"} $sepPrefix" else "er ${fullStem}${if (needsE) "ete" else "te"}"
        val computedPerfekt = word.grammarForm.ifBlank {
            when (prefixType) {
                VerbPrefixType.SEPARABLE -> "hat ${sepPrefix}ge$stem$endEr"
                VerbPrefixType.INSEPARABLE, VerbPrefixType.IEREN -> "hat $fullStem$endEr"
                VerbPrefixType.SIMPLE -> "hat ge$stem$endEr"
            }
        }
        val impDu = if (sepPrefix != null) {
            "${stem.replaceFirstChar { it.uppercase() }} bitte $sepPrefix!"
        } else {
            "${fullStem.replaceFirstChar { it.uppercase() }} das bitte!"
        }
        val impSie = if (sepPrefix != null) {
            "${baseVerb.replaceFirstChar { it.uppercase() }} Sie bitte $sepPrefix!"
        } else {
            "${clean.replaceFirstChar { it.uppercase() }} Sie das bitte!"
        }

        val morphemes = buildList {
            if (activePrefix != null) {
                add(MorphemePart("$activePrefix-", prefixType.titleRu, prefixMeaningRu("$activePrefix-")))
            }
            add(MorphemePart(baseVerb, "Корень глагола", word.russianTranslation, isHead = true))
        }

        val profile = VerbGrammarProfile(
            prefixType = prefixType,
            prefixPart = activePrefix?.let { "$it-" },
            stemPart = baseVerb,
            praesensIch = ichForm,
            praesensDu = duForm,
            praesensErSieEs = erForm,
            praesensWir = "wir $clean",
            praeteritumEr = praetForm,
            perfekt = computedPerfekt,
            imperativDu = impDu,
            imperativSie = impSie,
            rektion = "+ Akk (прямое дополнение)",
            passivOrModalDe = "Das muss heute noch $clean werden.".replace("$clean werden", "${computedPerfekt.removePrefix("hat ").removePrefix("ist ")} werden"),
            passivOrModalRu = "Это нужно выполнить ещё сегодня."
        )

        return DeepWordAnalysis(
            word = word,
            morphemes = morphemes,
            isCompound = activePrefix != null,
            genderRuleTitleRu = null,
            genderRuleExplanationRu = null,
            genderTrapWarningRu = null,
            declensionRows = emptyList(),
            verbProfile = profile,
            wordFamily = listOfNotNull(
                word.workshopTerm.takeIf { it.isNotBlank() }?.let { "В цеху: $it" },
                "das ${clean.replaceFirstChar { it.uppercase() }} (процесс действия)"
            ),
            collocations = listOfNotNull(
                word.exampleDe.takeIf { it.isNotBlank() }?.let { WordCollocation(it, word.exampleRu) }
            ),
            pitfallNoteRu = prefixType.ruleSummaryRu,
            productiveStemTag = prefixType.badgeRu
        )
    }

    private fun buildNounOrPhraseAnalysis(
        word: WordEntity,
        key: String,
        type: WordType
    ): DeepWordAnalysis {
        val morphemes = curatedNounMorphemes[key] ?: deriveFallbackMorphemes(word)
        val isCompound = morphemes.size >= 2

        val (genderTitle, genderExplanation) = deriveGenderRule(word, type, isCompound)
        val genderTrap = curatedGenderTraps[key]
        val declensions = if (type.hasArticle) buildNounDeclension(word, type) else emptyList()
        val stemTag = detectProductiveStem(key)
        val family = buildNounWordFamily(word, key)
        val collocations = buildNounCollocations(word, type)
        val pitfall = genderTrap ?: when {
            isCompound -> "Правило Komposita: артикль и множественное число ВСЕГДА определяет последнее слово (${morphemes.lastOrNull()?.text ?: word.germanWord})."
            type == WordType.DER -> "Мужской род (der): в Akkusativ артикль меняется на DEN («Ich brauche den ${word.germanWord}»)."
            type == WordType.DIE -> "Женский род (die): в Dativ артикль меняется на DER («mit der ${word.germanWord}»)."
            type == WordType.DAS -> "Средний род (das): в Dativ артикль меняется на DEM («mit dem ${word.germanWord}»)."
            else -> "Устойчивое выражение цеха — запоминайте целиком вместе с предлогом."
        }

        return DeepWordAnalysis(
            word = word,
            morphemes = morphemes,
            isCompound = isCompound,
            genderRuleTitleRu = genderTitle,
            genderRuleExplanationRu = genderExplanation,
            genderTrapWarningRu = genderTrap,
            declensionRows = declensions,
            verbProfile = null,
            wordFamily = family,
            collocations = collocations,
            pitfallNoteRu = pitfall,
            productiveStemTag = stemTag
        )
    }

    private fun deriveFallbackMorphemes(word: WordEntity): List<MorphemePart> {
        val breakdown = word.breakdown.trim()
        if (breakdown.contains("+")) {
            val parts = breakdown.split("+").map { it.trim() }.filter { it.isNotBlank() }
            if (parts.size >= 2) {
                return parts.mapIndexed { idx, part ->
                    val isLast = idx == parts.lastIndex
                    MorphemePart(
                        text = part,
                        roleRu = if (isLast) "Основное слово (Grundwort)" else "Определяющая часть",
                        meaningRu = if (isLast) "Задаёт род и смысл термина" else "Уточняет тип/назначение",
                        isHead = isLast
                    )
                }
            }
        }
        return listOf(
            MorphemePart(
                text = word.fullGermanDisplay,
                roleRu = "Базовый корень",
                meaningRu = word.russianTranslation,
                isHead = true
            )
        )
    }

    private fun deriveGenderRule(
        word: WordEntity,
        type: WordType,
        isCompound: Boolean
    ): Pair<String?, String?> {
        if (!type.hasArticle) return null to null
        val lower = word.germanWord.trim().lowercase()
        val isPluralOnly = word.isPluralOnly
        if (isPluralOnly) {
            return "Множественное число → всегда DIE" to
                "Слово употребляется только во множественном числе (Pl.), поэтому артикль в Nominativ всегда DIE."
        }
        return when {
            lower.endsWith("ung") -> "Суффикс -ung → 100% DIE" to
                "Все немецкие существительные с суффиксом -ung всегда женского рода (die Verklebung, die Wartung, die Sicherung)."
            lower.endsWith("age") -> "Суффикс -age → DIE" to
                "Заимствованные слова на -age (die Montage, die Fotomontage) в немецком женского рода."
            lower.endsWith("ik") -> "Суффикс -ik → DIE" to
                "Термины на -ik (die Grafik, die Technik, die Optik) почти всегда женского рода."
            lower.endsWith("tor") -> "Суффикс -tor → DER" to
                "Названия приборов/механизмов на -tor (der Laminator, der Motor, der Generator) — мужского рода."
            lower.endsWith("er") && type == WordType.DER -> "Суффикс -er (прибор/инструмент) → DER" to
                "Отглагольные названия инструментов и машин на -er (der Plotter, der Drucker, der Schrauber, der Prüfer) — мужского рода."
            lower.endsWith("folie") -> "Корень -folie → DIE" to
                "Любые плёнки на -folie наследуют женский род от die Folie (Selbstklebefolie, Übertragungsfolie)."
            lower.endsWith("platte") -> "Корень -platte → DIE" to
                "Все листовые материалы на -platte — женского рода от die Platte (Alu-Verbundplatte)."
            lower.endsWith("gerät") -> "Корень -gerät → DAS" to
                "Все приборы на -gerät — среднего рода от das Gerät (Lasermessgerät, Schweißgerät)."
            lower.endsWith("glas") -> "Корень -glas → DAS" to
                "Все виды стёкол на -glas — среднего рода от das Glas (Acrylglas, Plexiglas)."
            lower.endsWith("kasten") -> "Корень -kasten → DER" to
                "Все короба на -kasten — мужского рода от der Kasten (Leuchtkasten, Schaltkasten)."
            lower.endsWith("en") && type == WordType.DAS -> "Субстантивированный глагол → 100% DAS" to
                "Любой глагол, превращённый в существительное (das Ausgasen, das Fräsen, das Folieren), всегда среднего рода!"
            lower.endsWith("e") && type == WordType.DIE -> "Окончание -e → обычно DIE" to
                "Около 90% существительных на -e (die Fassade, die Schablone, die Pinzette, die Pistole) — женского рода."
            isCompound -> "Правило последнего корня (Kompositum)" to
                "В сложном слове род определяется исключительно последним словом — оно задаёт артикль ${type.article}."
            else -> "Словарный род (${type.article})" to
                "Простое слово без жёсткого суффикса — запоминайте сразу связкой «${word.fullGermanDisplay}» с цветовым кодом."
        }
    }

    private fun buildNounDeclension(word: WordEntity, type: WordType): List<CaseDeclensionRow> {
        val noun = word.germanWord.trim()
        val isPluralOnly = word.isPluralOnly
        val pluralForm = resolvePluralWord(noun, word.grammarForm)
        val genEnding = when {
            type == WordType.DIE -> ""
            noun.endsWith("us", true) -> ""
            noun.endsWith("s", true) || noun.endsWith("ß", true) || noun.endsWith("z", true) -> "es"
            noun.length <= 5 && !noun.endsWith("er", true) && !noun.endsWith("el", true) && !noun.endsWith("en", true) -> "es"
            else -> "s"
        }
        val nomPl = if (pluralForm != null) "die $pluralForm" else "—"
        val akkPl = if (pluralForm != null) "die $pluralForm" else "—"
        val datPluralNoun = pluralForm?.let {
            if (it.endsWith("n") || it.endsWith("s")) it else "${it}n"
        }
        val datPl = if (datPluralNoun != null) "den $datPluralNoun" else "—"
        val genPl = if (pluralForm != null) "der $pluralForm" else "—"

        if (isPluralOnly) {
            val plDat = if (noun.endsWith("n") || noun.endsWith("s")) noun else "${noun}n"
            return listOf(
                CaseDeclensionRow("Nom", "Кто? Что?", "—", "die $noun", "Die $noun sind fertig."),
                CaseDeclensionRow("Akk", "Кого? Что?", "—", "die $noun", "Wir montieren die $noun."),
                CaseDeclensionRow("Dat", "С чем? Где?", "—", "den $plDat", "mit den $plDat"),
                CaseDeclensionRow("Gen", "Чего?", "—", "der $noun", "wegen der $noun")
            )
        }

        return when (type) {
            WordType.DER -> listOf(
                CaseDeclensionRow("Nom", "Кто? Что?", "der $noun", nomPl, "Der $noun liegt im Regal."),
                CaseDeclensionRow("Akk", "Кого? Что?", "den $noun", akkPl, "Gib mir bitte den $noun!"),
                CaseDeclensionRow("Dat", "Чем? Где?", "dem $noun", datPl, "mit dem $noun arbeiten"),
                CaseDeclensionRow("Gen", "Чего?", "des $noun$genEnding", genPl, "die Kante des $noun$genEnding")
            )
            WordType.DIE -> listOf(
                CaseDeclensionRow("Nom", "Кто? Что?", "die $noun", nomPl, "Die $noun ist vorbereitet."),
                CaseDeclensionRow("Akk", "Кого? Что?", "die $noun", akkPl, "Wir brauchen die $noun."),
                CaseDeclensionRow("Dat", "Чем? Где?", "der $noun", datPl, "mit der $noun arbeiten"),
                CaseDeclensionRow("Gen", "Чего?", "der $noun", genPl, "Qualität der $noun")
            )
            WordType.DAS -> listOf(
                CaseDeclensionRow("Nom", "Кто? Что?", "das $noun", nomPl, "Das $noun ist einsatzbereit."),
                CaseDeclensionRow("Akk", "Кого? Что?", "das $noun", akkPl, "Wir prüfen das $noun."),
                CaseDeclensionRow("Dat", "Чем? Где?", "dem $noun", datPl, "mit dem $noun arbeiten"),
                CaseDeclensionRow("Gen", "Чего?", "des $noun$genEnding", genPl, "Maße des $noun$genEnding")
            )
            else -> emptyList()
        }
    }

    private fun resolvePluralWord(noun: String, grammarForm: String): String? {
        val raw = grammarForm.trim()
        if (raw.equals("Sg", ignoreCase = true) || raw.isBlank()) return null
        val cleaned = raw.removePrefix("Pl:").removePrefix("Pl.").trim()
        return when {
            cleaned == "-" -> noun
            cleaned.startsWith("-") -> noun + cleaned.drop(1)
            cleaned.isNotBlank() && !cleaned.equals("Pl", ignoreCase = true) -> cleaned
            else -> noun
        }
    }

    private fun buildNounWordFamily(word: WordEntity, key: String): List<String> {
        val base = mutableListOf<String>()
        if (word.workshopTerm.isNotBlank()) {
            base += "Сленг цеха: ${word.workshopTerm}"
        }
        when {
            key.endsWith("folie") -> base += listOf("folieren (оклеивать)", "die Folierung (оклейка)", "entfolieren (снимать плёнку)")
            key.contains("druck") -> base += listOf("drucken (печатать)", "der Druck (печать)", "die Druckfreigabe (допуск в печать)")
            key.contains("plot") -> base += listOf("plotten (резать на плоттере)", "die Plotterfolie (плёнка для резки)")
            key.contains("lamin") -> base += listOf("laminieren (ламинировать)", "das Schutzlaminat (защитный ламинат)")
            key.contains("leucht") -> base += listOf("leuchten (светиться)", "die Ausleuchtung (засветка)", "die Leuchtreklame (световая реклама)")
            key.contains("montage") -> base += listOf("montieren (монтировать)", "demontieren (демонтировать)", "der Monteur (монтажник)")
            key.contains("bohr") -> base += listOf("bohren (сверлить)", "der Bohrer (сверло)", "vorbohren (засверлить)")
            key.contains("kleb") -> base += listOf("kleben (клеить)", "verkleben (наносить плёнку)", "der Kleber (клей)")
            key.contains("wart") -> base += listOf("warten (обслуживать)", "der Wartungsvertrag (договор сервиса)")
            key.contains("maß") || key.contains("mess") -> base += listOf("ausmessen (замерять)", "messen (мерить)", "das Maßband (рулетка)")
            key.contains("prüf") -> base += listOf("prüfen (проверять)", "die Prüfung (проверка)", "die Spannung (напряжение)")
        }
        return base.distinct().take(4)
    }

    private fun buildNounCollocations(word: WordEntity, type: WordType): List<WordCollocation> {
        val noun = word.germanWord.trim()
        val isPlural = word.isPluralOnly
        val accArt = if (isPlural) "die" else when (type) {
            WordType.DER -> "den"
            WordType.DIE -> "die"
            WordType.DAS -> "das"
            else -> ""
        }
        val datArt = if (isPlural) "den" else when (type) {
            WordType.DER, WordType.DAS -> "dem"
            WordType.DIE -> "der"
            else -> ""
        }
        val list = mutableListOf<WordCollocation>()
        if (accArt.isNotEmpty()) {
            val actionDe = when (word.parsedStage) {
                ProcessStage.STAGE_1 -> "$accArt $noun vorbereiten" to "подготовить «${word.russianTranslation}»"
                ProcessStage.STAGE_2 -> "$accArt $noun prüfen" to "проверить «${word.russianTranslation}»"
                ProcessStage.STAGE_3 -> "$accArt $noun einrichten" to "настроить/подготовить «${word.russianTranslation}»"
                ProcessStage.STAGE_4 -> "mit $datArt $noun arbeiten" to "работать с «${word.russianTranslation}»"
                ProcessStage.STAGE_5 -> "$accArt $noun sauber anwenden" to "аккуратно применить «${word.russianTranslation}»"
                ProcessStage.STAGE_6 -> "$accArt $noun sicher montieren" to "надёжно смонтировать «${word.russianTranslation}»"
                ProcessStage.STAGE_7 -> "$accArt $noun kontrollieren" to "проконтролировать «${word.russianTranslation}»"
            }
            list += WordCollocation(actionDe.first, actionDe.second)
            val whereVerb = if (isPlural) "sind" else "ist"
            list += WordCollocation("Wo $whereVerb ${word.fullGermanDisplay}?", "Где «${word.russianTranslation}»?")
        }
        return list
    }

    private fun detectProductiveStem(key: String): String? = when {
        key.endsWith("folie") -> "-folie"
        key.endsWith("platte") -> "-platte"
        key.endsWith("kasten") -> "-kasten"
        key.contains("druck") -> "-druck-"
        key.contains("montage") -> "-montage"
        key.endsWith("ung") -> "-ung"
        key.endsWith("gerät") -> "-gerät"
        else -> null
    }

    private fun prefixMeaningRu(prefix: String): String = when (prefix.lowercase().trimEnd('-')) {
        "aus" -> "наружу / до конца / вы-"
        "auf" -> "наверх / на поверхность / откр."
        "ab" -> "снятие / отделение / прочь"
        "an" -> "присоединение / к объекту / начало"
        "ein" -> "внутрь / заправка"
        "zu" -> "подгонка в размер / закрытие"
        "frei" -> "разрешение / освобождение"
        "ent" -> "удаление лишнего (выборка, обезжир.)"
        "ver" -> "завершение процесса / соединение"
        "be" -> "действие направлено прямо на объект (+Akk)"
        "er" -> "достижение состояния (нагрев, результат)"
        "unter" -> "под (в unterschreiben — неотделяемая!)"
        else -> "модифицирует значение корня"
    }

    fun matchesPattern(analysis: DeepWordAnalysis, filter: LexiconPatternFilter): Boolean = when (filter) {
        LexiconPatternFilter.ALL -> true
        LexiconPatternFilter.KOMPOSITA -> analysis.word.parsedType.hasArticle && analysis.isCompound
        LexiconPatternFilter.VERBS_SEPARABLE -> analysis.verbProfile?.prefixType == VerbPrefixType.SEPARABLE
        LexiconPatternFilter.VERBS_INSEPARABLE -> analysis.verbProfile?.prefixType == VerbPrefixType.INSEPARABLE
        LexiconPatternFilter.VERBS_IEREN -> analysis.verbProfile?.prefixType == VerbPrefixType.IEREN
        LexiconPatternFilter.GENDER_TRAPS -> analysis.genderTrapWarningRu != null
        LexiconPatternFilter.SUFFIX_RULES -> analysis.genderRuleTitleRu?.contains("Суффикс") == true ||
            analysis.genderRuleTitleRu?.contains("Окончание") == true ||
            analysis.genderRuleTitleRu?.contains("Субстантивированный") == true
        LexiconPatternFilter.STEM_FOLIE -> analysis.word.germanWord.lowercase().contains("folie") ||
            analysis.word.germanWord.lowercase().contains("folier")
        LexiconPatternFilter.STEM_PLATTE_KASTEN -> {
            val l = analysis.word.germanWord.lowercase()
            l.contains("platte") || l.contains("kasten") || l.contains("glas") || l.contains("gerüst")
        }
    }

    /**
     * Generates interactive B1 verb grammar quiz questions (Perfekt, Separable Prefix Split, Imperativ)
     * directly from the user's current verb list.
     */
    data class VerbQuizQuestion(
        val id: String,
        val verb: WordEntity,
        val promptTypeRu: String,
        val sentenceWithGapDe: String,
        val translationRu: String,
        val correctAnswer: String,
        val options: List<String>,
        val explanationRu: String,
        val fullSpokenDe: String
    )

    fun buildVerbQuiz(verbs: List<WordEntity>, maxQuestions: Int = 12): List<VerbQuizQuestion> {
        if (verbs.isEmpty()) return emptyList()
        val analyzed = verbs.shuffled().take(maxQuestions * 2).map { analyze(it) }
            .filter { it.verbProfile != null }

        val questions = mutableListOf<VerbQuizQuestion>()
        analyzed.forEachIndexed { idx, analysis ->
            if (questions.size >= maxQuestions) return@forEachIndexed
            val profile = analysis.verbProfile ?: return@forEachIndexed
            val word = analysis.word

            when (idx % 3) {
                0 -> {
                    // Perfekt drill
                    val correct = profile.perfekt
                    val usesSein = correct.startsWith("ist ")
                    val baseParticiple = correct.removePrefix("hat ").removePrefix("ist ")
                    val prefClean = profile.prefixPart?.trimEnd('-') ?: ""
                    val fake1 = when (profile.prefixType) {
                        VerbPrefixType.IEREN -> "hat ge${word.germanWord.dropLast(2)}t"
                        VerbPrefixType.INSEPARABLE -> "hat ge${baseParticiple}"
                        VerbPrefixType.SEPARABLE -> {
                            val afterPref = baseParticiple.removePrefix(prefClean)
                            val withoutGe = if (afterPref.startsWith("ge")) afterPref.drop(2) else afterPref
                            val aux = if (usesSein) "ist" else "hat"
                            "$aux $prefClean$withoutGe"
                        }
                        VerbPrefixType.SIMPLE -> "hat ${baseParticiple.removePrefix("ge")}"
                    }
                    val fake2 = if (usesSein) "hat $baseParticiple" else "ist $baseParticiple"
                    val fake3 = "${if (usesSein) "ist" else "hat"} ${word.germanWord}"
                    val opts = (listOf(correct, fake1, fake2, fake3).distinct()).take(4).shuffled()
                    if (opts.size >= 2) {
                        questions += VerbQuizQuestion(
                            id = "perf_${word.id}_$idx",
                            verb = word,
                            promptTypeRu = "Perfekt (Прошедшее время)",
                            sentenceWithGapDe = "Der Monteur ___ das heute schon ___. (${word.germanWord})",
                            translationRu = "Монтажник уже сделал это сегодня («${word.russianTranslation}»).",
                            correctAnswer = correct,
                            options = opts,
                            explanationRu = "${profile.prefixType.titleRu}: ${profile.prefixType.ruleSummaryRu}",
                            fullSpokenDe = "Der Monteur ${correct.replaceFirst(" ", " das heute schon ")}."
                        )
                    }
                }
                1 -> {
                    // Separable prefix or Präsens er/sie/es
                    val correct = profile.praesensErSieEs
                    val clean = word.germanWord
                    val distractors = if (profile.prefixType == VerbPrefixType.SEPARABLE && profile.prefixPart != null) {
                        val pref = profile.prefixPart.trimEnd('-')
                        val verbStemOnly = when {
                            profile.stemPart.endsWith("en") -> profile.stemPart.dropLast(2)
                            profile.stemPart.endsWith("n") -> profile.stemPart.dropLast(1)
                            else -> profile.stemPart
                        }
                        listOf(
                            "er $pref${verbStemOnly}t",
                            "er $clean",
                            "er ${verbStemOnly}e $pref"
                        )
                    } else {
                        listOf(
                            "er $clean",
                            "er ${clean.dropLast(1)}",
                            "er ${profile.praesensIch.removePrefix("ich ")}"
                        )
                    }
                    val opts = (listOf(correct) + distractors).distinct().take(4).shuffled()
                    if (opts.size >= 2) {
                        questions += VerbQuizQuestion(
                            id = "praes_${word.id}_$idx",
                            verb = word,
                            promptTypeRu = "Präsens (er/sie) · Приставка",
                            sentenceWithGapDe = "Wie sagt man richtig für «er» bei «${word.germanWord}»?",
                            translationRu = "Как правильно сказать в настоящем времени «он …» (${word.russianTranslation})?",
                            correctAnswer = correct,
                            options = opts,
                            explanationRu = "Спряжение: ${profile.praesensIch} · ${profile.praesensDu} · ${profile.praesensErSieEs}.",
                            fullSpokenDe = correct
                        )
                    }
                }
                else -> {
                    // Imperativ (команда в цеху)
                    val correct = profile.imperativDu
                    val otherImperatives = analyzed.filter { it.word.id != word.id }
                        .mapNotNull { it.verbProfile?.imperativDu }
                        .shuffled()
                        .take(3)
                    val opts = (listOf(correct) + otherImperatives).distinct().take(4).shuffled()
                    if (opts.size >= 2) {
                        questions += VerbQuizQuestion(
                            id = "imp_${word.id}_$idx",
                            verb = word,
                            promptTypeRu = "Imperativ (Команда напарнику)",
                            sentenceWithGapDe = "Скажите напарнику в цеху: «${word.russianTranslation}»",
                            translationRu = "Глагол: ${word.germanWord} · Вежливо (Вы): ${profile.imperativSie}",
                            correctAnswer = correct,
                            options = opts,
                            explanationRu = "На «ты»: ${profile.imperativDu} · На «Вы»: ${profile.imperativSie}",
                            fullSpokenDe = correct
                        )
                    }
                }
            }
        }
        return questions
    }
}
