package com.example.engwordmobileapp.ui.main

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.engwordmobileapp.R
import com.example.engwordmobileapp.data.WeekRepository
import com.example.engwordmobileapp.model.WeekPackageInfo
import com.example.engwordmobileapp.ui.test.TestActivity
import com.example.engwordmobileapp.ui.wordbook.WordbookActivity

class MainActivity : AppCompatActivity() {

    private lateinit var repository: WeekRepository
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyText: TextView
    private lateinit var loading: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = WeekRepository(this)

        recyclerView = findViewById(R.id.weekRecyclerView)
        emptyText = findViewById(R.id.emptyText)
        loading = findViewById(R.id.loadingBar)

        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    override fun onResume() {
        super.onResume()
        renderWeekList()
    }

    private fun renderWeekList() {
        loading.visibility = View.VISIBLE
        val weeks = repository.listWeekZipFiles()
        loading.visibility = View.GONE

        if (weeks.isEmpty()) {
            recyclerView.visibility = View.GONE
            emptyText.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            emptyText.visibility = View.GONE
            recyclerView.adapter = WeekAdapter(
                weeks = weeks,
                onWordbookClick = { openActivity(it, isTest = false) },
                onTestClick = { openActivity(it, isTest = true) }
            )
        }
    }

    private fun openActivity(info: WeekPackageInfo, isTest: Boolean) {
        try {
            val (manifest, extractDir) = repository.loadWeekManifest(info.zipPath)
            val intent = Intent(this, if (isTest) TestActivity::class.java else WordbookActivity::class.java).apply {
                putExtra(EXTRA_WEEK_ID, manifest.weekId)
                putExtra(EXTRA_WEEK_DIR, extractDir.absolutePath)
            }
            startActivity(intent)
        } catch (e: Exception) {
            AlertDialog.Builder(this)
                .setTitle("오류")
                .setMessage("주차 데이터를 불러오지 못했습니다.\n${e.message}")
                .setPositiveButton("확인", null)
                .show()
        }
    }

    companion object {
        const val EXTRA_WEEK_ID = "extra_week_id"
        const val EXTRA_WEEK_DIR = "extra_week_dir"
    }
}
