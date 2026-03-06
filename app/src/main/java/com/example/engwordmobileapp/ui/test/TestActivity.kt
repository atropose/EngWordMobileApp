package com.example.engwordmobileapp.ui.test

import android.app.AlertDialog
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.engwordmobileapp.R
import com.example.engwordmobileapp.model.WeekManifest
import com.example.engwordmobileapp.model.WordItem
import com.example.engwordmobileapp.ui.main.MainActivity
import com.example.engwordmobileapp.util.ImageUtils
import com.google.gson.Gson
import java.io.File
import java.text.Collator
import java.util.Locale

class TestActivity : AppCompatActivity() {
    private data class AnswerLog(
        val item: WordItem,
        val typedSpelling: String,
        val selectedMeaning: String,
        val spellingCorrect: Boolean,
        val meaningCorrect: Boolean
    )

    private val gson = Gson()

    private lateinit var imageView: ImageView
    private lateinit var hintText: TextView
    private lateinit var spellingInput: EditText
    private lateinit var meaningSpinner: Spinner
    private lateinit var checkButton: Button
    private lateinit var resultText: TextView
    private lateinit var nextButton: Button
    private lateinit var testContainer: View
    private lateinit var summaryContainer: View
    private lateinit var summaryText: TextView
    private lateinit var incorrectListText: TextView
    private lateinit var retryButton: Button
    private lateinit var mainMenuButton: Button

    private lateinit var manifest: WeekManifest
    private lateinit var weekDir: File
    private lateinit var questions: List<WordItem>
    private var questionIndex = 0
    private var checkedCurrent = false
    private var currentBitmap: Bitmap? = null
    private val answers = mutableListOf<AnswerLog>()
    private var spellingScore = 0
    private var meaningScore = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_test)

        bindViews()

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

        setupListeners()
        startSession()
    }

    private fun bindViews() {
        imageView = findViewById(R.id.testImageView)
        hintText = findViewById(R.id.hintText)
        spellingInput = findViewById(R.id.spellingInput)
        meaningSpinner = findViewById(R.id.meaningSpinner)
        checkButton = findViewById(R.id.checkButton)
        resultText = findViewById(R.id.resultText)
        nextButton = findViewById(R.id.nextButton)
        testContainer = findViewById(R.id.testContainer)
        summaryContainer = findViewById(R.id.summaryContainer)
        summaryText = findViewById(R.id.summaryText)
        incorrectListText = findViewById(R.id.incorrectListText)
        retryButton = findViewById(R.id.retryTestButton)
        mainMenuButton = findViewById(R.id.mainMenuButton)
    }

    private fun setupListeners() {
        checkButton.setOnClickListener { checkAnswer() }
        nextButton.setOnClickListener {
            if (questionIndex < questions.lastIndex) {
                questionIndex++
                renderQuestion()
            } else {
                showSummary()
            }
        }
        retryButton.setOnClickListener { startSession() }
        mainMenuButton.setOnClickListener { finish() }
    }

    private fun startSession() {
        if (manifest.items.isEmpty()) {
            showFatalError("테스트할 단어가 없습니다.")
            return
        }
        questions = manifest.items.shuffled()
        questionIndex = 0
        checkedCurrent = false
        answers.clear()
        spellingScore = 0
        meaningScore = 0
        summaryContainer.visibility = View.GONE
        testContainer.visibility = View.VISIBLE
        renderQuestion()
    }

    private fun renderQuestion() {
        checkedCurrent = false
        val item = questions[questionIndex]

        val bitmap = ImageUtils.loadBitmap(File(weekDir, item.image))
        currentBitmap?.recycle()
        currentBitmap = null
        if (bitmap != null) {
            currentBitmap = ImageUtils.cropTop75Percent(bitmap)
            imageView.setImageBitmap(currentBitmap)
        } else {
            imageView.setImageResource(R.drawable.ic_broken_image)
        }

        hintText.text = makeHint(item.word)
        spellingInput.setText("")

        val collator = Collator.getInstance(Locale.KOREAN)
        val meanings = manifest.items.map { it.meaning }.distinct().sortedWith { a, b -> collator.compare(a, b) }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, meanings)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        meaningSpinner.adapter = adapter

        resultText.text = ""
        nextButton.isEnabled = false
    }

    private fun checkAnswer() {
        if (checkedCurrent) return

        val item = questions[questionIndex]
        val userSpell = spellingInput.text.toString().trim()
        val selectedMeaning = meaningSpinner.selectedItem?.toString() ?: ""

        val spellingCorrect = userSpell.equals(item.word, ignoreCase = true)
        val meaningCorrect = selectedMeaning == item.meaning

        if (spellingCorrect) spellingScore++
        if (meaningCorrect) meaningScore++

        answers += AnswerLog(
            item = item,
            typedSpelling = userSpell,
            selectedMeaning = selectedMeaning,
            spellingCorrect = spellingCorrect,
            meaningCorrect = meaningCorrect
        )

        val message = buildString {
            append("철자: ")
            append(if (spellingCorrect) "정답" else "오답")
            append("\n뜻: ")
            append(if (meaningCorrect) "정답" else "오답")
            if (!spellingCorrect || !meaningCorrect) {
                append("\n정답 단어: ${item.word}")
                append("\n정답 뜻: ${item.meaning}")
            }
        }
        resultText.text = message
        checkedCurrent = true
        nextButton.isEnabled = true
    }

    private fun showSummary() {
        testContainer.visibility = View.GONE
        summaryContainer.visibility = View.VISIBLE

        val total = questions.size * 2
        val score = spellingScore + meaningScore
        summaryText.text = "총점: $score/$total\n철자 정답: $spellingScore/${questions.size}\n뜻 정답: $meaningScore/${questions.size}"

        val wrongLogs = answers.filter { !it.spellingCorrect || !it.meaningCorrect }
        incorrectListText.text = if (wrongLogs.isEmpty()) {
            "오답이 없습니다. 훌륭해요!"
        } else {
            wrongLogs.joinToString(separator = "\n\n") {
                "단어: ${it.item.word}\n정답 뜻: ${it.item.meaning}\n입력 철자: ${it.typedSpelling.ifBlank { "(빈값)" }}\n선택 뜻: ${it.selectedMeaning}"
            }
        }
    }

    private fun makeHint(word: String): String {
        if (word.isEmpty()) return ""
        val underscores = List((word.length - 1).coerceAtLeast(0)) { "_" }.joinToString(" ")
        return if (underscores.isBlank()) "${word[0]} (${word.length})" else "${word[0]} $underscores (${word.length})"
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
