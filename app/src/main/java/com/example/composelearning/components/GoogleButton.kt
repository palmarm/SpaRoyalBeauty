package com.example.composelearning.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun GoogleButton(
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    primaryText: String = "Sign in with Google",
    secondaryText: String = "Please wait...",
    //icon: DrawableResource = Resources.Image.GoogleLogo,
//    shape: Shape = RoundedCornerShape(size = 99.dp),
//    backgroundColor: Color = SurfaceLighter,
//    borderColor: Color = BorderIdle,
//    progressIndicatorColor: Color = IconSecondary,
    onClick: () -> Unit,
) {

}