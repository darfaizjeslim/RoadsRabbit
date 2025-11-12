package com.roadsrabbit.games.ndjnx.game

import android.graphics.Bitmap
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun RoadScreen(link: String) {
    var isLoading by remember { mutableStateOf(true) }
    var isFirstLoad by remember { mutableStateOf(true) }
    var browserView by remember { mutableStateOf<WebView?>(null) }
    
    BackHandler {
        browserView?.let {
            if (it.canGoBack()) {
                it.goBack()
            }
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            browserView?.destroy()
        }
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, address: String?, favicon: Bitmap?) {
                            super.onPageStarted(view, address, favicon)
                            if (isFirstLoad) {
                                isLoading = true
                            }
                        }
                        
                        override fun onPageFinished(view: WebView?, address: String?) {
                            super.onPageFinished(view, address)
                            isLoading = false
                            isFirstLoad = false
                        }
                        
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            return false
                        }
                    }
                    
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        builtInZoomControls = false
                        displayZoomControls = false
                        setSupportZoom(false)
                        cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                    }
                    
                    loadUrl(link)
                    browserView = this
                }
            },
            update = { },
            modifier = Modifier.fillMaxSize()
        )
        
        if (isLoading && isFirstLoad) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }
    }
}

