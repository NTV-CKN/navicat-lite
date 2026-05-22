package com.infix.navicatlite.ui.screen_table.table_handler.insert_or_update_table

import android.annotation.SuppressLint
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.infix.navicatlite.data.model.DynamicFieldModel
import com.infix.navicatlite.databinding.ItemDynamicFieldInputBinding

class DynamicFormAdapter(
    private var fields: List<DynamicFieldModel>,
    private val isInsertMode: Boolean
) : RecyclerView.Adapter<DynamicFormAdapter.FormViewHolder>() {

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newFields: List<DynamicFieldModel>) {
        this.fields = newFields
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FormViewHolder {
        val binding = ItemDynamicFieldInputBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FormViewHolder(binding, isInsertMode)
    }

    override fun onBindViewHolder(holder: FormViewHolder, position: Int) {
        holder.bind(fields[position])
    }

    override fun getItemCount(): Int = fields.size

    class FormViewHolder(
        private val binding: ItemDynamicFieldInputBinding,
        private val isInsertMode: Boolean
    ) : RecyclerView.ViewHolder(binding.root) {

        private var activeTextWatcher: TextWatcher? = null

        fun bind(field: DynamicFieldModel) {
            activeTextWatcher?.let { binding.edtValue.removeTextChangedListener(it) }

            //display column name and datatype
            binding.tvColumnName.text = field.columnName
            binding.tagDataType.text = field.dataType.uppercase()

            //gone or visible with tag primary key
            if (field.isPrimaryKey) {
                binding.tagPrimaryKey.visibility = View.VISIBLE
            } else {
                binding.tagPrimaryKey.visibility = View.GONE
            }

            if (field.isNotNull && !field.isPrimaryKey) {
                binding.tagNotNull.visibility = View.VISIBLE
            } else {
                binding.tagNotNull.visibility = View.GONE
            }

            //show data default of column if exist
            if (!field.defaultValue.isNullOrEmpty()) {
                binding.tvDefaultValue.text = "Giá trị mặc định: ${field.defaultValue}"
                binding.tvDefaultValue.visibility = View.VISIBLE

                binding.edtValue.hint = "Mặc định: ${field.defaultValue}"
            } else {
                binding.tvDefaultValue.visibility = View.GONE
                binding.edtValue.hint = "Nhập giá trị..."
            }

            //data current
            binding.edtValue.setText(field.currentValue)

            //if update mode and is primary key, not allow edit value PK
            if (!isInsertMode && field.isPrimaryKey) {
                binding.edtValue.isEnabled = false
                binding.edtValue.alpha = 0.5f
            } else {
                binding.edtValue.isEnabled = true
                binding.edtValue.alpha = 1.0f
            }

            //set text input
            when (field.dataType.lowercase()) {
                "integer", "int" -> binding.edtValue.inputType = InputType.TYPE_CLASS_NUMBER
                "double" -> binding.edtValue.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                else -> binding.edtValue.inputType = InputType.TYPE_CLASS_TEXT
            }

            //update currrentValue for object of DynamicFieldModel
            activeTextWatcher = object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    field.currentValue = s.toString()
                }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            }
            binding.edtValue.addTextChangedListener(activeTextWatcher)
        }
    }
}