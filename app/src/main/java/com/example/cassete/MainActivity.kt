package com.example.cassete

import android.app.Activity
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.DocumentsContract
import android.view.View
import android.view.WindowManager
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import android.view.animation.RotateAnimation
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale
import kotlin.concurrent.thread

/**
 * Actividad principal que simula un reproductor de casetes Sony de los 90.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var reelLeft: ImageView    
    private lateinit var reelRight: ImageView   
    private lateinit var tapeStockLeft: View
    private lateinit var tapeStockRight: View
    private lateinit var btnPlay: Button        
    private lateinit var btnStop: Button        
    private lateinit var btnPrev: Button        
    private lateinit var btnNext: Button        
    private lateinit var btnEject: Button       
    private lateinit var tvTrackTitle: TextView  
    private lateinit var tvDigitalDisplay: TextView 
    private lateinit var tvTimer: TextView
    private lateinit var vuMeterLayout: LinearLayout
    private lateinit var seekBar: SeekBar
    
    private lateinit var displayPanel: View
    private lateinit var controlsContainer: View
    private lateinit var tvFooter: View

    private var mediaPlayer: MediaPlayer? = null       
    private var audioTrackHiss: AudioTrack? = null     
    private var isHissing = false                      
    private var currentAnimation: RotateAnimation? = null 
    
    private val playlist = mutableListOf<Uri>()        
    private var currentTrackIndex = -1                 

    private val handler = Handler(Looper.getMainLooper())
    private val updateTask = object : Runnable {
        override fun run() {
            updateTimer()
            updateVUMeter()
            updateSeekBar()
            updateTapeStock()
            handler.postDelayed(this, 100)
        }
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                showOnlyCassette(true)
            } else if (intent?.action == Intent.ACTION_USER_PRESENT) {
                showOnlyCassette(false)
            }
        }
    }

    private val selectFolderLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let { treeUri ->
            contentResolver.takePersistableUriPermission(treeUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            getSharedPreferences("CassettePrefs", Context.MODE_PRIVATE).edit().putString("last_folder_uri", treeUri.toString()).apply()
            loadFolder(treeUri) 
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configuración para mostrar sobre la pantalla de bloqueo
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }

        setContentView(R.layout.activity_main)

        // Inicializar vistas
        reelLeft = findViewById(R.id.reel_left)
        reelRight = findViewById(R.id.reel_right)
        tapeStockLeft = findViewById(R.id.tape_stock_left)
        tapeStockRight = findViewById(R.id.tape_stock_right)
        btnPlay = findViewById(R.id.btn_play)
        btnStop = findViewById(R.id.btn_stop)
        btnPrev = findViewById(R.id.btn_rew) 
        btnNext = findViewById(R.id.btn_ff)  
        btnEject = findViewById(R.id.btn_eject)
        tvTrackTitle = findViewById(R.id.tv_track_title)
        tvDigitalDisplay = findViewById(R.id.tv_digital_display)
        tvTimer = findViewById(R.id.tv_timer)
        vuMeterLayout = findViewById(R.id.vu_meter)
        seekBar = findViewById(R.id.seek_bar)
        displayPanel = findViewById(R.id.display_panel)
        controlsContainer = findViewById(R.id.controls_container)
        tvFooter = findViewById(R.id.tv_footer)

        tvDigitalDisplay.isSelected = true

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer?.seekTo(progress)
                    updateTapeStock()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        btnEject.setOnClickListener { selectFolderLauncher.launch(null) }

        val lastUriString = getSharedPreferences("CassettePrefs", Context.MODE_PRIVATE).getString("last_folder_uri", null)
        lastUriString?.let { loadFolder(Uri.parse(it)) }

        btnPlay.setOnClickListener {
            if (mediaPlayer == null && playlist.isNotEmpty()) {
                playTrack(0)
            } else {
                mediaPlayer?.let { mp ->
                    if (!mp.isPlaying) {
                        mp.start() 
                        startHiss() 
                        startCassetteAnimation(3000, false) 
                        updateDisplayText(true)
                        handler.post(updateTask)
                    }
                } ?: run {
                    Toast.makeText(this, "Pulsa ⏏ para cargar música", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnStop.setOnClickListener {
            mediaPlayer?.let { mp -> if (mp.isPlaying) mp.pause() } 
            stopHiss() 
            stopCassetteAnimation() 
            updateDisplayText(false)
            handler.removeCallbacks(updateTask)
            resetVUMeter()
        }

        btnPrev.setOnClickListener { if (playlist.isNotEmpty()) playTrack((currentTrackIndex - 1 + playlist.size) % playlist.size) }
        btnNext.setOnClickListener { if (playlist.isNotEmpty()) playTrack((currentTrackIndex + 1) % playlist.size) }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(screenReceiver, filter)
    }

    private fun showOnlyCassette(locked: Boolean) {
        val visibility = if (locked) View.GONE else View.VISIBLE
        displayPanel.visibility = visibility
        controlsContainer.visibility = visibility
        tvFooter.visibility = visibility

        // Forzar orientación horizontal al bloquear
        requestedOrientation = if (locked) {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    private fun updateTapeStock() {
        mediaPlayer?.let { mp ->
            if (mp.duration > 0) {
                val progress = mp.currentPosition.toFloat() / mp.duration.toFloat()
                val minSize = 60f
                val maxSize = 110f
                val range = maxSize - minSize
                
                val leftSize = maxSize - (progress * range)
                val rightSize = minSize + (progress * range)
                
                val density = resources.displayMetrics.density
                tapeStockLeft.layoutParams.width = (leftSize * density).toInt()
                tapeStockLeft.layoutParams.height = (leftSize * density).toInt()
                tapeStockLeft.requestLayout()
                
                tapeStockRight.layoutParams.width = (rightSize * density).toInt()
                tapeStockRight.layoutParams.height = (rightSize * density).toInt()
                tapeStockRight.requestLayout()
            }
        }
    }

    private fun updateTimer() {
        mediaPlayer?.let { mp ->
            val totalSeconds = mp.currentPosition / 1000
            tvTimer.text = String.format(Locale.getDefault(), "%02d:%02d", totalSeconds / 60, totalSeconds % 60)
        }
    }

    private fun updateSeekBar() { mediaPlayer?.let { seekBar.progress = it.currentPosition } }

    private fun updateVUMeter() {
        if (mediaPlayer?.isPlaying == true) {
            val level = (Math.random() * 20).toInt()
            for (i in 0 until vuMeterLayout.childCount) {
                vuMeterLayout.getChildAt(i).alpha = if (i <= level) 1.0f else 0.2f
            }
        }
    }

    private fun resetVUMeter() {
        for (i in 0 until vuMeterLayout.childCount) vuMeterLayout.getChildAt(i).alpha = 0.2f
    }

    private fun updateDisplayText(playing: Boolean) {
        if (playlist.isEmpty()) {
            tvDigitalDisplay.text = "NO TAPE"
            return
        }
        val fileName = playlist[currentTrackIndex].path?.split("/")?.last()?.split(":")?.last() ?: "TRACK ${currentTrackIndex + 1}"
        tvDigitalDisplay.text = if (playing) "PLAYING: ${fileName.uppercase()}" else "PAUSED: ${fileName.uppercase()}"
    }

    private fun loadFolder(treeUri: Uri) {
        try {
            playlist.clear()
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri))
            val cursor = contentResolver.query(childrenUri, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_MIME_TYPE, DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
            cursor?.use {
                val idCol = it.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val mimeCol = it.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                while (it.moveToNext()) {
                    val mime = it.getString(mimeCol)
                    if (mime != null && (mime.startsWith("audio/") || mime == "application/ogg")) {
                        playlist.add(DocumentsContract.buildDocumentUriUsingTree(treeUri, it.getString(idCol)))
                    }
                }
            }
            if (playlist.isNotEmpty()) {
                currentTrackIndex = 0
                loadAudio(playlist[currentTrackIndex])
                tvDigitalDisplay.text = "READY: ${playlist.size} TRACKS"
            }
        } catch (e: Exception) { tvDigitalDisplay.text = "PERMISSION ERROR" }
    }

    private fun playTrack(index: Int) {
        if (index in playlist.indices) {
            currentTrackIndex = index
            loadAudio(playlist[index])
            mediaPlayer?.start()
            startHiss()
            startCassetteAnimation(3000, false)
            updateDisplayText(true)
            handler.post(updateTask)
        }
    }

    private fun playNext() {
        if (currentTrackIndex < playlist.size - 1) playTrack(currentTrackIndex + 1)
        else { stopHiss(); stopCassetteAnimation(); tvDigitalDisplay.text = "END OF TAPE"; handler.removeCallbacks(updateTask); resetVUMeter() }
    }

    private fun loadAudio(uri: Uri) {
        mediaPlayer?.release() 
        try {
            mediaPlayer = MediaPlayer().apply {
                setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
                setAudioAttributes(AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).setUsage(AudioAttributes.USAGE_MEDIA).build())
                setDataSource(applicationContext, uri)
                prepare()
                setOnCompletionListener { playNext() }
            }
            tvTrackTitle.text = (uri.path?.split("/")?.last()?.split(":")?.last() ?: "TRACK").uppercase()
            seekBar.max = mediaPlayer?.duration ?: 0
            seekBar.progress = 0
            updateTapeStock()
        } catch (e: Exception) { Toast.makeText(this, "Error al cargar pista", Toast.LENGTH_SHORT).show() }
    }

    private fun startHiss() {
        if (isHissing) return
        isHissing = true
        val minBufferSize = AudioTrack.getMinBufferSize(44100, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        audioTrackHiss = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(44100).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setBufferSizeInBytes(minBufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM).build()
        audioTrackHiss?.setVolume(0.05f)
        audioTrackHiss?.play()
        thread {
            val buffer = ShortArray(minBufferSize)
            while (isHissing) {
                for (i in buffer.indices) buffer[i] = (Math.random() * 2000 - 1000).toInt().toShort()
                audioTrackHiss?.write(buffer, 0, buffer.size)
            }
        }
    }

    private fun stopHiss() { isHissing = false; audioTrackHiss?.stop(); audioTrackHiss?.release(); audioTrackHiss = null }

    private fun startCassetteAnimation(durationMs: Long, reverse: Boolean) {
        stopCassetteAnimation() 
        val fromDegrees = if (reverse) 360f else 0f
        val toDegrees = if (reverse) 0f else 360f
        currentAnimation = RotateAnimation(fromDegrees, toDegrees, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f).apply {
            duration = durationMs; repeatCount = Animation.INFINITE; interpolator = LinearInterpolator() 
        }
        reelLeft.startAnimation(currentAnimation); reelRight.startAnimation(currentAnimation)
    }

    private fun stopCassetteAnimation() { reelLeft.clearAnimation(); reelRight.clearAnimation(); currentAnimation = null }

    override fun onDestroy() {
        super.onDestroy()
        try { unregisterReceiver(screenReceiver) } catch (e: Exception) {}
        mediaPlayer?.release(); stopHiss(); handler.removeCallbacks(updateTask)
    }
}