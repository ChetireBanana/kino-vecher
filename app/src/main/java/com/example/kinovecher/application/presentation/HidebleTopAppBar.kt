@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.kinovecher.application.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.kinovecher.R

@Composable
fun HidableTopAppBar(
    isVisible: Boolean,
    title: String?,
    onBackClick: () -> Unit,
    hidable: Boolean = false

) {
    if (hidable){
        AnimatedVisibility(
            visible = isVisible,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
        ) {
            TopAppBar(
                title = {title?.let {Text(it)}},
                navigationIcon = {
                    IconButton(onClick = onBackClick){
                        Icon(
                            painter = painterResource(R.drawable.icon_caret_left),
                            contentDescription = "Back"
                        )
                    }
                },
                modifier = Modifier
            )
        }
    } else {
        TopAppBar(
            title = {title?.let {Text(it)}},
            navigationIcon = {
                IconButton(onClick = onBackClick){
                    Icon(
                        painter = painterResource(R.drawable.icon_caret_left),
                        contentDescription = "Back"
                    )
                }
            },
            modifier = Modifier
        )
    }
}