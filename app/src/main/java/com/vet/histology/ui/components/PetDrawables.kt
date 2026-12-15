package com.vet.histology.ui.components

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Подключение PNG-арта алхимии и питомца.
 *
 * Ресурсы ищутся по имени файла (getIdentifier), поэтому картинки могут
 * лежать в любых подпапках res/drawable (elements/, pet/parts/, pet/stages/).
 * Если файла нет — рисуется заглушка в фирменном стиле (синее стекло + золото),
 * игра не ломается; когда PNG появится — подхватится автоматически.
 */
object PetDrawables {

    /** Возвращает id drawable-ресурса по имени файла, 0 если не найден. */
    fun resId(context: Context, name: String): Int =
        context.resources.getIdentifier(name, "drawable", context.packageName)

    /** Редкость → суффикс файла: brain_common, wings_epic, head_legendary... */
    fun raritySuffix(rarity: Int): String = when (rarity) {
        1 -> "common"
        2 -> "uncommon"
        3 -> "rare"
        4 -> "epic"
        5 -> "legendary"
        else -> "common"
    }

    /** Имя файла стадии: stage_1_zygote ... stage_4_enlightened (+ _gold). */
    fun stageResName(stage: Int, golden: Boolean): String {
        val base = when (stage) {
            1 -> "stage_1_zygote"
            2 -> "stage_2_morula"
            3 -> "stage_3_atlas_beast"
            else -> "stage_4_enlightened"
        }
        return if (golden) "${base}_gold" else base
    }
}

/**
 * Иконка элемента алхимии L1–L4.
 * Ищет `drawable/<id>.png`, иначе заглушка.
 */
@Composable
fun ElementImage(id: String, name: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val resId = PetDrawables.resId(context, id)
    if (resId != 0) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = name,
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
    } else {
        GlassPlaceholder(name, modifier)
    }
}

/**
 * Иконка части питомца L5.
 * Ищет `drawable/<partType>_<rarity>.png`.
 * Fallback: `<partType>_common` → `<partType>` → заглушка.
 */
@Composable
fun PartImage(partType: String, rarity: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val resId = PetDrawables.resId(context, "${partType}_${PetDrawables.raritySuffix(rarity)}")
        .takeIf { it != 0 }
        ?: PetDrawables.resId(context, "${partType}_common").takeIf { it != 0 }
        ?: PetDrawables.resId(context, partType)
    if (resId != 0) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = partType,
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
    } else {
        GlassPlaceholder(partType, modifier)
    }
}

/**
 * Стадия питомца: `drawable/pet/stages/stage_N_*.png`,
 * золотой вариант — `..._gold.png`.
 */
@Composable
fun StageImage(stage: Int, golden: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val resId = PetDrawables.resId(context, PetDrawables.stageResName(stage, golden))
    if (resId != 0) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = "Стадия $stage",
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
    } else {
        GlassPlaceholder("S$stage", modifier)
    }
}

/** Заглушка в фирменном стиле: синее стекло + золотая буква. */
@Composable
private fun GlassPlaceholder(label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20))
            .background(Brush.radialGradient(listOf(Color(0x884FA3E3), Color(0x331B5FA8)))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.take(1).uppercase(),
            color = Color(0xFFFFD75E),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}