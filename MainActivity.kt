package com.kuvexocore.voiceassistant

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import java.util.*

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var ivProfile: ImageView
    private lateinit var tvStatus: TextView
    private lateinit var sharedPrefs: SharedPreferences
    private val PICK_IMAGE_REQUEST = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ivProfile = findViewById(R.id.ivProfile)
        tvStatus = findViewById(R.id.tvStatus)
        val btnSpeak = findViewById<CardView>(R.id.btnSpeak)

        // बैकग्राउंड सर्विस शुरू करें
        startService(Intent(this, VoiceService::class.java))

        tts = TextToSpeech(this, this)
        sharedPrefs = getSharedPreferences("KuvexoPrefs", MODE_PRIVATE)

        // सेव की गई प्रोफाइल फोटो लोड करें
        val savedImage = sharedPrefs.getString("profile_image", null)
        if (savedImage != null) ivProfile.setImageURI(Uri.parse(savedImage))

        // फोटो बदलने का क्लिक
        ivProfile.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }

        // माइक बटन का क्लिक
        btnSpeak.setOnClickListener { listen() }
    }

    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        startActivityForResult(intent, 0)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        // फोटो रिजल्ट
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            val uri = data?.data
            ivProfile.setImageURI(uri)
            sharedPrefs.edit().putString("profile_image", uri.toString()).apply()
        }
        // आवाज़ रिजल्ट
        else if (requestCode == 0 && resultCode == RESULT_OK) {
            val command = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)?.toLowerCase() ?: ""
            tvStatus.text = command
            processCommand(command)
        }
    }

    private fun processCommand(cmd: String) {
        when {
            cmd.contains("whatsapp") -> {
                speakOut("व्हाट्सएप खोल रही हूँ")
                val it = packageManager.getLaunchIntentForPackage("com.whatsapp")
                it?.let { startActivity(it) }
            }
            cmd.contains("instagram") -> {
                speakOut("इंस्टाग्राम ओपन कर रही हूँ")
                val it = packageManager.getLaunchIntentForPackage("com.instagram.android")
                it?.let { startActivity(it) }
            }
            else -> speakOut("कमांड समझ नहीं आई")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts.language = Locale("hi", "IN")
    }

    private fun speakOut(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
    }
}
