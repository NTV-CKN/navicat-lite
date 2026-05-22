package com.infix.navicatlite.ui.screen_database

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.infix.navicatlite.databinding.ItemDatabaseBinding

class DatabaseAdapter(
    private val onItemClickListener: OnItemClickListener,
    private val onRemoveClickListener: OnRemoveClickListener,
    private val isShowRemoveButton: Boolean = true
) : RecyclerView.Adapter<DatabaseAdapter.DatabaseViewHolder>() {
    private val databaseList = mutableListOf<String>()

    fun interface OnRemoveClickListener {
        fun onRemoveClick(position: Int, databaseName: String)
    }

    fun interface OnItemClickListener {
        fun onClick(position: Int, databaseName: String)
    }

    inner class DatabaseViewHolder(private val binding: ItemDatabaseBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(databaseName: String, position: Int) {
            binding.tvNameDb.text = databaseName

            binding.imgButtonRemoveDb.setOnClickListener {
                onRemoveClickListener.onRemoveClick(position, databaseName)
            }

            binding.root.setOnClickListener {
                onItemClickListener.onClick(position, databaseName)
            }

            binding.imgButtonRemoveDb.visibility = if(isShowRemoveButton) View.VISIBLE else View.GONE
        }
    }

    // Tạo ViewHolder và nạp giao diện vào
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DatabaseViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = ItemDatabaseBinding.inflate(layoutInflater, parent, false)
        return DatabaseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DatabaseViewHolder, position: Int) {
        val currentItem = databaseList[position]
        holder.bind(currentItem, position)
    }

    override fun getItemCount(): Int = databaseList.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newList: List<String>) {
        this.databaseList.clear()
        this.databaseList.addAll(newList)
        notifyDataSetChanged()
    }
}