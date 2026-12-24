package com.touchpilot.calendaragent

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// Minimal data classes matching JSON (simplified for App)
data class AppEvent(
    val title: String,
    val start: String,
    val end: String,
    val description: String?,
    val location: String?,
    val all_day: Boolean,
    val reminders: List<AppReminder>?,
    val recurrence: String?
)

data class AppReminder(val method: String, val minutes: Int)

data class ParserResponse(
    val events: List<AppEvent>,
    val need_user_confirm: Boolean,
    val assumptions: List<String>,
    val confidence: Float
)

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnImport: Button
    private lateinit var btnCreate: Button
    private lateinit var btnRollback: Button
    
    private var pendingEvents: List<AppEvent> = emptyList()
    private val repo by lazy { CalendarRepository(contentResolver) }
    private var lastRunIds: List<Long> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tv_status)
        btnImport = findViewById(R.id.btn_import)
        btnCreate = findViewById(R.id.btn_create)
        btnRollback = findViewById(R.id.btn_rollback)

        checkPermissions()

        btnImport.setOnClickListener { importFromClipboard() }
        btnCreate.setOnClickListener { createEvents() }
        btnRollback.setOnClickListener { rollback() }
        
        btnCreate.isEnabled = false
        btnRollback.isEnabled = false
    }

    private fun checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR), 100)
        }
    }

    private fun importFromClipboard() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboard.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val text = clip.getItemAt(0).text.toString()
            parseJson(text)
        } else {
            Toast.makeText(this, "Clipboard empty", Toast.LENGTH_SHORT).show()
        }
    }

    private fun parseJson(json: String) {
        try {
            val type = object : TypeToken<ParserResponse>() {}.type
            val response: ParserResponse = Gson().fromJson(json, type)
            
            pendingEvents = response.events
            
            val sb = StringBuilder()
            sb.append("Found ${pendingEvents.size} events.\n")
            sb.append("Confidence: ${response.confidence}\n")
            sb.append("Confirm Needed: ${response.need_user_confirm}\n\n")
            
            pendingEvents.forEach { event ->
                sb.append("• ${event.title}\n  ${event.start} -> ${event.end}\n")
                if (event.recurrence != null) sb.append("  Repeat: ${event.recurrence}\n")
            }
            
            tvStatus.text = sb.toString()
            btnCreate.isEnabled = true
            
            if (response.need_user_confirm) {
                Toast.makeText(this, "Review required!", Toast.LENGTH_LONG).show()
            } else {
                // Auto-create if policy allows (optional auto-click)
                // For MVP, we'll just enable the button and maybe auto-click if user preferred
                // implementation: just toast "Ready to create"
            }

        } catch (e: Exception) {
            tvStatus.text = "Error parsing JSON:\n${e.message}"
            e.printStackTrace()
        }
    }

    private fun createEvents() {
        if (pendingEvents.isEmpty()) return
        
        CoroutineScope(Dispatchers.Main).launch {
            val results = withContext(Dispatchers.IO) {
                repo.insertEvents(pendingEvents)
            }
            lastRunIds = results
            btnRollback.isEnabled = true
            btnCreate.isEnabled = false
            tvStatus.append("\n\nCreated ${results.size} events. IDs: $results")
            Toast.makeText(this@MainActivity, "Events Created", Toast.LENGTH_SHORT).show()
        }
    }

    private fun rollback() {
        if (lastRunIds.isEmpty()) return
        
        CoroutineScope(Dispatchers.Main).launch {
            val count = withContext(Dispatchers.IO) {
                repo.deleteEvents(lastRunIds)
            }
            tvStatus.append("\n\nRolled back $count events.")
            lastRunIds = emptyList()
            btnRollback.isEnabled = false
        }
    }
}
