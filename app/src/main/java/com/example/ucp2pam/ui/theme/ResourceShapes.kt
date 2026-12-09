package com.example.ucp2pam.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.dimensionResource
import com.example.ucp2pam.R

@Composable
internal fun resourceShapes() = Shapes(
    extraSmall = RoundedCornerShape(dimensionResource(R.dimen.corner_extra_small)),
    small = RoundedCornerShape(dimensionResource(R.dimen.corner_small)),
    medium = RoundedCornerShape(dimensionResource(R.dimen.corner_medium)),
    large = RoundedCornerShape(dimensionResource(R.dimen.corner_field)),
    extraLarge = RoundedCornerShape(dimensionResource(R.dimen.corner_extra_large))
)
