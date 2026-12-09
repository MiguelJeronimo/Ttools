package com.example.TibiaTools.presentation.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.TibiaTools.presentation.components.CustomLinearWavyProgressIndicator
import com.example.TibiaTools.presentation.components.ErrorMessage
import com.example.TibiaTools.presentation.theme.TibiaToolsTheme

private const val TIBIA_MAPS_URL = "https://tibiamaps.github.io/tibia-map/"
private const val PINCH_ZOOM_IN_THRESHOLD = 1.15f
private const val PINCH_ZOOM_OUT_THRESHOLD = 0.85f

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun TibiaMapsScreen(
    modifier: Modifier = Modifier,
    url: String = TIBIA_MAPS_URL
) {
    val isInPreview = LocalInspectionMode.current
    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var canGoBack by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = canGoBack) {
        webViewRef?.goBack()
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            if (isInPreview) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = "Tibia Maps",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Tibia Maps",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = url,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            isNestedScrollingEnabled = false
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                setSupportZoom(false)
                                builtInZoomControls = false
                                displayZoomControls = false
                            }

                            var accumulatedScale = 1f
                            val scaleDetector = ScaleGestureDetector(
                                context,
                                object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                                    override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                                        accumulatedScale = 1f
                                        return true
                                    }

                                    override fun onScale(detector: ScaleGestureDetector): Boolean {
                                        accumulatedScale *= detector.scaleFactor
                                        if (accumulatedScale >= PINCH_ZOOM_IN_THRESHOLD) {
                                            accumulatedScale = 1f
                                            dispatchMapWheelZoom(
                                                webView = this@apply,
                                                zoomIn = true,
                                                focusX = detector.focusX,
                                                focusY = detector.focusY
                                            )
                                        } else if (accumulatedScale <= PINCH_ZOOM_OUT_THRESHOLD) {
                                            accumulatedScale = 1f
                                            dispatchMapWheelZoom(
                                                webView = this@apply,
                                                zoomIn = false,
                                                focusX = detector.focusX,
                                                focusY = detector.focusY
                                            )
                                        }
                                        return true
                                    }
                                }
                            )

                            setOnTouchListener { view, event ->
                                when (event.actionMasked) {
                                    MotionEvent.ACTION_DOWN,
                                    MotionEvent.ACTION_POINTER_DOWN,
                                    MotionEvent.ACTION_MOVE -> {
                                        view.parent?.requestDisallowInterceptTouchEvent(true)
                                    }
                                    MotionEvent.ACTION_UP,
                                    MotionEvent.ACTION_CANCEL -> {
                                        view.parent?.requestDisallowInterceptTouchEvent(false)
                                    }
                                }
                                scaleDetector.onTouchEvent(event)
                                false
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    if (newProgress >= 100 && isLoading) {
                                        isLoading = false
                                    }
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(
                                    view: WebView?,
                                    url: String?,
                                    favicon: Bitmap?
                                ) {
                                    isLoading = true
                                    hasError = false
                                    canGoBack = view?.canGoBack() == true
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                    canGoBack = view?.canGoBack() == true
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        isLoading = false
                                        hasError = true
                                    }
                                }
                            }
                            loadUrl(url)
                            webViewRef = this
                        }
                    },
                    update = { webView ->
                        webViewRef = webView
                    },
                    onRelease = { webView ->
                        webView.stopLoading()
                        webView.destroy()
                        if (webViewRef === webView) {
                            webViewRef = null
                        }
                    }
                )

                if (isLoading && !hasError) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                    ) {
                        CustomLinearWavyProgressIndicator()
                    }
                }

                if (hasError) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorMessage(
                                title = "Unable to load Tibia Maps",
                                message = "Check your internet connection and try again.",
                                onRetry = {
                                    hasError = false
                                    isLoading = true
                                    webViewRef?.reload()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun dispatchMapWheelZoom(
    webView: WebView,
    zoomIn: Boolean,
    focusX: Float,
    focusY: Float
) {
    val width = webView.width.coerceAtLeast(1)
    val height = webView.height.coerceAtLeast(1)
    val normalizedX = (focusX / width).coerceIn(0f, 1f)
    val normalizedY = (focusY / height).coerceIn(0f, 1f)
    val deltaY = if (zoomIn) -100 else 100

    webView.evaluateJavascript(
        """
        (function() {
            var map = document.getElementById('map');
            if (!map) return;
            var x = $normalizedX * window.innerWidth;
            var y = $normalizedY * window.innerHeight;
            map.dispatchEvent(new WheelEvent('wheel', {
                deltaY: $deltaY,
                clientX: x,
                clientY: y,
                bubbles: true,
                cancelable: true
            }));
        })();
        """.trimIndent(),
        null
    )
}

@Preview(name = "Tibia Maps Screen (Dark)", showBackground = true)
@Composable
fun TibiaMapsScreenDarkPreview() {
    TibiaToolsTheme(darkTheme = true) {
        TibiaMapsScreen()
    }
}

@Preview(name = "Tibia Maps Screen (Light)", showBackground = true)
@Composable
fun TibiaMapsScreenLightPreview() {
    TibiaToolsTheme(darkTheme = false) {
        TibiaMapsScreen()
    }
}
