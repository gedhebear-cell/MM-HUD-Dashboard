package com.mm.hud

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity(), LocationListener {
    private lateinit var webView: WebView
    private lateinit var locationManager: LocationManager
    private lateinit var audioManager: AudioManager
    private var locationStarted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enterImmersiveMode()

        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()
        webView.addJavascriptInterface(HudBridge(), "AndroidHUD")
        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")

        checkLocationPermission()
    }

    private fun enterImmersiveMode() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
    }

    private fun checkLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                101
            )
        } else {
            startGps()
        }
    }

    private fun startGps() {
        if (locationStarted) return
        try {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                sendGpsStatus("Izin lokasi belum diberikan")
                return
            }
            if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                sendGpsStatus("GPS belum aktif")
                return
            }
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, this)
            locationStarted = true
            sendGpsStatus("Mencari sinyal GPS…")
            val last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            if (last != null) onLocationChanged(last)
        } catch (e: Exception) {
            sendGpsStatus("GPS tidak tersedia")
        }
    }

    override fun onLocationChanged(location: Location) {
        val speed = if (location.hasSpeed()) location.speed * 3.6f else 0f
        val accuracy = if (location.hasAccuracy()) location.accuracy.toInt() else -1
        val status = if (location.hasSpeed()) "GPS aktif · akurasi ±${accuracy} m" else "GPS aktif · menunggu data kecepatan"
        val js = "window.hudGpsUpdate && window.hudGpsUpdate(${speed}, ${JSONObject.quote(status)});"
        runOnUiThread { if (::webView.isInitialized) webView.evaluateJavascript(js, null) }
    }

    private fun sendGpsStatus(status: String) {
        val js = "window.hudGpsUpdate && window.hudGpsUpdate(null, ${JSONObject.quote(status)});"
        runOnUiThread { if (::webView.isInitialized) webView.evaluateJavascript(js, null) }
    }

    override fun onProviderEnabled(provider: String) { sendGpsStatus("GPS aktif · mencari sinyal…") }
    override fun onProviderDisabled(provider: String) { sendGpsStatus("GPS belum aktif") }
    @Deprecated("Deprecated by Android")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101) {
            if (grantResults.any { it == PackageManager.PERMISSION_GRANTED }) startGps()
            else sendGpsStatus("Izin lokasi ditolak")
        }
    }

    override fun onResume() {
        super.onResume()
        enterImmersiveMode()
        if (::webView.isInitialized) webView.postDelayed({
            if (::webView.isInitialized) {
                webView.evaluateJavascript("window.hudVolumeUpdate && window.hudVolumeUpdate(${getMusicVolume()});", null)
            }
        }, 700)
        if (!locationStarted) checkLocationPermission()
    }

    override fun onPause() {
        super.onPause()
        if (locationStarted) {
            try { locationManager.removeUpdates(this) } catch (_: Exception) {}
            locationStarted = false
        }
    }

    private fun getMusicVolume(): Int {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (current * 100f / max).toInt()
    }

    private inner class HudBridge {
        @JavascriptInterface
        fun getMusicVolume(): Int = getMusicVolume()

        @JavascriptInterface
        fun getLaunchableApps(): String {
            val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
            val list = packageManager.queryIntentActivities(intent, 0)
            val result = JSONArray()
            list.sortedBy { it.loadLabel(packageManager).toString().lowercase() }.forEach { info ->
                val item = JSONObject()
                item.put("label", info.loadLabel(packageManager).toString())
                item.put("packageName", info.activityInfo.packageName)
                result.put(item)
            }
            return result.toString()
        }

        @JavascriptInterface
        fun openApp(packageName: String): Boolean {
            return try {
                val launch = packageManager.getLaunchIntentForPackage(packageName) ?: return false
                runOnUiThread { startActivity(launch) }
                true
            } catch (_: Exception) { false }
        }

        @JavascriptInterface
        fun requestGpsPermission() {
            runOnUiThread { checkLocationPermission() }
        }
    }
}
