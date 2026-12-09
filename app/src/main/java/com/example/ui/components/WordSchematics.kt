package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.ProcessStage
import com.example.data.model.TermTag
import com.example.data.model.WordCategory
import com.example.data.model.WordEntity
import com.example.data.model.WordType
import com.example.data.remote.WerbeImageLoaderFactory
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.accentColor
import com.example.ui.theme.containerTint
import java.io.File

/**
 * Matches any Werbetechnik vocabulary term to the most accurate pre-bundled Studio Tactile 3D
 * illustration in res/drawable/ (14 specialized 3D scenes) so every card displays crisp,
 * domain-accurate artwork 100% offline.
 */
@DrawableRes
fun resolveBundledStudioDrawable(
    schematicKey: String,
    germanWord: String = "",
    stage: ProcessStage? = null,
    category: WordCategory = WordCategory.MATERIALS,
    termTag: TermTag? = null
): Int {
    val key = schematicKey.trim().lowercase()

    // 0. Exact explicit schematicKey routing (highest accuracy — zero guesswork)
    when (key) {
        "safety_psa", "schutzhelm" -> return R.drawable.img_werbe_safety_psa
        "fasteners_drill", "bohrhammer", "wasserwaage", "schraube_duebel" ->
            return R.drawable.img_werbe_fasteners_drill
        "electrical_panel", "netzteil", "multimeter", "wago_klemme" ->
            return R.drawable.img_werbe_electrical_panel
        "workshop_cnc" -> return R.drawable.img_werbe_workshop_cnc
        "docs_design", "dokument", "zollstock", "ausmessen" ->
            return R.drawable.img_werbe_docs_design
        "pylon", "beachflag" -> return R.drawable.img_schematic_pylon_1796722103203
        "ausleger" -> return R.drawable.img_schematic_ausleger_1796722103669
        "leuchtkasten", "leuchtkasten_3d" -> return R.drawable.img_schematic_leuchtkasten_1796722099485
        "profilbuchstaben", "profilbuchstaben_3d" ->
            return R.drawable.img_schematic_profilbuchstaben_1796722101810
        "car_wrap", "luftblase" -> return R.drawable.img_werbe_car_wrap_1796762624987
        "plotter_print", "schneideplotter", "grossformatdrucker", "laminator", "banner" ->
            return R.drawable.img_werbe_plotter_print_1796762623903
        "materials_sheets", "acrylglas", "alu_verbundplatte", "selbstklebefolie", "uebertragungsfolie" ->
            return R.drawable.img_werbe_materials_sheets_1796762621164
        "tools_kit", "rakel", "cuttermesser", "entgitterpinzette", "entgittern", "heissluftpistole" ->
            return R.drawable.img_werbe_tools_kit_1796762622671
        "mounting_led", "led_modul" -> return R.drawable.img_werbe_mounting_led_1796762624920
        "phrase_measure", "phrase_layout", "phrase_handover" -> return R.drawable.img_werbe_docs_design
        "phrase_print" -> return R.drawable.img_werbe_plotter_print_1796762623903
        "phrase_workshop" -> return R.drawable.img_werbe_workshop_cnc
        "phrase_wrap" -> return R.drawable.img_werbe_car_wrap_1796762624987
        "phrase_mount" -> return R.drawable.img_werbe_fasteners_drill
    }

    val haystack = "$key ${germanWord.trim().lowercase()}"

    return when {
        // 1. Safety / PSA / PPE / site barrier
        haystack.contains("psa") ||
            haystack.contains("schutzhelm") ||
            haystack.contains("helm") ||
            haystack.contains("warnweste") ||
            haystack.contains("auffanggurt") ||
            haystack.contains("absturz") ||
            haystack.contains("gurt") ||
            haystack.contains("schutzbrille") ||
            haystack.contains("sicherheitsschuh") ||
            haystack.contains("arbeitshandschuh") ||
            haystack.contains("absperr") ||
            haystack.contains("leitkegel") ||
            haystack.contains("absichern") ||
            haystack.contains("entsorg") ->
            R.drawable.img_werbe_safety_psa

        // 2. Electrical components, testing, wiring, power supplies
        haystack.contains("netzteil") ||
            haystack.contains("trafo") ||
            haystack.contains("transformator") ||
            haystack.contains("multimeter") ||
            haystack.contains("spannung") ||
            haystack.contains("wago") ||
            haystack.contains("klemme") ||
            haystack.contains("schrumpfschlauch") ||
            haystack.contains("aderendhülse") ||
            haystack.contains("crimp") ||
            haystack.contains("abisolier") ||
            haystack.contains("zeitschalt") ||
            haystack.contains("dämmerung") ||
            haystack.contains("zuleitung") ||
            haystack.contains("kabel") ||
            haystack.contains("verkabel") ||
            haystack.contains("löten") ||
            haystack.contains("erden") ||
            haystack.contains("durchmess") ||
            haystack.contains("anschließ") ||
            haystack.contains("kurzschluss") ||
            haystack.contains("wackelkontakt") ||
            haystack.contains("korrosion") ||
            haystack.contains("schutzart") ||
            haystack.contains("ip67") ||
            haystack.contains("ip65") ||
            haystack.contains("strom") ||
            haystack.contains("volt") ->
            R.drawable.img_werbe_electrical_panel

        // 3. Fasteners, anchors, drilling, spirit level, WDVS
        haystack.contains("bohrhammer") ||
            haystack.contains("bohrer") ||
            haystack.contains("bohren") ||
            haystack.contains("vorbohren") ||
            haystack.contains("akkuschrauber") ||
            haystack.contains("verbundmörtel") ||
            haystack.contains("kartuschenpresse") ||
            haystack.contains("gewindestange") ||
            haystack.contains("dübel") ||
            haystack.contains("siebhülse") ||
            haystack.contains("schraube") ||
            haystack.contains("verschraub") ||
            haystack.contains("mutter") ||
            haystack.contains("unterlegscheibe") ||
            haystack.contains("abstandshalter") ||
            haystack.contains("wasserwaage") ||
            haystack.contains("ausricht") ||
            haystack.contains("ausbläs") ||
            haystack.contains("ausblas") ||
            haystack.contains("einspritz") ||
            haystack.contains("aushärt") ||
            haystack.contains("wdvs") ||
            haystack.contains("wärmedämm") ||
            haystack.contains("abdicht") ||
            haystack.contains("silikon") ->
            R.drawable.img_werbe_fasteners_drill

        // 4. Workshop fabrication machinery (CNC, saw, brake, grinder, rivet)
        haystack.contains("cnc") ||
            haystack.contains("fräs") ||
            haystack.contains("säge") ||
            haystack.contains("sägen") ||
            haystack.contains("kantbank") ||
            haystack.contains("abkant") ||
            haystack.contains("biegen") ||
            haystack.contains("winkelschleifer") ||
            haystack.contains("schleif") ||
            haystack.contains("niet") ||
            haystack.contains("senker") ||
            haystack.contains("senken") ||
            haystack.contains("körnen") ||
            haystack.contains("entgrat") ||
            haystack.contains("schweiß") ||
            haystack.contains("pulverbeschicht") ->
            R.drawable.img_werbe_workshop_cnc

        // 5. Blueprints, prepress design, RAL/CMYK, contracts & documents
        haystack.contains("aufmaß") ||
            haystack.contains("aufmass") ||
            haystack.contains("ausmessen") ||
            haystack.contains("aufnehmen") ||
            haystack.contains("zollstock") ||
            haystack.contains("maßband") ||
            haystack.contains("skizze") ||
            haystack.contains("kostenvoranschlag") ||
            haystack.contains("angebot") ||
            haystack.contains("auftrag") ||
            haystack.contains("bauantrag") ||
            haystack.contains("baugenehmig") ||
            haystack.contains("statik") ||
            haystack.contains("liefertermin") ||
            haystack.contains("quadratmeter") ||
            haystack.contains("laufmeter") ||
            haystack.contains("kalkulier") ||
            haystack.contains("berechn") ||
            haystack.contains("planen") ||
            haystack.contains("berat") ||
            haystack.contains("anbieten") ||
            haystack.contains("korrekturabzug") ||
            haystack.contains("vektor") ||
            haystack.contains("beschnitt") ||
            haystack.contains("fotomontage") ||
            haystack.contains("freigabe") ||
            haystack.contains("freigeben") ||
            haystack.contains("druckdaten") ||
            haystack.contains("konturlinie") ||
            haystack.contains("auflösung") ||
            haystack.contains("farbmodus") ||
            haystack.contains("vollton") ||
            haystack.contains("ral") ||
            haystack.contains("pantone") ||
            haystack.contains("schriftart") ||
            haystack.contains("maßstab") ||
            haystack.contains("datei") ||
            haystack.contains("ebene") ||
            haystack.contains("entwurf") ||
            haystack.contains("entwerf") ||
            haystack.contains("skalier") ||
            haystack.contains("abnahme") ||
            haystack.contains("protokoll") ||
            haystack.contains("rechnung") ||
            haystack.contains("reklamat") ||
            haystack.contains("lieferschein") ||
            haystack.contains("stundenzettel") ||
            haystack.contains("übergabe") ||
            haystack.contains("garantie") ||
            haystack.contains("gewährleistung") ||
            haystack.contains("vertrag") ||
            haystack.contains("unterschreib") ||
            haystack.contains("endkontrolle") ->
            R.drawable.img_werbe_docs_design

        // 6. Specific outdoor sign constructions
        haystack.contains("ausleger") ||
            haystack.contains("nasenschild") ||
            haystack.contains("bauschild") ||
            haystack.contains("firmenschild") ||
            haystack.contains("kundenstopper") ||
            haystack.contains("steckschild") ||
            haystack.contains("konsole") ->
            R.drawable.img_schematic_ausleger_1796722103669

        haystack.contains("pylon") ||
            haystack.contains("stele") ||
            haystack.contains("leitsystem") ||
            haystack.contains("beachflag") ||
            haystack.contains("fahnenmast") ||
            haystack.contains("totem") ->
            R.drawable.img_schematic_pylon_1796722103203

        haystack.contains("profilbuchstab") ||
            haystack.contains("einzelbuchstab") ||
            haystack.contains("leuchtbuchstab") ||
            haystack.contains("zarge") ||
            haystack.contains("bohrschablone") ->
            R.drawable.img_schematic_profilbuchstaben_1796722101810

        haystack.contains("leuchtkasten") ||
            haystack.contains("leuchttransparent") ||
            haystack.contains("werbeanlage") ||
            haystack.contains("lichtkanal") ||
            haystack.contains("spanntuch") ||
            haystack.contains("rückwand") ||
            haystack.contains("haube") ||
            haystack.contains("fassade") ||
            haystack.contains("ausleuchtung") ||
            haystack.contains("farbabplatzer") ||
            haystack.contains("lackier") ->
            R.drawable.img_schematic_leuchtkasten_1796722099485

        // 7. Car wrapping & vinyl application
        haystack.contains("auto") ||
            haystack.contains("fahrzeug") ||
            haystack.contains("folier") ||
            haystack.contains("verkleb") ||
            haystack.contains("schaufenster") ||
            haystack.contains("sicke") ||
            haystack.contains("anbauteil") ||
            haystack.contains("lochfolie") ||
            haystack.contains("luftblase") ||
            haystack.contains("falte") ||
            haystack.contains("kante") ||
            haystack.contains("stoß") ||
            haystack.contains("überlappung") ||
            haystack.contains("untergrund") ||
            haystack.contains("umlegen") ||
            haystack.contains("beschriften") ->
            R.drawable.img_werbe_car_wrap_1796762624987

        // 8. Plotters, wide-format printers, laminators, banners
        haystack.contains("plotter") ||
            haystack.contains("plotten") ||
            haystack.contains("drucker") ||
            haystack.contains("druck") ||
            haystack.contains("laminat") ||
            haystack.contains("laminier") ||
            haystack.contains("kaschier") ||
            haystack.contains("banner") ||
            haystack.contains("öse") ||
            haystack.contains("saum") ||
            haystack.contains("säumen") ||
            haystack.contains("keder") ||
            haystack.contains("tinte") ||
            haystack.contains("kartusche") ||
            haystack.contains("ausgas") ||
            haystack.contains("ablüft") ||
            haystack.contains("passermarke") ||
            haystack.contains("schnittpfad") ||
            haystack.contains("streifen") ->
            R.drawable.img_werbe_plotter_print_1796762623903

        // 9. Lifts, scaffolding, LEDs & high-altitude mounting
        haystack.contains("hubsteiger") ||
            haystack.contains("steiger") ||
            haystack.contains("gerüst") ||
            haystack.contains("leiter") ||
            haystack.contains("led") ||
            haystack.contains("lichtfarbe") ||
            haystack.contains("montier") ||
            haystack.contains("demontier") ||
            haystack.contains("wartung") ||
            haystack.contains("warten") ->
            R.drawable.img_werbe_mounting_led_1796762624920

        // 10. Hand tools & wrapping accessories
        haystack.contains("rakel") ||
            haystack.contains("filz") ||
            haystack.contains("cutter") ||
            haystack.contains("messer") ||
            haystack.contains("pinzette") ||
            haystack.contains("entgitter") ||
            haystack.contains("heißluft") ||
            haystack.contains("heissluft") ||
            haystack.contains("tempern") ||
            haystack.contains("erwärm") ||
            haystack.contains("lineal") ||
            haystack.contains("matte") ||
            haystack.contains("schneideband") ||
            haystack.contains("thermometer") ||
            haystack.contains("handschuh") ||
            haystack.contains("magnet") ||
            haystack.contains("sprühflasche") ||
            haystack.contains("isopropanol") ||
            haystack.contains("silikonentferner") ||
            haystack.contains("haftvermittler") ||
            haystack.contains("entfett") ||
            haystack.contains("reinig") ||
            haystack.contains("entstaub") ||
            haystack.contains("entfern") ||
            haystack.contains("lackstift") ->
            R.drawable.img_werbe_tools_kit_1796762622671

        // 11. Rigid sheets, vinyl rolls & adhesives
        haystack.contains("folie") ||
            haystack.contains("acryl") ||
            haystack.contains("dibond") ||
            haystack.contains("verbundplatte") ||
            haystack.contains("hartschaum") ||
            haystack.contains("hohlkammer") ||
            haystack.contains("platte") ||
            haystack.contains("profil") ||
            haystack.contains("trägerpapier") ||
            haystack.contains("rolle") ||
            haystack.contains("verschnitt") ||
            haystack.contains("klebstoff") ||
            haystack.contains("grundier") ->
            R.drawable.img_werbe_materials_sheets_1796762621164

        // 12. Stage / TermTag / Category intelligent fallbacks
        stage == ProcessStage.STAGE_1 -> R.drawable.img_werbe_docs_design
        stage == ProcessStage.STAGE_2 -> R.drawable.img_werbe_docs_design
        stage == ProcessStage.STAGE_3 -> R.drawable.img_werbe_plotter_print_1796762623903
        stage == ProcessStage.STAGE_4 -> R.drawable.img_werbe_workshop_cnc
        stage == ProcessStage.STAGE_5 -> R.drawable.img_werbe_car_wrap_1796762624987
        stage == ProcessStage.STAGE_6 -> R.drawable.img_werbe_fasteners_drill
        stage == ProcessStage.STAGE_7 -> R.drawable.img_werbe_docs_design
        termTag == TermTag.TOOL -> R.drawable.img_werbe_tools_kit_1796762622671
        termTag == TermTag.MATERIAL -> R.drawable.img_werbe_materials_sheets_1796762621164
        termTag == TermTag.EQUIPMENT -> R.drawable.img_werbe_plotter_print_1796762623903
        termTag == TermTag.PRODUCT -> R.drawable.img_schematic_leuchtkasten_1796722099485
        category == WordCategory.TOOLS -> R.drawable.img_werbe_tools_kit_1796762622671
        category == WordCategory.MATERIALS -> R.drawable.img_werbe_materials_sheets_1796762621164
        category == WordCategory.EQUIPMENT -> R.drawable.img_werbe_plotter_print_1796762623903
        category == WordCategory.PRODUCTS -> R.drawable.img_schematic_leuchtkasten_1796722099485
        category == WordCategory.ELECTRICAL -> R.drawable.img_werbe_electrical_panel
        else -> R.drawable.img_werbe_docs_design
    }
}

@Composable
fun WordVisual(
    word: WordEntity,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    showTechnicalGrid: Boolean = true,
    isAutoFetching: Boolean = false
) {
    WordVisual(
        schematicKey = word.schematicKey,
        wordType = word.parsedType,
        category = word.parsedCategory,
        customImagePath = word.customImagePath,
        remoteImageUrl = null, // Always prefer user photo or exact bundled Studio 3D art
        contentDescription = "${word.fullGermanDisplay} — ${word.russianTranslation}",
        modifier = modifier,
        cornerRadius = cornerRadius,
        showTechnicalGrid = showTechnicalGrid,
        isAutoFetching = false,
        germanWord = word.germanWord,
        stage = word.parsedStage,
        termTag = word.parsedTermTag
    )
}

@Composable
fun WordVisual(
    schematicKey: String,
    wordType: WordType,
    category: WordCategory,
    customImagePath: String?,
    remoteImageUrl: String? = null,
    contentDescription: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    showTechnicalGrid: Boolean = true,
    isAutoFetching: Boolean = false,
    germanWord: String = "",
    stage: ProcessStage? = null,
    termTag: TermTag? = null
) {
    val context = LocalContext.current
    val imageLoader = remember(context) { WerbeImageLoaderFactory.getImageLoader(context) }
    val isDark = LocalIsDarkTheme.current
    val accent = wordType.accentColor()
    val tint = wordType.containerTint(isDark)
    val surfaceColor = MaterialTheme.colorScheme.surface

    val hasValidLocalPhoto by produceState(initialValue = false, customImagePath) {
        value = if (customImagePath.isNullOrBlank()) {
            false
        } else {
            withContext(Dispatchers.IO) { File(customImagePath).exists() }
        }
    }
    val bundledDrawableRes = remember(schematicKey, germanWord, stage, category, termTag) {
        resolveBundledStudioDrawable(
            schematicKey = schematicKey,
            germanWord = germanWord,
            stage = stage,
            category = category,
            termTag = termTag
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(tint, surfaceColor)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            hasValidLocalPhoto -> {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(File(customImagePath!!))
                        .crossfade(true)
                        .build(),
                    imageLoader = imageLoader,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Image(
                            painter = painterResource(id = bundledDrawableRes),
                            contentDescription = contentDescription,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = accent
                        )
                    },
                    error = {
                        Image(
                            painter = painterResource(id = bundledDrawableRes),
                            contentDescription = contentDescription,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )
            }

            wordType == WordType.ADJECTIVE -> {
                AdjectivePropertySchematic(
                    schematicKey = schematicKey,
                    germanWord = germanWord,
                    accent = accent,
                    ink = MaterialTheme.colorScheme.onSurface,
                    showTechnicalGrid = showTechnicalGrid
                )
            }

            else -> {
                Image(
                    painter = painterResource(id = bundledDrawableRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * Clean technical Studio schematic for ADJECTIVE / state cards (e.g. waagerecht, senkrecht,
 * schief, matt, glänzend, blasenfrei, dicht/undicht, spannungslos, defekt) so every state card
 * visually depicts its exact physical meaning offline without ever showing an unrelated object.
 */
@Composable
private fun AdjectivePropertySchematic(
    schematicKey: String,
    germanWord: String,
    accent: Color,
    ink: Color,
    showTechnicalGrid: Boolean
) {
    val lower = germanWord.trim().lowercase()
    val key = schematicKey.trim().lowercase()
    Canvas(modifier = Modifier.fillMaxSize()) {
        if (showTechnicalGrid) {
            drawDraftingGrid(accent)
        }
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = size.minDimension * 0.30f
        val stroke = Stroke(width = (size.minDimension * 0.045f).coerceIn(2.5f, 6f), cap = StrokeCap.Round, join = StrokeJoin.Round)

        when {
            lower == "waagerecht" || lower == "bündig" || key == "adj_alignment" && lower != "senkrecht" && lower != "schief" -> {
                // Spirit level bar + centered green bubble
                val barW = w * 0.68f
                val barH = (h * 0.22f).coerceIn(14f, 44f)
                drawRoundRect(
                    color = accent.copy(alpha = 0.16f),
                    topLeft = Offset(cx - barW / 2f, cy - barH / 2f),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barH * 0.35f)
                )
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(cx - barW / 2f, cy - barH / 2f),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barH * 0.35f),
                    style = stroke
                )
                drawCircle(
                    color = ArticleDasGreen,
                    radius = barH * 0.32f,
                    center = Offset(cx, cy)
                )
                drawLine(ink.copy(alpha = 0.45f), Offset(cx - barH * 0.5f, cy - barH * 0.5f), Offset(cx - barH * 0.5f, cy + barH * 0.5f), strokeWidth = 2f)
                drawLine(ink.copy(alpha = 0.45f), Offset(cx + barH * 0.5f, cy - barH * 0.5f), Offset(cx + barH * 0.5f, cy + barH * 0.5f), strokeWidth = 2f)
            }

            lower == "senkrecht" -> {
                // Vertical plumb bar + centered bubble
                val barW = (w * 0.22f).coerceIn(14f, 44f)
                val barH = h * 0.68f
                drawRoundRect(
                    color = accent.copy(alpha = 0.16f),
                    topLeft = Offset(cx - barW / 2f, cy - barH / 2f),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barW * 0.35f)
                )
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(cx - barW / 2f, cy - barH / 2f),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barW * 0.35f),
                    style = stroke
                )
                drawCircle(
                    color = ArticleDasGreen,
                    radius = barW * 0.32f,
                    center = Offset(cx, cy)
                )
            }

            lower == "schief" -> {
                // Tilted crooked sign line vs horizontal reference
                drawLine(
                    color = ink.copy(alpha = 0.25f),
                    start = Offset(w * 0.16f, cy),
                    end = Offset(w * 0.84f, cy),
                    strokeWidth = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                )
                drawLine(
                    color = ArticleDieRed,
                    start = Offset(w * 0.18f, cy + h * 0.16f),
                    end = Offset(w * 0.82f, cy - h * 0.16f),
                    strokeWidth = (size.minDimension * 0.06f).coerceIn(3.5f, 8f),
                    cap = StrokeCap.Round
                )
                drawCircle(ArticleDieRed, radius = size.minDimension * 0.055f, center = Offset(w * 0.18f, cy + h * 0.16f))
                drawCircle(ArticleDieRed, radius = size.minDimension * 0.055f, center = Offset(w * 0.82f, cy - h * 0.16f))
            }

            key == "adj_weather" || lower == "dicht" || lower == "wasserdicht" -> {
                // Protective shield with water droplet / check
                val shield = Path().apply {
                    moveTo(cx, cy - r * 1.15f)
                    lineTo(cx + r * 0.92f, cy - r * 0.65f)
                    lineTo(cx + r * 0.78f, cy + r * 0.45f)
                    lineTo(cx, cy + r * 1.15f)
                    lineTo(cx - r * 0.78f, cy + r * 0.45f)
                    lineTo(cx - r * 0.92f, cy - r * 0.65f)
                    close()
                }
                drawPath(shield, color = ArticleDerBlue.copy(alpha = 0.16f))
                drawPath(shield, color = ArticleDerBlue, style = stroke)
                val check = Path().apply {
                    moveTo(cx - r * 0.38f, cy + r * 0.02f)
                    lineTo(cx - r * 0.08f, cy + r * 0.34f)
                    lineTo(cx + r * 0.44f, cy - r * 0.30f)
                }
                drawPath(check, color = ArticleDasGreen, style = stroke)
            }

            key == "adj_electric" || lower == "spannungslos" || lower == "flackernd" -> {
                // Electrical bolt inside shield circle
                val boltColor = if (lower == "spannungslos") ArticleDasGreen else Color(0xFFF59E0B)
                drawCircle(boltColor.copy(alpha = 0.14f), radius = r * 1.15f, center = Offset(cx, cy))
                drawCircle(boltColor, radius = r * 1.15f, center = Offset(cx, cy), style = stroke)
                val bolt = Path().apply {
                    moveTo(cx + r * 0.12f, cy - r * 0.72f)
                    lineTo(cx - r * 0.38f, cy + r * 0.05f)
                    lineTo(cx + r * 0.04f, cy + r * 0.05f)
                    lineTo(cx - r * 0.14f, cy + r * 0.72f)
                    lineTo(cx + r * 0.40f, cy - r * 0.08f)
                    lineTo(cx - r * 0.02f, cy - r * 0.08f)
                    close()
                }
                drawPath(bolt, color = boltColor)
                if (lower == "spannungslos") {
                    drawLine(
                        color = ArticleDieRed,
                        start = Offset(cx - r * 0.8f, cy - r * 0.8f),
                        end = Offset(cx + r * 0.8f, cy + r * 0.8f),
                        strokeWidth = (size.minDimension * 0.055f).coerceIn(3f, 7f),
                        cap = StrokeCap.Round
                    )
                }
            }

            key == "adj_defect" || lower == "undicht" || lower == "defekt" || lower == "spröde" || lower == "verblichen" || lower == "verpixelt" -> {
                // Warning triangle with alert mark
                val tri = Path().apply {
                    moveTo(cx, cy - r * 1.05f)
                    lineTo(cx + r * 1.05f, cy + r * 0.88f)
                    lineTo(cx - r * 1.05f, cy + r * 0.88f)
                    close()
                }
                drawPath(tri, color = ArticleDieRed.copy(alpha = 0.14f))
                drawPath(tri, color = ArticleDieRed, style = stroke)
                drawLine(ArticleDieRed, Offset(cx, cy - r * 0.35f), Offset(cx, cy + r * 0.25f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawCircle(ArticleDieRed, radius = stroke.width * 0.65f, center = Offset(cx, cy + r * 0.56f))
            }

            key == "adj_surface" || lower == "matt" || lower == "glänzend" || lower == "transparent" || lower == "opak" -> {
                // Split material swatch showing sheen / opacity contrast
                val boxSize = r * 1.85f
                val left = cx - boxSize / 2f
                val top = cy - boxSize / 2f
                drawRoundRect(
                    color = accent.copy(alpha = if (lower == "transparent") 0.10f else 0.24f),
                    topLeft = Offset(left, top),
                    size = Size(boxSize, boxSize),
                    cornerRadius = CornerRadius(boxSize * 0.22f)
                )
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(left, top),
                    size = Size(boxSize, boxSize),
                    cornerRadius = CornerRadius(boxSize * 0.22f),
                    style = stroke
                )
                if (lower == "glänzend" || lower == "seidenmatt" || lower == "lichtdurchlässig") {
                    drawLine(Color.White.copy(alpha = 0.85f), Offset(left + boxSize * 0.22f, top + boxSize * 0.72f), Offset(left + boxSize * 0.72f, top + boxSize * 0.22f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = 0.65f), Offset(left + boxSize * 0.45f, top + boxSize * 0.78f), Offset(left + boxSize * 0.78f, top + boxSize * 0.45f), strokeWidth = stroke.width * 0.75f, cap = StrokeCap.Round)
                } else {
                    drawLine(accent.copy(alpha = 0.5f), Offset(left + boxSize * 0.22f, cy), Offset(left + boxSize * 0.78f, cy), strokeWidth = stroke.width * 0.75f, cap = StrokeCap.Round)
                    drawLine(accent.copy(alpha = 0.5f), Offset(left + boxSize * 0.22f, cy + boxSize * 0.22f), Offset(left + boxSize * 0.62f, cy + boxSize * 0.22f), strokeWidth = stroke.width * 0.75f, cap = StrokeCap.Round)
                }
            }

            else -> {
                // Smooth quality badge (blasenfrei, faltenfrei, fettfrei, mängelfrei, dehnbar, etc.)
                drawCircle(accent.copy(alpha = 0.14f), radius = r * 1.1f, center = Offset(cx, cy))
                drawCircle(accent, radius = r * 1.1f, center = Offset(cx, cy), style = stroke)
                val check = Path().apply {
                    moveTo(cx - r * 0.42f, cy + r * 0.02f)
                    lineTo(cx - r * 0.10f, cy + r * 0.36f)
                    lineTo(cx + r * 0.46f, cy - r * 0.34f)
                }
                drawPath(check, color = accent, style = stroke)
            }
        }
    }
}

@Composable
private fun SchematicVectorFallback(
    schematicKey: String,
    category: WordCategory,
    accent: Color,
    ink: Color,
    showTechnicalGrid: Boolean
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        if (showTechnicalGrid) {
            drawDraftingGrid(accent)
        }
        when (schematicKey) {
            "rakel" -> drawRakel(accent, ink)
            "cuttermesser" -> drawCuttermesser(accent, ink)
            "entgitterpinzette" -> drawEntgitterpinzette(accent, ink)
            "heissluftpistole" -> drawHeissluftpistole(accent, ink)
            "selbstklebefolie" -> drawSelbstklebefolie(accent, ink)
            "uebertragungsfolie" -> drawUebertragungsfolie(accent, ink)
            "acrylglas" -> drawAcrylglas(accent, ink)
            "alu_verbundplatte" -> drawAluVerbundplatte(accent, ink)
            "schneideplotter" -> drawSchneideplotter(accent, ink)
            "grossformatdrucker" -> drawGrossformatdrucker(accent, ink)
            "laminator" -> drawLaminator(accent, ink)
            "leuchtkasten" -> drawLeuchtkasten(accent, ink)
            "profilbuchstaben" -> drawProfilbuchstaben(accent, ink)
            "banner" -> drawBanner(accent, ink)
            "led_modul" -> drawLedModul(accent, ink)
            "netzteil" -> drawNetzteil(accent, ink)
            "entgittern" -> drawEntgittern(accent, ink)
            "ausmessen" -> drawAusmessen(accent, ink)
            else -> drawCustomCategoryFallback(category, accent, ink)
        }
    }
}

private fun DrawScope.drawDraftingGrid(accent: Color) {
    val step = (size.minDimension / 6f).coerceAtLeast(14f)
    val gridColor = accent.copy(alpha = 0.08f)
    var x = step
    while (x < size.width) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += step
    }
    var y = step
    while (y < size.height) {
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
    }
    // Corner signmaking registration crop marks
    val m = size.minDimension * 0.08f
    val markLen = size.minDimension * 0.07f
    val markColor = accent.copy(alpha = 0.25f)
    drawLine(markColor, Offset(m, m), Offset(m + markLen, m), 1.5f)
    drawLine(markColor, Offset(m, m), Offset(m, m + markLen), 1.5f)
    drawLine(markColor, Offset(size.width - m, size.height - m), Offset(size.width - m - markLen, size.height - m), 1.5f)
    drawLine(markColor, Offset(size.width - m, size.height - m), Offset(size.width - m, size.height - m - markLen), 1.5f)
}

private fun DrawScope.drawRakel(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.036f).coerceAtLeast(2f)

    // Squeegee trapezoid body
    val body = Path().apply {
        moveTo(w * 0.22f, h * 0.26f)
        lineTo(w * 0.78f, h * 0.26f)
        lineTo(w * 0.84f, h * 0.64f)
        lineTo(w * 0.16f, h * 0.64f)
        close()
    }
    drawPath(body, color = accent.copy(alpha = 0.22f))
    drawPath(body, color = ink, style = Stroke(stroke, join = StrokeJoin.Round))

    // Grip ridge lines
    drawLine(ink.copy(alpha = 0.6f), Offset(w * 0.32f, h * 0.39f), Offset(w * 0.68f, h * 0.39f), stroke * 0.8f, StrokeCap.Round)
    drawLine(ink.copy(alpha = 0.6f), Offset(w * 0.35f, h * 0.48f), Offset(w * 0.65f, h * 0.48f), stroke * 0.8f, StrokeCap.Round)

    // Felt edge strip (Filzkante)
    drawRoundRect(
        color = accent,
        topLeft = Offset(w * 0.15f, h * 0.64f),
        size = Size(w * 0.70f, h * 0.12f),
        cornerRadius = CornerRadius(stroke * 1.4f, stroke * 1.4f)
    )
    // Motion smoothing line underneath
    drawLine(
        color = ink.copy(alpha = 0.45f),
        start = Offset(w * 0.14f, h * 0.84f),
        end = Offset(w * 0.86f, h * 0.84f),
        strokeWidth = stroke * 0.7f,
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
    )
}

private fun DrawScope.drawCuttermesser(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.036f).coerceAtLeast(2f)

    // Segmented snap-off blade extending top-right
    val blade = Path().apply {
        moveTo(w * 0.56f, h * 0.36f)
        lineTo(w * 0.78f, h * 0.16f)
        lineTo(w * 0.86f, h * 0.26f)
        lineTo(w * 0.64f, h * 0.45f)
        close()
    }
    drawPath(blade, color = ink.copy(alpha = 0.15f))
    drawPath(blade, color = ink, style = Stroke(stroke, join = StrokeJoin.Round))
    // Snap score lines
    drawLine(ink.copy(alpha = 0.7f), Offset(w * 0.68f, h * 0.25f), Offset(w * 0.75f, h * 0.34f), stroke * 0.65f)
    drawLine(ink.copy(alpha = 0.7f), Offset(w * 0.61f, h * 0.31f), Offset(w * 0.68f, h * 0.40f), stroke * 0.65f)

    // Handle body
    val handle = Path().apply {
        moveTo(w * 0.16f, h * 0.73f)
        lineTo(w * 0.56f, h * 0.34f)
        lineTo(w * 0.67f, h * 0.46f)
        lineTo(w * 0.27f, h * 0.84f)
        close()
    }
    drawPath(handle, color = accent.copy(alpha = 0.28f))
    drawPath(handle, color = ink, style = Stroke(stroke, join = StrokeJoin.Round))

    // Slider lock button
    drawCircle(color = accent, radius = size.minDimension * 0.065f, center = Offset(w * 0.44f, h * 0.57f))
    drawCircle(color = ink, radius = size.minDimension * 0.065f, center = Offset(w * 0.44f, h * 0.57f), style = Stroke(stroke * 0.75f))
}

private fun DrawScope.drawEntgitterpinzette(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.036f).coerceAtLeast(2f)

    // Tweezers arms converging to precision angled needle tips
    val arms = Path().apply {
        moveTo(w * 0.22f, h * 0.72f)
        lineTo(w * 0.66f, h * 0.24f)
        lineTo(w * 0.80f, h * 0.20f)
        lineTo(w * 0.76f, h * 0.34f)
        lineTo(w * 0.32f, h * 0.78f)
    }
    drawPath(arms, color = ink, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Inner precision tip accent
    drawLine(accent, Offset(w * 0.22f, h * 0.72f), Offset(w * 0.16f, h * 0.81f), stroke, StrokeCap.Round)
    drawLine(accent, Offset(w * 0.32f, h * 0.78f), Offset(w * 0.21f, h * 0.83f), stroke, StrokeCap.Round)

    // Tiny vinyl piece being lifted
    drawRoundRect(
        color = accent.copy(alpha = 0.35f),
        topLeft = Offset(w * 0.14f, h * 0.80f),
        size = Size(w * 0.18f, h * 0.09f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = accent,
        topLeft = Offset(w * 0.14f, h * 0.80f),
        size = Size(w * 0.18f, h * 0.09f),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(stroke * 0.65f)
    )
}

private fun DrawScope.drawHeissluftpistole(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.036f).coerceAtLeast(2f)

    // Main barrel
    drawRoundRect(
        color = accent.copy(alpha = 0.24f),
        topLeft = Offset(w * 0.16f, h * 0.28f),
        size = Size(w * 0.44f, h * 0.24f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.16f, h * 0.28f),
        size = Size(w * 0.44f, h * 0.24f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        style = Stroke(stroke)
    )
    // Metal nozzle
    drawRoundRect(
        color = ink.copy(alpha = 0.18f),
        topLeft = Offset(w * 0.60f, h * 0.33f),
        size = Size(w * 0.15f, h * 0.14f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.60f, h * 0.33f),
        size = Size(w * 0.15f, h * 0.14f),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(stroke * 0.9f)
    )
    // Pistol grip
    val grip = Path().apply {
        moveTo(w * 0.26f, h * 0.52f)
        lineTo(w * 0.42f, h * 0.52f)
        lineTo(w * 0.36f, h * 0.80f)
        lineTo(w * 0.20f, h * 0.80f)
        close()
    }
    drawPath(grip, color = accent.copy(alpha = 0.32f))
    drawPath(grip, color = ink, style = Stroke(stroke, join = StrokeJoin.Round))

    // Heat waves
    for (i in 0..2) {
        val y = h * (0.31f + i * 0.09f)
        val wave = Path().apply {
            moveTo(w * 0.79f, y)
            quadraticTo(w * 0.84f, y - h * 0.03f, w * 0.88f, y)
            quadraticTo(w * 0.91f, y + h * 0.03f, w * 0.94f, y)
        }
        drawPath(wave, color = accent, style = Stroke(stroke * 0.85f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawSelbstklebefolie(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.036f).coerceAtLeast(2f)

    // Unrolled adhesive sheet
    drawRoundRect(
        color = accent.copy(alpha = 0.22f),
        topLeft = Offset(w * 0.32f, h * 0.36f),
        size = Size(w * 0.52f, h * 0.42f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.32f, h * 0.36f),
        size = Size(w * 0.52f, h * 0.42f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(stroke)
    )

    // Curled vinyl roll cylinder on left
    drawRoundRect(
        color = accent.copy(alpha = 0.45f),
        topLeft = Offset(w * 0.16f, h * 0.20f),
        size = Size(w * 0.22f, h * 0.60f),
        cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.16f, h * 0.20f),
        size = Size(w * 0.22f, h * 0.60f),
        cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
        style = Stroke(stroke)
    )
    // Inner cardboard core ellipse
    drawCircle(color = ink.copy(alpha = 0.5f), radius = w * 0.045f, center = Offset(w * 0.27f, h * 0.30f), style = Stroke(stroke * 0.75f))

    // Peeled corner fold at bottom right
    val peel = Path().apply {
        moveTo(w * 0.68f, h * 0.78f)
        lineTo(w * 0.84f, h * 0.62f)
        lineTo(w * 0.68f, h * 0.62f)
        close()
    }
    drawPath(peel, color = accent)
    drawPath(peel, color = ink, style = Stroke(stroke * 0.8f, join = StrokeJoin.Round))
}

private fun DrawScope.drawUebertragungsfolie(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.034f).coerceAtLeast(2f)

    // Base backing sheet
    drawRoundRect(
        color = ink.copy(alpha = 0.08f),
        topLeft = Offset(w * 0.16f, h * 0.32f),
        size = Size(w * 0.54f, h * 0.48f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = ink.copy(alpha = 0.65f),
        topLeft = Offset(w * 0.16f, h * 0.32f),
        size = Size(w * 0.54f, h * 0.48f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(stroke * 0.85f)
    )

    // Overlapping translucent transfer grid film lifting off
    drawRoundRect(
        color = accent.copy(alpha = 0.20f),
        topLeft = Offset(w * 0.30f, h * 0.18f),
        size = Size(w * 0.54f, h * 0.48f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = accent,
        topLeft = Offset(w * 0.30f, h * 0.18f),
        size = Size(w * 0.54f, h * 0.48f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)))
    )

    // Cut letter "A" being transferred
    val letterA = Path().apply {
        moveTo(w * 0.47f, h * 0.54f)
        lineTo(w * 0.57f, h * 0.29f)
        lineTo(w * 0.67f, h * 0.54f)
    }
    drawPath(letterA, color = ink, style = Stroke(stroke * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawLine(ink, Offset(w * 0.51f, h * 0.46f), Offset(w * 0.63f, h * 0.46f), stroke)
}

private fun DrawScope.drawAcrylglas(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.036f).coerceAtLeast(2f)

    // Back thickness edge
    drawRoundRect(
        color = accent.copy(alpha = 0.25f),
        topLeft = Offset(w * 0.24f, h * 0.24f),
        size = Size(w * 0.58f, h * 0.56f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    // Front crystal acrylic pane
    drawRoundRect(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(w * 0.18f, h * 0.18f),
        size = Size(w * 0.58f, h * 0.56f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.18f, h * 0.18f),
        size = Size(w * 0.58f, h * 0.56f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(stroke)
    )
    // Specular glossy diagonal streaks
    drawLine(accent, Offset(w * 0.28f, h * 0.42f), Offset(w * 0.46f, h * 0.24f), stroke * 1.2f, StrokeCap.Round)
    drawLine(accent.copy(alpha = 0.65f), Offset(w * 0.34f, h * 0.56f), Offset(w * 0.62f, h * 0.28f), stroke * 0.9f, StrokeCap.Round)
    drawLine(accent.copy(alpha = 0.4f), Offset(w * 0.48f, h * 0.62f), Offset(w * 0.66f, h * 0.44f), stroke * 0.8f, StrokeCap.Round)
}

private fun DrawScope.drawAluVerbundplatte(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.034f).coerceAtLeast(2f)

    // 3-layer Dibond sandwich isometric perspective
    // Top aluminum layer
    drawRoundRect(
        color = accent.copy(alpha = 0.28f),
        topLeft = Offset(w * 0.16f, h * 0.26f),
        size = Size(w * 0.68f, h * 0.11f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.16f, h * 0.26f),
        size = Size(w * 0.68f, h * 0.11f),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(stroke)
    )

    // Middle black PE core
    drawRoundRect(
        color = ink.copy(alpha = 0.85f),
        topLeft = Offset(w * 0.16f, h * 0.40f),
        size = Size(w * 0.68f, h * 0.20f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Bottom aluminum layer
    drawRoundRect(
        color = accent.copy(alpha = 0.28f),
        topLeft = Offset(w * 0.16f, h * 0.63f),
        size = Size(w * 0.68f, h * 0.11f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.16f, h * 0.63f),
        size = Size(w * 0.68f, h * 0.11f),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(stroke)
    )

    // Layer brackets
    drawLine(accent, Offset(w * 0.24f, h * 0.50f), Offset(w * 0.76f, h * 0.50f), stroke * 0.7f, StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)))
}

private fun DrawScope.drawSchneideplotter(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.034f).coerceAtLeast(2f)

    // Stand legs
    drawLine(ink, Offset(w * 0.24f, h * 0.56f), Offset(w * 0.24f, h * 0.84f), stroke, StrokeCap.Round)
    drawLine(ink, Offset(w * 0.76f, h * 0.56f), Offset(w * 0.76f, h * 0.84f), stroke, StrokeCap.Round)
    drawLine(ink, Offset(w * 0.18f, h * 0.84f), Offset(w * 0.30f, h * 0.84f), stroke, StrokeCap.Round)
    drawLine(ink, Offset(w * 0.70f, h * 0.84f), Offset(w * 0.82f, h * 0.84f), stroke, StrokeCap.Round)

    // Plotter gantry beam
    drawRoundRect(
        color = accent.copy(alpha = 0.22f),
        topLeft = Offset(w * 0.14f, h * 0.24f),
        size = Size(w * 0.72f, h * 0.30f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.14f, h * 0.24f),
        size = Size(w * 0.72f, h * 0.30f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(stroke)
    )

    // Vinyl media sheet coming out
    drawRect(color = accent.copy(alpha = 0.16f), topLeft = Offset(w * 0.30f, h * 0.44f), size = Size(w * 0.40f, h * 0.32f))
    drawRect(color = ink, topLeft = Offset(w * 0.30f, h * 0.44f), size = Size(w * 0.40f, h * 0.32f), style = Stroke(stroke * 0.85f))

    // Cutting carriage head
    drawRoundRect(
        color = accent,
        topLeft = Offset(w * 0.48f, h * 0.28f),
        size = Size(w * 0.14f, h * 0.18f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    // Cut path on sheet
    val cutZigZag = Path().apply {
        moveTo(w * 0.38f, h * 0.66f)
        lineTo(w * 0.46f, h * 0.56f)
        lineTo(w * 0.55f, h * 0.64f)
        lineTo(w * 0.62f, h * 0.54f)
    }
    drawPath(cutZigZag, color = accent, style = Stroke(stroke * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawGrossformatdrucker(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.034f).coerceAtLeast(2f)

    // Printer body
    drawRoundRect(
        color = accent.copy(alpha = 0.18f),
        topLeft = Offset(w * 0.12f, h * 0.22f),
        size = Size(w * 0.76f, h * 0.30f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.12f, h * 0.22f),
        size = Size(w * 0.76f, h * 0.30f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(stroke)
    )
    // CMYK ink indicators
    val cmyk = listOf(Color(0xFF00BCD4), Color(0xFFE91E63), Color(0xFFFFC107), ink)
    cmyk.forEachIndexed { idx, color ->
        drawCircle(
            color = color,
            radius = size.minDimension * 0.035f,
            center = Offset(w * (0.24f + idx * 0.09f), h * 0.33f)
        )
    }

    // Printed wide banner sheet emerging
    drawRect(color = Color.White.copy(alpha = 0.75f), topLeft = Offset(w * 0.22f, h * 0.48f), size = Size(w * 0.56f, h * 0.34f))
    drawRect(color = ink, topLeft = Offset(w * 0.22f, h * 0.48f), size = Size(w * 0.56f, h * 0.34f), style = Stroke(stroke * 0.85f))

    // Color print bars on sheet
    drawRect(color = ArticleDerBlue.copy(alpha = 0.75f), topLeft = Offset(w * 0.28f, h * 0.56f), size = Size(w * 0.44f, h * 0.06f))
    drawRect(color = ArticleDieRed.copy(alpha = 0.75f), topLeft = Offset(w * 0.28f, h * 0.65f), size = Size(w * 0.30f, h * 0.05f))
    drawRect(color = ArticleDasGreen.copy(alpha = 0.75f), topLeft = Offset(w * 0.28f, h * 0.73f), size = Size(w * 0.38f, h * 0.04f))
}

private fun DrawScope.drawLaminator(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.036f).coerceAtLeast(2f)

    // Upper and lower pressure rollers
    drawRoundRect(
        color = accent.copy(alpha = 0.32f),
        topLeft = Offset(w * 0.24f, h * 0.22f),
        size = Size(w * 0.52f, h * 0.19f),
        cornerRadius = CornerRadius(h * 0.1f, h * 0.1f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.24f, h * 0.22f),
        size = Size(w * 0.52f, h * 0.19f),
        cornerRadius = CornerRadius(h * 0.1f, h * 0.1f),
        style = Stroke(stroke)
    )

    drawRoundRect(
        color = accent.copy(alpha = 0.32f),
        topLeft = Offset(w * 0.24f, h * 0.59f),
        size = Size(w * 0.52f, h * 0.19f),
        cornerRadius = CornerRadius(h * 0.1f, h * 0.1f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.24f, h * 0.59f),
        size = Size(w * 0.52f, h * 0.19f),
        cornerRadius = CornerRadius(h * 0.1f, h * 0.1f),
        style = Stroke(stroke)
    )

    // Graphic sheet feeding horizontally between rollers
    drawLine(accent, Offset(w * 0.12f, h * 0.50f), Offset(w * 0.88f, h * 0.50f), stroke * 1.6f, StrokeCap.Round)
    // Direction arrowhead
    val arrow = Path().apply {
        moveTo(w * 0.79f, h * 0.43f)
        lineTo(w * 0.89f, h * 0.50f)
        lineTo(w * 0.79f, h * 0.57f)
    }
    drawPath(arrow, color = ink, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawLeuchtkasten(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.036f).coerceAtLeast(2f)

    // Warm illumination glow behind box
    drawRoundRect(
        color = Color(0xFFFFD54F).copy(alpha = 0.35f),
        topLeft = Offset(w * 0.14f, h * 0.24f),
        size = Size(w * 0.72f, h * 0.44f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Lightbox aluminum profile housing
    drawRoundRect(
        color = accent.copy(alpha = 0.16f),
        topLeft = Offset(w * 0.18f, h * 0.28f),
        size = Size(w * 0.64f, h * 0.36f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.18f, h * 0.28f),
        size = Size(w * 0.64f, h * 0.36f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(stroke * 1.15f)
    )
    // Luminous sign lines inside
    drawLine(accent, Offset(w * 0.28f, h * 0.42f), Offset(w * 0.72f, h * 0.42f), stroke * 1.3f, StrokeCap.Round)
    drawLine(ink.copy(alpha = 0.6f), Offset(w * 0.34f, h * 0.52f), Offset(w * 0.66f, h * 0.52f), stroke * 0.9f, StrokeCap.Round)

    // Light rays above & below
    for (xFrac in listOf(0.30f, 0.50f, 0.70f)) {
        drawLine(Color(0xFFF59E0B), Offset(w * xFrac, h * 0.14f), Offset(w * xFrac, h * 0.21f), stroke * 0.85f, StrokeCap.Round)
        drawLine(Color(0xFFF59E0B), Offset(w * xFrac, h * 0.71f), Offset(w * xFrac, h * 0.78f), stroke * 0.85f, StrokeCap.Round)
    }
}

private fun DrawScope.drawProfilbuchstaben(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.038f).coerceAtLeast(2f)

    // 3D extruded shadow of letter "A"
    val shadowA = Path().apply {
        moveTo(w * 0.28f, h * 0.76f)
        lineTo(w * 0.54f, h * 0.22f)
        lineTo(w * 0.80f, h * 0.76f)
    }
    drawPath(shadowA, color = accent.copy(alpha = 0.35f), style = Stroke(stroke * 2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Front channel letter "A"
    val frontA = Path().apply {
        moveTo(w * 0.22f, h * 0.72f)
        lineTo(w * 0.48f, h * 0.18f)
        lineTo(w * 0.74f, h * 0.72f)
    }
    drawPath(frontA, color = accent, style = Stroke(stroke * 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(frontA, color = ink, style = Stroke(stroke * 0.75f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawLine(accent, Offset(w * 0.33f, h * 0.54f), Offset(w * 0.63f, h * 0.54f), stroke * 1.9f, StrokeCap.Round)
    drawLine(ink, Offset(w * 0.33f, h * 0.54f), Offset(w * 0.63f, h * 0.54f), stroke * 0.65f, StrokeCap.Round)
}

private fun DrawScope.drawBanner(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.036f).coerceAtLeast(2f)

    // Banner rectangle
    drawRoundRect(
        color = accent.copy(alpha = 0.18f),
        topLeft = Offset(w * 0.14f, h * 0.24f),
        size = Size(w * 0.72f, h * 0.52f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.14f, h * 0.24f),
        size = Size(w * 0.72f, h * 0.52f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(stroke)
    )
    // Metal eyelets / Ösen at 6 perimeter points
    val eyeletR = size.minDimension * 0.042f
    val pts = listOf(
        Offset(w * 0.21f, h * 0.31f),
        Offset(w * 0.50f, h * 0.31f),
        Offset(w * 0.79f, h * 0.31f),
        Offset(w * 0.21f, h * 0.69f),
        Offset(w * 0.50f, h * 0.69f),
        Offset(w * 0.79f, h * 0.69f)
    )
    pts.forEach { p ->
        drawCircle(color = accent, radius = eyeletR, center = p, style = Stroke(stroke * 0.9f))
    }
    // Graphic stripe in center
    drawLine(ink.copy(alpha = 0.7f), Offset(w * 0.28f, h * 0.50f), Offset(w * 0.72f, h * 0.50f), stroke * 1.2f, StrokeCap.Round)
}

private fun DrawScope.drawLedModul(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.034f).coerceAtLeast(2f)

    // Connecting twin power wires
    drawLine(ArticleDieRed, Offset(w * 0.08f, h * 0.44f), Offset(w * 0.20f, h * 0.44f), stroke * 0.9f, StrokeCap.Round)
    drawLine(ink, Offset(w * 0.08f, h * 0.56f), Offset(w * 0.20f, h * 0.56f), stroke * 0.9f, StrokeCap.Round)
    drawLine(ArticleDieRed, Offset(w * 0.80f, h * 0.44f), Offset(w * 0.92f, h * 0.44f), stroke * 0.9f, StrokeCap.Round)
    drawLine(ink, Offset(w * 0.80f, h * 0.56f), Offset(w * 0.92f, h * 0.56f), stroke * 0.9f, StrokeCap.Round)

    // Waterproof PCB module housing
    drawRoundRect(
        color = accent.copy(alpha = 0.20f),
        topLeft = Offset(w * 0.20f, h * 0.34f),
        size = Size(w * 0.60f, h * 0.32f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.20f, h * 0.34f),
        size = Size(w * 0.60f, h * 0.32f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(stroke)
    )
    // 3 glowing SMD LED chips
    for (xFrac in listOf(0.33f, 0.50f, 0.67f)) {
        drawCircle(color = Color(0xFFFFD54F).copy(alpha = 0.45f), radius = size.minDimension * 0.09f, center = Offset(w * xFrac, h * 0.50f))
        drawRoundRect(
            color = Color(0xFFFFB300),
            topLeft = Offset(w * xFrac - w * 0.045f, h * 0.44f),
            size = Size(w * 0.09f, h * 0.12f),
            cornerRadius = CornerRadius(3f, 3f)
        )
    }
}

private fun DrawScope.drawNetzteil(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.036f).coerceAtLeast(2f)

    // Input & output cables
    drawLine(ink, Offset(w * 0.08f, h * 0.50f), Offset(w * 0.22f, h * 0.50f), stroke * 1.1f, StrokeCap.Round)
    drawLine(accent, Offset(w * 0.78f, h * 0.44f), Offset(w * 0.92f, h * 0.44f), stroke, StrokeCap.Round)
    drawLine(ink, Offset(w * 0.78f, h * 0.56f), Offset(w * 0.92f, h * 0.56f), stroke, StrokeCap.Round)

    // Aluminum IP67 sealed housing
    drawRoundRect(
        color = accent.copy(alpha = 0.22f),
        topLeft = Offset(w * 0.22f, h * 0.26f),
        size = Size(w * 0.56f, h * 0.48f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.22f, h * 0.26f),
        size = Size(w * 0.56f, h * 0.48f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(stroke)
    )
    // Lightning bolt symbol inside
    val bolt = Path().apply {
        moveTo(w * 0.54f, h * 0.34f)
        lineTo(w * 0.43f, h * 0.51f)
        lineTo(w * 0.51f, h * 0.51f)
        lineTo(w * 0.46f, h * 0.66f)
        lineTo(w * 0.58f, h * 0.48f)
        lineTo(w * 0.50f, h * 0.48f)
        close()
    }
    drawPath(bolt, color = accent)
}

private fun DrawScope.drawEntgittern(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.036f).coerceAtLeast(2f)

    // Sheet with negative vinyl being peeled up from top-right
    drawRoundRect(
        color = ink.copy(alpha = 0.08f),
        topLeft = Offset(w * 0.16f, h * 0.28f),
        size = Size(w * 0.64f, h * 0.54f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.16f, h * 0.28f),
        size = Size(w * 0.64f, h * 0.54f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(stroke)
    )
    // Remaining crisp cut letter "B" / rectangle graphic
    drawRoundRect(
        color = accent,
        topLeft = Offset(w * 0.26f, h * 0.44f),
        size = Size(w * 0.24f, h * 0.28f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    // Peeling matrix flap
    val peelFlap = Path().apply {
        moveTo(w * 0.54f, h * 0.28f)
        lineTo(w * 0.80f, h * 0.52f)
        lineTo(w * 0.84f, h * 0.18f)
        close()
    }
    drawPath(peelFlap, color = accent.copy(alpha = 0.32f))
    drawPath(peelFlap, color = ink, style = Stroke(stroke * 0.9f, join = StrokeJoin.Round))
    // Curved lift arrow
    val liftArrow = Path().apply {
        moveTo(w * 0.62f, h * 0.44f)
        quadraticTo(w * 0.72f, h * 0.28f, w * 0.86f, h * 0.22f)
    }
    drawPath(liftArrow, color = accent, style = Stroke(stroke, cap = StrokeCap.Round))
}

private fun DrawScope.drawAusmessen(accent: Color, ink: Color) {
    val w = size.width
    val h = size.height
    val stroke = (size.minDimension * 0.036f).coerceAtLeast(2f)

    // Shopfront window frame being measured
    drawRoundRect(
        color = accent.copy(alpha = 0.14f),
        topLeft = Offset(w * 0.20f, h * 0.34f),
        size = Size(w * 0.60f, h * 0.44f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(w * 0.20f, h * 0.34f),
        size = Size(w * 0.60f, h * 0.44f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(stroke)
    )

    // Top dimension ruler line with arrowheads
    drawLine(accent, Offset(w * 0.20f, h * 0.20f), Offset(w * 0.80f, h * 0.20f), stroke, StrokeCap.Round)
    drawLine(accent, Offset(w * 0.20f, h * 0.14f), Offset(w * 0.20f, h * 0.26f), stroke, StrokeCap.Round)
    drawLine(accent, Offset(w * 0.80f, h * 0.14f), Offset(w * 0.80f, h * 0.26f), stroke, StrokeCap.Round)

    // Measurement ticks along bottom
    for (i in 0..6) {
        val x = w * (0.24f + i * 0.086f)
        val tickH = if (i % 2 == 0) h * 0.10f else h * 0.06f
        drawLine(ink.copy(alpha = 0.75f), Offset(x, h * 0.78f - tickH), Offset(x, h * 0.78f), stroke * 0.75f)
    }
}

private fun DrawScope.drawCustomCategoryFallback(category: WordCategory, accent: Color, ink: Color) {
    when (category) {
        WordCategory.TOOLS -> drawRakel(accent, ink)
        WordCategory.MATERIALS -> drawSelbstklebefolie(accent, ink)
        WordCategory.EQUIPMENT -> drawSchneideplotter(accent, ink)
        WordCategory.PRODUCTS -> drawLeuchtkasten(accent, ink)
        WordCategory.ELECTRICAL -> drawLedModul(accent, ink)
        WordCategory.PROCESSES -> drawAusmessen(accent, ink)
    }
}
