package com.example.engwordmobileapp.ui.wordbook

import android.app.AlertDialog
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.engwordmobileapp.R
import com.example.engwordmobileapp.model.WeekManifest
import com.example.engwordmobileapp.model.WordItem
import com.example.engwordmobileapp.ui.main.MainActivity
import com.example.engwordmobileapp.util.ImageUtils
import com.google.gson.Gson
import java.io.File

class WordbookActivity : AppCompatActivity() {
    private val gson = Gson()

    private lateinit var mainMenuButton: Button
    private lateinit var imageView: ImageView
    private lateinit var textContainer: View
    private lateinit var wordText: TextView
    private lateinit var posText: TextView
    private lateinit var meaningText: TextView
    private lateinit var exampleText: TextView
    private lateinit var prevButton: Button
    private lateinit var nextButton: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var finishContainer: View
    private lateinit var retryButton: Button
    private lateinit var finishMainButton: Button

    private lateinit var manifest: WeekManifest
    private lateinit var weekDir: File
    private var shuffledItems: List<WordItem> = emptyList()
    private var currentIndex = 0
    private var textMode = false
    private var currentBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wordbook)

        bindViews()
        setupStaticListeners()

        val weekDirPath = intent.getStringExtra(MainActivity.EXTRA_WEEK_DIR)
        if (weekDirPath.isNullOrBlank()) {
            showFatalError("주차 디렉터리가 전달되지 않았습니다.")
            return
        }

        weekDir = File(weekDirPath)
        val manifestFile = File(weekDir, "manifest.json")
        if (!manifestFile.exists()) {
            showFatalError("manifest.json 파일이 없습니다.")
            return
        }

        manifest = manifestFile.bufferedReader().use { gson.fromJson(it, WeekManifest::class.java) }
        startSession()
    }

    private fun bindViews() {
        mainMenuButton = findViewById(R.id.mainMenuButton)
        imageView = findViewById(R.id.wordImageView)
        textContainer = findViewById(R.id.wordTextContainer)
        wordText = findViewById(R.id.wordText)
        posText = findViewById(R.id.posText)
        meaningText = findViewById(R.id.meaningText)
        exampleText = findViewById(R.id.exampleText)
        prevButton = findViewById(R.id.prevButton)
        nextButton = findViewById(R.id.nextButton)
        progressBar = findViewById(R.id.wordbookProgress)
        finishContainer = findViewById(R.id.finishContainer)
        retryButton = findViewById(R.id.retryButton)
        finishMainButton = findViewById(R.id.finishMainButton)
    }

    private fun setupStaticListeners() {
        mainMenuButton.setOnClickListener { finish() }
        prevButton.setOnClickListener {
            if (currentIndex > 0) {
                currentIndex--
                textMode = false
                renderCard()
            }
        }
        nextButton.setOnClickListener {
            if (currentIndex < shuffledItems.lastIndex) {
                currentIndex++
                textMode = false
                renderCard()
            } else {
                showFinishScreen()
            }
        }
        imageView.setOnClickListener {
            textMode = !textMode
            updateCardModeOnly()
        }
        textContainer.setOnClickListener {
            textMode = !textMode
            updateCardModeOnly()
        }
        retryButton.setOnClickListener { startSession() }
        finishMainButton.setOnClickListener { finish() }
    }

    private fun startSession() {
        if (manifest.items.isEmpty()) {
            showFatalError("학습할 단어가 없습니다.")
            return
        }
        shuffledItems = manifest.items.shuffled()
        currentIndex = 0
        textMode = false
        finishContainer.visibility = View.GONE
        findViewById<View>(R.id.studyContainer).visibility = View.VISIBLE
        progressBar.max = shuffledItems.size
        renderCard()
    }

    private fun renderCard() {
        val item = shuffledItems[currentIndex]
        wordText.text = item.word
        posText.text = item.pos
        meaningText.text = item.meaning
        exampleText.text = item.example

        currentBitmap?.recycle()
        currentBitmap = null
        val imageFile = File(weekDir, item.image)
        val bitmap = ImageUtils.loadBitmap(imageFile)
        if (bitmap != null) {
            currentBitmap = ImageUtils.cropTop75Percent(bitmap)
            imageView.setImageBitmap(currentBitmap)
        } else {
            imageView.setImageResource(R.drawable.ic_broken_image)
        }

        progressBar.progress = currentIndex + 1
        prevButton.isEnabled = currentIndex > 0
        nextButton.isEnabled = true

        updateCardModeOnly()
    }

    private fun updateCardModeOnly() {
        imageView.visibility = if (textMode) View.GONE else View.VISIBLE
        textContainer.visibility = if (textMode) View.VISIBLE else View.GONE
    }

    private fun showFinishScreen() {
        findViewById<View>(R.id.studyContainer).visibility = View.GONE
        finishContainer.visibility = View.VISIBLE
    }

    private fun showFatalError(message: String) {
        AlertDialog.Builder(this)
            .setTitle("오류")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("메인으로") { _, _ -> finish() }
            .show()
    }

    override fun onDestroy() {
        currentBitmap?.recycle()
        super.onDestroy()
    }
}
