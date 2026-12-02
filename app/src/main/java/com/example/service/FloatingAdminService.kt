package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.*
import androidx.savedstate.*
import com.example.MainActivity
import com.example.R
import com.example.data.AdminRepository
import com.example.ui.floating.FloatingAdminPanel
import com.example.ui.theme.JKAdminTheme

class FloatingWindowContainer(context: Context) : FrameLayout(context), LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

    init {
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        setViewTreeLifecycleOwner(this)
        setViewTreeViewModelStoreOwner(this)
        setViewTreeSavedStateRegistryOwner(this)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }
}

class FloatingAdminService : Service() {

    private lateinit var windowManager: WindowManager
    private var floatingContainer: FloatingWindowContainer? = null
    private lateinit var params: WindowManager.LayoutParams

    override fun onCreate() {
        super.onCreate()
        startForeground(1001, createNotification())
        initFloatingWindow()
    }

    private fun createNotification(): Notification {
        val channelId = "jk_admin_floating_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "JK Admin Floating Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Active while JK Signal Admin floating overlay is running."
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }

        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        return builder
            .setContentTitle("JK Signal Admin Active")
            .setContentText("Tap to open admin control panel or close service.")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun initFloatingWindow() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val LAYOUT_TYPE = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            LAYOUT_TYPE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 200
        }

        val container = FloatingWindowContainer(this)

        val composeView = ComposeView(this).apply {
            setContent {
                JKAdminTheme {
                    val repository = AdminRepository(context)
                    var isExpanded by remember { mutableStateOf(false) }

                    FloatingAdminPanel(
                        repository = repository,
                        isExpanded = isExpanded,
                        onToggleExpand = { expanded ->
                            isExpanded = expanded
                            // Update focusable flag when expanded so user can type in text fields
                            params.flags = if (expanded) {
                                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
                            } else {
                                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            }
                            try {
                                windowManager.updateViewLayout(container, params)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        onCloseService = {
                            stopSelf()
                        },
                        onDrag = { dx, dy ->
                            params.x += dx
                            params.y += dy
                            try {
                                windowManager.updateViewLayout(container, params)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    )
                }
            }
        }

        container.addView(composeView)

        floatingContainer = container
        try {
            windowManager.addView(floatingContainer, params)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        if (floatingContainer != null) {
            try {
                windowManager.removeView(floatingContainer)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            floatingContainer = null
        }
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, FloatingAdminService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, FloatingAdminService::class.java)
            context.stopService(intent)
        }
    }
}
