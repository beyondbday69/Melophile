package com.maxrave.simpmusic.utils

import androidx.compose.runtime.Composable
import com.kmpalette.loader.NetworkLoader
import com.kmpalette.loader.rememberNetworkLoader
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO

private val sharedPaletteHttpClient by lazy {
    HttpClient(CIO)
}

@Composable
fun rememberPaletteNetworkLoader(): NetworkLoader =
    rememberNetworkLoader(sharedPaletteHttpClient)
