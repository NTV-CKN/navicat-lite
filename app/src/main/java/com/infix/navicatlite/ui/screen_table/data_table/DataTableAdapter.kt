package com.infix.navicatlite.ui.screen_table.data_table

import android.annotation.SuppressLint
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.infix.navicatlite.databinding.ItemRecordTableBinding

class DataTableAdapter(
    private var dataList: List<Map<String, String>>,
    private val onRowClick: (rowData: Map<String, String>) -> Unit
) : RecyclerView.Adapter<DataTableAdapter.DataViewHolder>() {

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newData: List<Map<String, String>>) {
        this.dataList = newData
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataViewHolder {
        val binding = ItemRecordTableBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DataViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DataViewHolder, position: Int) {
        holder.bind(dataList[position], onRowClick)
    }

    override fun getItemCount(): Int = dataList.size

    class DataViewHolder(private val binding: ItemRecordTableBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(rowData: Map<String, String>, onRowClick: (Map<String, String>) -> Unit) {
            val builder = SpannableStringBuilder()

            rowData.entries.forEachIndexed { index, entry ->
                val columnName = entry.key
                val value = if (entry.value.isEmpty()) "NULL" else entry.value

                val start = builder.length
                builder.append(columnName)
                val end = builder.length

                builder.setSpan(StyleSpan(android.graphics.Typeface.BOLD), start, end, 0)
                builder.append(": $value")
                if (index < rowData.size - 1) {
                    builder.append("\n")
                }
            }

            binding.tvRowData.text = builder

            binding.tvRowData.setOnClickListener {
                onRowClick.invoke(rowData)
            }
        }
    }
}