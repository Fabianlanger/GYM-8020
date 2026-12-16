package nl.ibs.gym8020.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import nl.ibs.gym8020.R
import nl.ibs.gym8020.core.logic.WeightUnit
import nl.ibs.gym8020.core.stats.*
import nl.ibs.gym8020.ui.theme.Gym
import nl.ibs.gym8020.ui.theme.Poppins
import java.time.format.DateTimeFormatter

private val pictures = intArrayOf(
    R.drawable.volume_badge_01_giant_panda,
    R.drawable.volume_badge_02_ostrich,
    R.drawable.volume_badge_03_sumo_wrestler,
    R.drawable.volume_badge_04_shetland_pony,
    R.drawable.volume_badge_05_lion,
    R.drawable.volume_badge_06_upright_piano,
    R.drawable.volume_badge_07_zebra,
    R.drawable.volume_badge_08_dolphin,
    R.drawable.volume_badge_09_polar_bear,
    R.drawable.volume_badge_10_grand_piano,
    R.drawable.volume_badge_11_friesian_horse,
    R.drawable.volume_badge_12_cow,
    R.drawable.volume_badge_13_bison,
    R.drawable.volume_badge_14_cubic_metre_of_water,
    R.drawable.volume_badge_15_giraffe,
    R.drawable.volume_badge_16_hippo,
    R.drawable.volume_badge_17_elephant_seal,
    R.drawable.volume_badge_18_rhinoceros,
    R.drawable.volume_badge_19_air_ambulance,
    R.drawable.volume_badge_20_delivery_van,
    R.drawable.volume_badge_21_orca,
    R.drawable.volume_badge_22_monster_truck,
    R.drawable.volume_badge_23_elephant,
    R.drawable.volume_badge_24_dom_tower_bell,
    R.drawable.volume_badge_25_t_rex,
    R.drawable.volume_badge_26_hubble,
    R.drawable.volume_badge_27_moai,
    R.drawable.volume_badge_28_lunar_lander,
    R.drawable.volume_badge_29_whale_shark,
    R.drawable.volume_badge_30_stonehenge,
    R.drawable.volume_badge_31_humpback_whale,
    R.drawable.volume_badge_32_passenger_jet,
    R.drawable.volume_badge_33_truck,
    R.drawable.volume_badge_34_argentinosaurus,
    R.drawable.volume_badge_35_space_shuttle,
    R.drawable.volume_badge_36_locomotive,
    R.drawable.volume_badge_37_blue_whale,
    R.drawable.volume_badge_38_airship,
    R.drawable.volume_badge_39_jumbo_jet,
    R.drawable.volume_badge_40_statue_of_liberty,
    R.drawable.volume_badge_41_double_deck_jet,
    R.drawable.volume_badge_42_high_speed_train,
    R.drawable.volume_badge_43_iss,
    R.drawable.volume_badge_44_cumulus_cloud,
    R.drawable.volume_badge_45_gold_reserves,
    R.drawable.volume_badge_46_wind_turbine,
    R.drawable.volume_badge_47_launch_vehicle,
    R.drawable.volume_badge_48_tower_bridge,
    R.drawable.volume_badge_49_giant_sequoia,
    R.drawable.volume_badge_50_container_crane,
    R.drawable.volume_badge_51_london_eye,
    R.drawable.volume_badge_52_olympic_pool,
    R.drawable.volume_badge_53_moon_rocket,
    R.drawable.volume_badge_54_tunnel_borer,
    R.drawable.volume_badge_55_pantheon,
    R.drawable.volume_badge_56_botlek_bridge,
    R.drawable.volume_badge_57_erasmus_bridge,
    R.drawable.volume_badge_58_van_brienenoord_bridge,
    R.drawable.volume_badge_59_eiffel_tower,
)

private fun weight(kg: Double, unit: WeightUnit) =
    ComparisonFormat.volume(kg, unit) + " " + unit.name.lowercase()

@Composable
private fun Medal(level: Int, modifier: Modifier) {
    val name = stringArrayResource(R.array.volume_names)[level - 1]
    val measure = rememberTextMeasurer()
    val label = measure.measure(name.uppercase(), TextStyle(
        color = Gym.Bg, fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 14.sp,
    ))
    Box(modifier.aspectRatio(260f / 246f)) {
        Image(painterResource(R.drawable.volume_badge_frame), null, Modifier.fillMaxSize())
        Image(painterResource(pictures[level - 1]), name, Modifier.fillMaxSize())
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height * 216 / 246)
            val factor = minOf(size.width * 160 / 260 / label.size.width, size.height * 22 / 246 / label.size.height)
            scale(factor, factor, center) {
                drawText(label, topLeft = center - Offset(label.size.width / 2f, label.size.height / 2f))
            }
        }
    }
}

@Composable
private fun Badge(title: String, badge: VolumeBadge, unit: WeightUnit, modifier: Modifier, record: Boolean = false) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        if (badge.level > 0) Medal(badge.level, Modifier.widthIn(max = 200.dp).fillMaxWidth())
        Text(weight(badge.kg, unit), color = Gym.Yellow, style = MaterialTheme.typography.titleMedium)
        if (badge.newLevel) Text(stringResource(R.string.vol_new), color = Gym.Gold)
        if (record) {
            val count = pictures.size
            Canvas(Modifier.fillMaxWidth().padding(vertical = 6.dp).height(10.dp)) {
                val step = size.width / count
                repeat(count) { i ->
                    drawRect(if (i < badge.level) Gym.Yellow else Gym.Muted.copy(alpha = .35f),
                        Offset(i * step, 0f), Size(step * .72f, size.height))
                }
            }
            Text("${badge.level} / $count", color = Gym.Muted)
        } else badge.remaining?.let { gap ->
            val left = if (unit.fromKg(gap) < 1) "< 1 " + unit.name.lowercase() else weight(gap, unit)
            val next = stringArrayResource(R.array.volume_names)[badge.level]
            Text(stringResource(R.string.vol_next, left, next), style = MaterialTheme.typography.bodySmall,
                color = Gym.Muted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun BadgePair(summary: VolumeSummary, unit: WeightUnit, records: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Badge(stringResource(if (records) R.string.vol_best else R.string.vol_session),
            summary.training, unit, Modifier.weight(1f), records)
        Badge(stringResource(if (records) R.string.vol_best_week else R.string.vol_week),
            summary.week, unit, Modifier.weight(1f), records)
    }
}

@Composable
internal fun VolumePanel(rows: List<TrainingVolume>, unit: WeightUnit) {
    if (rows.isEmpty()) return
    Badge(stringResource(R.string.vol_total), VolumeBadge(rows.sumOf { it.kg }), unit, Modifier.fillMaxWidth())
    var weekly by remember { mutableStateOf(false) }
    var selected by remember(rows) { mutableStateOf<String?>(null) }
    val filtered = remember(rows, selected) { rows.filter { selected == null || it.workout == selected } }
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (listOf<String?>(null) + rows.map { it.workout }.distinct()).forEach { name ->
            FilterChip(selected == name, { selected = name }, { Text(name ?: stringResource(R.string.vol_all)) })
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(!weekly, { weekly = false }, { Text(stringResource(R.string.vol_by_session)) })
        FilterChip(weekly, { weekly = true }, { Text(stringResource(R.string.vol_by_week)) })
    }
    if (weekly) {
        val weeks = filtered.weeklyKg()
        val end = filtered.last().monday
        val fmt = DateTimeFormatter.ofPattern("d MMM")
        val bars = (11 downTo 0).map { end.minusWeeks(it.toLong()) }.filter { it >= filtered.first().monday }
        BarChart(bars.map { it.format(fmt) to (weeks[it] ?: 0.0) }, format = { weight(it, unit) })
        val best = weeks.maxBy { it.value }
        val level = VolumeBadge(best.value).level
        val name = stringArrayResource(R.array.volume_names).getOrNull(level - 1)
        Text(listOfNotNull(stringResource(R.string.vol_best_week), best.key.toString(),
            weight(best.value, unit), name).joinToString(" · "), color = Gym.Gold)
    } else {
        val points = filtered.map { Point(it.date, it.kg) }
        LineChart(points, format = { weight(it, unit) }, trend = points.volumeTrend(),
            unit = unit.name.lowercase(), connect = false, dotRadius = 3.dp)
        Text(stringResource(R.string.vol_avg), color = Gym.Muted, style = MaterialTheme.typography.bodySmall)
    }
}
