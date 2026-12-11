package com.example.projectfinalfarmramiro.ui.screens.splash

import android.window.SplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.R
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.os.trace

@Composable
fun SplashScreen(
    onResult: (Boolean) -> Unit,
    viewmodel: SplashViewModel = viewModel(factory = SplashViewModel.factory)
){
    val isLoggedIn by viewmodel.isLoggedIn.collectAsStateWithLifecycle()

    LaunchedEffect(isLoggedIn){
        isLoggedIn?.let { onResult }
    }

    SplashContent()
}

@Composable
fun SplashContent(modifier: Modifier = Modifier){
    val colors = MaterialTheme.colorScheme
    Box(modifier = modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(colors.primary,  SplashDarkGreen))
        ), contentAlignment = Alignment.Center
    ){
        Column(
            modifier = Modifier.safeDrawingPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(132.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Box(contentAlignment = Alignment.Center){
                    Icon(
                        imageVector = Icons.Outlined.Pets,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(96.dp)
                    )
                }
            }

            Spacer(modifier = modifier.height(24.dp))

            Text(
                text = stringResource(R.string.splash_title),
                style = MaterialTheme.typography.displayLarge,
                color = colors.onPrimary
            )
            Text(
                text = stringResource(R.string.splash_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = modifier.height(24.dp))

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(0.5f),
                color = colors.onPrimary,
                trackColor = colors.onPrimary.copy(alpha = 0.3f)
            )
            Spacer(modifier = modifier.height(12.dp))
            Text(
                text = stringResource(R.string.splash_checking),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onPrimary
            )
        }
    }
}
