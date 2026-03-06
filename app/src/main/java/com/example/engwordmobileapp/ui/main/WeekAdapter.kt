package com.example.engwordmobileapp.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.engwordmobileapp.R
import com.example.engwordmobileapp.model.WeekPackageInfo

class WeekAdapter(
    private val weeks: List<WeekPackageInfo>,
    private val onWordbookClick: (WeekPackageInfo) -> Unit,
    private val onTestClick: (WeekPackageInfo) -> Unit
) : RecyclerView.Adapter<WeekAdapter.WeekViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeekViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_week, parent, false)
        return WeekViewHolder(view)
    }

    override fun onBindViewHolder(holder: WeekViewHolder, position: Int) {
        holder.bind(weeks[position])
    }

    override fun getItemCount(): Int = weeks.size

    inner class WeekViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleText: TextView = itemView.findViewById(R.id.weekTitleText)
        private val wordbookButton: Button = itemView.findViewById(R.id.wordbookButton)
        private val testButton: Button = itemView.findViewById(R.id.testButton)

        fun bind(info: WeekPackageInfo) {
            titleText.text = info.displayName
            wordbookButton.setOnClickListener { onWordbookClick(info) }
            testButton.setOnClickListener { onTestClick(info) }
        }
    }
}
