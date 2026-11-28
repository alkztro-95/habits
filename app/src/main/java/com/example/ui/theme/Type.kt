package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

@OptIn(ExperimentalTextApi::class)
private fun robotoFlexAxisFont(weight: FontWeight): Font = Font(
    resId = R.font.roboto_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight)
    )
)

@OptIn(ExperimentalTextApi::class)
private fun robotoSerifAxisFont(
    weight: FontWeight,
    style: FontStyle = FontStyle.Normal
): Font = Font(
    resId = if (style == FontStyle.Italic) R.font.roboto_serif_italic else R.font.roboto_serif,
    weight = weight,
    style = style,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight.coerceIn(100, 900))
    )
)

@OptIn(ExperimentalTextApi::class)
private fun robotoMonoAxisFont(weight: FontWeight): Font = Font(
    resId = R.font.roboto_mono,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight.coerceIn(100, 700))
    )
)

@OptIn(ExperimentalTextApi::class)
val RobotoFlexFamily = FontFamily(
    Font(
        resId = R.font.roboto_flex,
        weight = FontWeight.W100,
        variationSettings = FontVariation.Settings(FontVariation.weight(100))
    ),
    robotoFlexAxisFont(FontWeight.W200),
    robotoFlexAxisFont(FontWeight.W300),
    robotoFlexAxisFont(FontWeight.W400),
    robotoFlexAxisFont(FontWeight.W500),
    robotoFlexAxisFont(FontWeight.W600),
    robotoFlexAxisFont(FontWeight.W700),
    Font(
        resId = R.font.roboto_flex,
        weight = FontWeight.W800,
        variationSettings = FontVariation.Settings(FontVariation.weight(800))
    ),
    Font(
        resId = R.font.roboto_flex,
        weight = FontWeight.W900,
        variationSettings = FontVariation.Settings(FontVariation.weight(900))
    )
)

@OptIn(ExperimentalTextApi::class)
val RobotoFlexCondensedItalicFamily = FontFamily(
    Font(
        resId = R.font.roboto_flex,
        weight = FontWeight.W800,
        style = FontStyle.Italic,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(800),
            FontVariation.width(75f),
            FontVariation.slant(-10f)
        )
    )
)

val RobotoSerifFamily = FontFamily(
    robotoSerifAxisFont(FontWeight.Normal, FontStyle.Normal),
    robotoSerifAxisFont(FontWeight.Normal, FontStyle.Italic),
    robotoSerifAxisFont(FontWeight.Medium, FontStyle.Normal),
    robotoSerifAxisFont(FontWeight.Medium, FontStyle.Italic),
    robotoSerifAxisFont(FontWeight.SemiBold, FontStyle.Normal),
    robotoSerifAxisFont(FontWeight.SemiBold, FontStyle.Italic),
    robotoSerifAxisFont(FontWeight.Bold, FontStyle.Normal),
    robotoSerifAxisFont(FontWeight.Bold, FontStyle.Italic)
)

val RobotoMonoFamily = FontFamily(
    robotoMonoAxisFont(FontWeight.ExtraLight),
    robotoMonoAxisFont(FontWeight.Light),
    robotoMonoAxisFont(FontWeight.Normal),
    robotoMonoAxisFont(FontWeight.Medium),
    robotoMonoAxisFont(FontWeight.SemiBold),
    robotoMonoAxisFont(FontWeight.Bold),
    robotoMonoAxisFont(FontWeight.ExtraBold)
)

/**
 * Editorial & Tabular semantic helpers for the tri-font typography system.
 */
object RitmoTextStyles {
    val EditorialSubtitle = TextStyle(
        fontFamily = RobotoSerifFamily,
        fontWeight = FontWeight.Medium,
        fontStyle = FontStyle.Italic,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    )

    val EditorialCallout = TextStyle(
        fontFamily = RobotoSerifFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Italic,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp
    )

    val EditorialCategory = TextStyle(
        fontFamily = RobotoSerifFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.25.sp
    )

    val EditorialHeadline = TextStyle(
        fontFamily = RobotoSerifFamily,
        fontWeight = FontWeight.Bold,
        fontStyle = FontStyle.Normal,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.2).sp
    )

    val MonoBadge = TextStyle(
        fontFamily = RobotoMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
        fontFeatureSettings = "tnum"
    )

    val MonoLabel = TextStyle(
        fontFamily = RobotoMonoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum"
    )

    val MonoDate = TextStyle(
        fontFamily = RobotoMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = "tnum"
    )

    val MonoMetric = TextStyle(
        fontFamily = RobotoMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.2).sp,
        fontFeatureSettings = "tnum"
    )

    val BentoHabitTitle = TextStyle(
        fontFamily = RobotoFlexCondensedItalicFamily,
        fontWeight = FontWeight.W800,
        fontStyle = FontStyle.Italic,
        fontSize = 24.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.4).sp
    )
}

val RitmoTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.Black,
        fontSize = 48.sp,
        lineHeight = 52.sp,
        letterSpacing = (-1.0).sp
    ),
    displayMedium = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.Black,
        fontSize = 40.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.8).sp
    ),
    displaySmall = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.Black,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.Black,
        fontSize = 30.sp,
        lineHeight = 35.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 25.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp
    ),
    titleMedium = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.05.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp
    ),
    bodySmall = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelLarge = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.25.sp
    ),
    labelSmall = TextStyle(
        fontFamily = RobotoFlexFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.35.sp
    )
)
