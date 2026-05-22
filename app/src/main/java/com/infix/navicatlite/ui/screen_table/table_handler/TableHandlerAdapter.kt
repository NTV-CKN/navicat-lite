package com.infix.navicatlite.ui.screen_table.table_handler

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.infix.navicatlite.databinding.ItemTableBinding

class TableHandlerAdapter(
    private val onOptionTableItemClick: OnOptionTableItemClick
) : RecyclerView.Adapter<TableHandlerAdapter.TableViewHolder>() {
    private val tables = mutableListOf<String>()

    fun interface OnOptionTableItemClick {
        fun onOptionItemClick(tableName: String)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newTables: List<String>) {
        this.tables.clear()
        this.tables.addAll(newTables)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TableViewHolder {
        val binding = ItemTableBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TableViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TableViewHolder, position: Int) {
        holder.bind(tables[position])
    }

    override fun getItemCount(): Int = tables.size

  inner class TableViewHolder(private val binding: ItemTableBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(tableName: String) {
            binding.textView.text = tableName

            binding.btnOptionTable.setOnClickListener {
             onOptionTableItemClick.onOptionItemClick(tableName)
            }
        }
    }
}