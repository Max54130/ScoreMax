package com.scoremax.app

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.MediaStore
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.webkit.WebViewAssetLoader
import java.io.File

class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView
    private var lastInsetsCssJs: String = ""

    // Callback pour le file picker (utilisé par <input type="file"> dans la WebView)
    private var filePathCallback: ValueCallback<Array<Uri>>? = null

    private lateinit var filePickerLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        // Splash Screen natif (doit être appelé avant super.onCreate)
        installSplashScreen()
        
        // Active le mode Edge-to-Edge moderne (remplace window.statusBarColor déprécié)
        enableEdgeToEdge()

        super.onCreate(savedInstanceState)

        // ActivityResultLauncher doit être enregistré avant onResume
        filePickerLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val cb = filePathCallback
            filePathCallback = null
            if (cb == null) return@registerForActivityResult
            val uris: Array<Uri>? = WebChromeClient.FileChooserParams.parseResult(
                result.resultCode, result.data
            )
            cb.onReceiveValue(uris)
        }

        // Configuration des icônes de la barre de statut (clair sur fond sombre)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        webView = WebView(this).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = false
                allowContentAccess = false
                cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                textZoom = 100
                // Optimisations WebView
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    safeBrowsingEnabled = true
                }
            }
            // Bridge JS -> natif : quitter l'app
            addJavascriptInterface(object {
                @android.webkit.JavascriptInterface
                fun quit() {
                    runOnUiThread { finish() }
                }
            }, "AndroidQuit")

            // Bridge JS -> natif : sauvegarde fichiers et utilitaires
            addJavascriptInterface(AndroidIO(), "AndroidIO")

            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView,
                    request: WebResourceRequest
                ): WebResourceResponse? = assetLoader.shouldInterceptRequest(request.url)

                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {
                    val host = request.url.host
                    return host != "appassets.androidplatform.net"
                }

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    if (lastInsetsCssJs.isNotEmpty()) {
                        view.evaluateJavascript(lastInsetsCssJs, null)
                    }
                    view.post {
                        ViewCompat.requestApplyInsets(view)
                    }
                }
            }

            // WebChromeClient : nécessaire pour que <input type="file"> ouvre un sélecteur natif
            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>,
                    fileChooserParams: FileChooserParams
                ): Boolean {
                    // Annuler tout callback en attente
                    this@MainActivity.filePathCallback?.onReceiveValue(null)
                    this@MainActivity.filePathCallback = filePathCallback

                    return try {
                        val intent = fileChooserParams.createIntent()
                        filePickerLauncher.launch(intent)
                        true
                    } catch (e: Exception) {
                        this@MainActivity.filePathCallback = null
                        false
                    }
                }

                // Debug : rediriger console.log vers Logcat
                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                    consoleMessage?.let {
                        Log.d("ScoreMax-JS", "[${it.messageLevel()}] ${it.message()} -- From line ${it.lineNumber()} of ${it.sourceId()}")
                    }
                    return true
                }
            }
        }
        setContentView(webView)

        // Gestion moderne du bouton Back
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                webView.evaluateJavascript("typeof handleBackPress === 'function' ? handleBackPress() : false") { result ->
                    if (result != "true") {
                        isEnabled = false // Désactive temporairement ce callback
                        onBackPressedDispatcher.onBackPressed() // Rappelle le back système
                        isEnabled = true // Réactive pour la prochaine fois
                    }
                }
            }
        })

        // Pousser les insets système (status bar, nav bar) au WebView via CSS variables
        ViewCompat.setOnApplyWindowInsetsListener(webView) { _, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val density = resources.displayMetrics.density
            val topDp = (sysBars.top / density).toInt()
            val bottomDp = (sysBars.bottom / density).toInt()
            val leftDp = (sysBars.left / density).toInt()
            val rightDp = (sysBars.right / density).toInt()

            val js = """
                (function() {
                    document.documentElement.style.setProperty('--safe-top', '${topDp}px');
                    document.documentElement.style.setProperty('--safe-bottom', '${bottomDp}px');
                    document.documentElement.style.setProperty('--safe-left', '${leftDp}px');
                    document.documentElement.style.setProperty('--safe-right', '${rightDp}px');
                })();
            """.trimIndent()
            lastInsetsCssJs = js
            webView.evaluateJavascript(js, null)
            insets
        }

        webView.loadUrl("https://appassets.androidplatform.net/assets/index.html")
    }

    /**
     * Bridge JS -> Natif pour sauvegarder des fichiers et fonctions système.
     */
    inner class AndroidIO {
        @android.webkit.JavascriptInterface
        fun saveTextFile(content: String, filename: String, mimeType: String): String {
            return try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, filename)
                        put(MediaStore.Downloads.MIME_TYPE,
                            if (mimeType.isNotEmpty()) mimeType else "application/octet-stream")
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    }
                    val uri = contentResolver.insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI, values
                    ) ?: return "ERR:URI null"
                    contentResolver.openOutputStream(uri)?.use { os ->
                        os.write(content.toByteArray(Charsets.UTF_8))
                    } ?: return "ERR:OutputStream null"
                    "OK:Downloads/$filename"
                } else {
                    val dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                        ?: return "ERR:Dir null"
                    if (!dir.exists()) dir.mkdirs()
                    val file = File(dir, filename)
                    file.writeText(content, Charsets.UTF_8)
                    "OK:${file.absolutePath}"
                }
            } catch (e: Exception) {
                "ERR:${e.message ?: "Unknown"}"
            }
        }

        @android.webkit.JavascriptInterface
        fun saveImageBase64(base64: String, filename: String): String {
            return try {
                val pure = if (base64.contains(",")) base64.substringAfter(",") else base64
                val bytes = android.util.Base64.decode(pure, android.util.Base64.DEFAULT)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            Environment.DIRECTORY_PICTURES + "/Score Max"
                        )
                    }
                    val uri = contentResolver.insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
                    ) ?: return "ERR:URI null"
                    contentResolver.openOutputStream(uri)?.use { os ->
                        os.write(bytes)
                    } ?: return "ERR:OutputStream null"
                    "OK:Pictures/Score Max/$filename"
                } else {
                    val dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                        ?: return "ERR:Dir null"
                    if (!dir.exists()) dir.mkdirs()
                    val file = File(dir, filename)
                    file.writeBytes(bytes)
                    "OK:${file.absolutePath}"
                }
            } catch (e: Exception) {
                "ERR:${e.message ?: "Unknown"}"
            }
        }

        /**
         * Déclenche une vibration haptique.
         */
        @android.webkit.JavascriptInterface
        fun vibrate(milliseconds: Long) {
            try {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vibratorManager = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
                    vibratorManager.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    getSystemService(VIBRATOR_SERVICE) as Vibrator
                }

                if (vibrator.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(milliseconds)
                    }
                }
            } catch (e: Exception) {
                Log.e("ScoreMax", "Vibration error: ${e.message}")
            }
        }

        /**
         * Retourne si le système est en mode sombre.
         */
        @android.webkit.JavascriptInterface
        fun isSystemDarkMode(): Boolean {
            val mode = resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
            return mode == android.content.res.Configuration.UI_MODE_NIGHT_YES
        }
    }
}
