package com.attendance.qr.ui.screens

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FaceVerificationWebViewScreen(
    rollNo: String,
    apiBaseUrl: String,
    mode: String,
    modifier: Modifier = Modifier,
    onFaceCaptured: (List<Double>, String) -> Unit,
) {
    AndroidView(factory = { context ->
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
            .build()

        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            
            addJavascriptInterface(object {
                @JavascriptInterface
                fun onFaceVerified(descriptorJson: String, photo: String) {
                    val type = object : TypeToken<List<Double>>() {}.type
                    val descriptor: List<Double> = Gson().fromJson(descriptorJson, type)
                    onFaceCaptured(descriptor, photo)
                }

                @JavascriptInterface
                fun getRollNo(): String = rollNo

                @JavascriptInterface
                fun getApiBaseUrl(): String = apiBaseUrl

                @JavascriptInterface
                fun getMode(): String = mode
            }, "AndroidInterface")

            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest
                ): WebResourceResponse? {
                    return assetLoader.shouldInterceptRequest(request.url)
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onPermissionRequest(request: PermissionRequest?) {
                    request?.grant(request.resources)
                }
            }
            
            loadUrl("https://appassets.androidplatform.net/assets/www/verify.html")
        }
    }, modifier = modifier)
}
