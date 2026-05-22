package com.hlt.videomaker

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.hlt.videomaker.aiart.AiArtActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        // Handle window insets for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Set click listener for the AI Art button (CardView)
        val cardAiArt = findViewById<CardView>(R.id.card_ai_art)
        cardAiArt.setOnClickListener {
            // Trigger AI Art flow - launching AiArtActivity just like in the original app!
            Toast.makeText(this, "Launching AI Art...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AiArtActivity::class.java)
            startActivity(intent)
        }

        // Placeholders for other tools to showcase home behavior
        findViewById<CardView>(R.id.card_enhance).setOnClickListener {
            Toast.makeText(this, "Enhance feature coming soon!", Toast.LENGTH_SHORT).show()
        }

        findViewById<CardView>(R.id.card_caption).setOnClickListener {
            Toast.makeText(this, "Captions feature coming soon!", Toast.LENGTH_SHORT).show()
        }
    }
}