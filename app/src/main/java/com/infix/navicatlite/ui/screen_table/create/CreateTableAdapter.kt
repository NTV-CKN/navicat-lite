package com.infix.navicatlite.ui.screen_table.create

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.recyclerview.widget.RecyclerView
import com.infix.navicatlite.R
import com.infix.navicatlite.data.model.ColumnModel
import com.infix.navicatlite.databinding.ItemColumnTableBinding

class CreateTableAdapter(
    private val columnList: MutableList<ColumnModel>,
    private val existingTables: List<String>,
    private val fkCheckedListener: OnForeignKeyCheckedListener,
    private val refTableSelectedListener: OnRefTableSelectedListener
) : RecyclerView.Adapter<CreateTableAdapter.ColumnViewHolder>() {

   fun interface OnForeignKeyCheckedListener {
        fun onForeignKeyChecked(position: Int, isChecked: Boolean)
    }

    fun interface OnRefTableSelectedListener {
        fun onRefTableSelected(position: Int, selectedTableName: String, spnRefColumn: Spinner)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ColumnViewHolder {
        val binding = ItemColumnTableBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ColumnViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ColumnViewHolder, position: Int) {
        holder.bind(
            columnList[position],
            columnList,
            existingTables,
            fkCheckedListener,
            refTableSelectedListener
        )
    }

    override fun getItemCount(): Int = columnList.size

    class ColumnViewHolder(val binding: ItemColumnTableBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            column: ColumnModel,
            columnList: MutableList<ColumnModel>,
            existingTables: List<String>,
            fkCheckedListener: OnForeignKeyCheckedListener,
            refTableSelectedListener: OnRefTableSelectedListener
        ) {
            val context = itemView.context

            with(binding) {
                //START: column name
                edtColumnName.setText(column.columnName)
                edtColumnName.tag = null

                val textWatcher = object : TextWatcher {
                    override fun afterTextChanged(s: Editable?) {
                        columnList[bindingAdapterPosition] = columnList[bindingAdapterPosition].copy(columnName = s.toString().trim())
                    }
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                }
                edtColumnName.addTextChangedListener(textWatcher)
                edtColumnName.tag = textWatcher

                //END: column name

                //START: data type
                val typeAdapter = ArrayAdapter.createFromResource(context, R.array.sqlite_data_types, android.R.layout.simple_spinner_item)
                typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spnDataType.adapter = typeAdapter

                val typeArray = context.resources.getStringArray(R.array.sqlite_data_types)
                spnDataType.setSelection(typeArray.indexOf(column.dataType).coerceAtLeast(0))

                spnDataType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                        columnList[bindingAdapterPosition] = columnList[bindingAdapterPosition].copy(dataType = typeArray[pos])
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
                //END: data type

                //START: PK - Unique
                cbPrimaryKey.isChecked = column.isPrimaryKey
                cbPrimaryKey.setOnCheckedChangeListener { _, isChecked ->
                    columnList[bindingAdapterPosition] = columnList[bindingAdapterPosition].copy(isPrimaryKey = isChecked)
                }

                cbUnique.isChecked = column.isUnique
                cbUnique.setOnCheckedChangeListener { _, isChecked ->
                    columnList[bindingAdapterPosition] = columnList[bindingAdapterPosition].copy(isUnique = isChecked)
                }
                //END: PK - Unique

                //START: FK
                cbForeignKey.isChecked = column.isForeignKey
                layoutForeignKeyDetails.visibility = if (column.isForeignKey) View.VISIBLE else View.GONE

                cbForeignKey.setOnCheckedChangeListener { _, isChecked ->
                    layoutForeignKeyDetails.visibility = if (isChecked) View.VISIBLE else View.GONE
                    columnList[bindingAdapterPosition] = columnList[bindingAdapterPosition].copy(isForeignKey = isChecked)

                    //invoke callback onForeignKeyChecked
                    fkCheckedListener.onForeignKeyChecked(bindingAdapterPosition, isChecked)
                }

                val tableAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, existingTables)
                tableAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spnRefTable.adapter = tableAdapter

                val tablePos = existingTables.indexOf(column.referencedTable)
                if (tablePos != -1) spnRefTable.setSelection(tablePos)

                //ref table of db
                spnRefTable.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                        if (existingTables.isNotEmpty()) {
                            val selectedTable = existingTables[pos]
                            columnList[bindingAdapterPosition] = columnList[bindingAdapterPosition].copy(referencedTable = selectedTable)

                            refTableSelectedListener.onRefTableSelected(bindingAdapterPosition, selectedTable, spnRefColumn)
                        }
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }

                spnRefColumn.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                        val selectedColumn = parent?.getItemAtPosition(pos)?.toString()
                        if (selectedColumn != null) {
                            columnList[bindingAdapterPosition] = columnList[bindingAdapterPosition].copy(referencedColumn = selectedColumn)
                        }
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            }
        }
    }
}