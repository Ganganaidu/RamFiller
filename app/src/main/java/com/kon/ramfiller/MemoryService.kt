package com.kon.ramfiller

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.graphics.createBitmap

class MemoryService : Service() {

    private val binder = LocalBinder()
    private val memoryBlocks = mutableListOf<android.graphics.Bitmap>()
    
    // Total bytes allocated by us
    var allocatedBytes: Long = 0
        private set

    companion object {
        const val CHANNEL_ID = "RamFillerChannel"
        private var randomBuffer: java.nio.IntBuffer? = null
    }

    inner class LocalBinder : Binder() {
        fun getService(): MemoryService = this@MemoryService
    }

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(1, createNotification())
        Log.d("RamFiller", "MemoryService Created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Ensure we stay in foreground
        startForeground(1, createNotification())
        return START_NOT_STICKY
    }
    
    fun allocate(megabytes: Int): Boolean {
        return try {
            val bytesToAllocate = megabytes * 1024 * 1024
            // Allocate in chunks if needed, but here we do single block for simplicity of the request
            // or maybe smaller chunks to fit in heap fragmenetation?
            // Let's stick to 1MB chunks to be safer against fragmentation loop
            val chunks = megabytes // since we want MBs
            if (randomBuffer == null) {
                val intArray = IntArray(512 * 512)
                java.util.Random().ints(512 * 512.toLong()).forEach {
                     // Fills slowly, let's just do a quick fill
                }
                // Faster random fill
                val random = java.util.Random()
                for (k in 0 until intArray.size) {
                    intArray[k] = random.nextInt()
                }
                randomBuffer = java.nio.IntBuffer.wrap(intArray)
            }

            for (i in 0 until chunks) {
                // 512 * 512 * 4 bytes (ARGB_8888) = 1,048,576 bytes = 1MB
                val bitmap = createBitmap(512, 512)
                randomBuffer?.rewind()
                bitmap.copyPixelsFromBuffer(randomBuffer!!)
                memoryBlocks.add(bitmap)
            }
            allocatedBytes += bytesToAllocate
            updateNotification()
            true
        } catch (e: OutOfMemoryError) {
            Log.e("RamFiller", "OOM reached!", e)
            false
        }
    }

    fun clear() {
        memoryBlocks.forEach { it.recycle() }
        memoryBlocks.clear()
        allocatedBytes = 0
        System.gc()
        updateNotification()
    }

    private fun createNotificationChannel() {
        val serviceChannel = NotificationChannel(
            CHANNEL_ID,
            "Memory Filler Service",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(serviceChannel)
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("RamFiller Active")
            .setContentText("Allocated: ${allocatedBytes / (1024 * 1024)} MB")
            .setSmallIcon(android.R.drawable.ic_menu_upload)
            .setOngoing(true)
            .build()
    }
    
    private fun updateNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1, createNotification())
    }

}
