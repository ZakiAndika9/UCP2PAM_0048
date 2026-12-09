package com.example.ucp2pam.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.ucp2pam.R

@Composable
private fun resourceStyle(size: Int, line: Int, spacing: Int = R.dimen.letter_spacing_none,
                          weight: FontWeight = FontWeight.Normal): TextStyle = TextStyle(
    fontFamily = FontFamily.Default, fontWeight = weight,
    fontSize = with(LocalDensity.current) { dimensionResource(size).toSp() },
    lineHeight = with(LocalDensity.current) { dimensionResource(line).toSp() },
    letterSpacing = with(LocalDensity.current) { dimensionResource(spacing).toSp() }
)

@Composable
internal fun resourceTypography() = Typography(
    displayLarge = resourceStyle(R.dimen.text_display_large, R.dimen.line_display_large, R.dimen.letter_spacing_display),
    displayMedium = resourceStyle(R.dimen.text_display_medium, R.dimen.line_display_medium),
    displaySmall = resourceStyle(R.dimen.text_display_small, R.dimen.line_display_small),
    headlineLarge = resourceStyle(R.dimen.text_headline_large, R.dimen.line_headline_large),
    headlineMedium = resourceStyle(R.dimen.text_headline_medium, R.dimen.line_headline_medium),
    headlineSmall = resourceStyle(R.dimen.text_headline_small, R.dimen.line_headline_small),
    titleLarge = resourceStyle(R.dimen.text_title_large, R.dimen.line_title_large),
    titleMedium = resourceStyle(R.dimen.text_body, R.dimen.text_line_height, R.dimen.letter_spacing_title, FontWeight.Medium),
    titleSmall = resourceStyle(R.dimen.text_title_small, R.dimen.line_title_small, R.dimen.letter_spacing_title, FontWeight.Medium),
    bodyLarge = resourceStyle(R.dimen.text_body, R.dimen.text_line_height, R.dimen.text_letter_spacing),
    bodyMedium = resourceStyle(R.dimen.text_title_small, R.dimen.line_title_small, R.dimen.letter_spacing_body),
    bodySmall = resourceStyle(R.dimen.text_body_small, R.dimen.line_body_small, R.dimen.text_letter_spacing),
    labelLarge = resourceStyle(R.dimen.text_title_small, R.dimen.line_title_small, R.dimen.letter_spacing_title, FontWeight.Medium),
    labelMedium = resourceStyle(R.dimen.text_body_small, R.dimen.line_body_small, R.dimen.text_letter_spacing, FontWeight.Medium),
    labelSmall = resourceStyle(R.dimen.text_label_small, R.dimen.line_body_small, R.dimen.text_letter_spacing, FontWeight.Medium)
)
