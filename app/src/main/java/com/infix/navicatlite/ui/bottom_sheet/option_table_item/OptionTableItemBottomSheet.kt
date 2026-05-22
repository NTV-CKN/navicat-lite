package com.infix.navicatlite.ui.bottom_sheet.option_table_item

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.infix.navicatlite.R
import com.infix.navicatlite.databinding.FragmentOptionTableItemBottomSheetBinding
import com.infix.navicatlite.ui.screen_table.data_table.DataTableFragment
import com.infix.navicatlite.ui.screen_table.table_handler.insert_or_update_table.InsertOrUpdateTableFragment

class OptionTableItemBottomSheet : BottomSheetDialogFragment() {

    private lateinit var binding: FragmentOptionTableItemBottomSheetBinding

    private var tableName: String = ""
    private var dbName: String = ""

    companion object {
        private const val ARG_TABLE_NAME = "arg_table_name"
        private const val ARG_DATABASE_NAME = "arg_database_name"

        fun newInstance(tableName: String, dbName: String): OptionTableItemBottomSheet {
            val fragment = OptionTableItemBottomSheet()
            val args = Bundle().apply {
                putString(ARG_TABLE_NAME, tableName)
                putString(ARG_DATABASE_NAME, dbName)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tableName = arguments?.getString(ARG_TABLE_NAME) ?: ""
        dbName = arguments?.getString(ARG_DATABASE_NAME)?:""
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentOptionTableItemBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        //insert
        binding.btnOptionTableInsert.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(
                    R.id.fcv_main,
                    InsertOrUpdateTableFragment.newInstance(
                        tableName = tableName,
                        dbName = dbName,
                        isInsert = true
                    ),
                    null
                ).addToBackStack(null)
                .commit()
            dismiss()
        }

        // update
        binding.btnOptionTableUpdate.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(
                    R.id.fcv_main,
                    DataTableFragment.newInstance(
                        tableName = tableName,
                        dbName = dbName,
                        strategyCallback = DataTableFragment.StrategyCallback.UPDATE_DATA
                    ),
                    null
                ).addToBackStack(null)
                .commit()
            dismiss()
        }

        //delete
        binding.btnOptionTableDelete.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(
                    R.id.fcv_main,
                    DataTableFragment.newInstance(
                        tableName = tableName,
                        dbName = dbName,
                        strategyCallback = DataTableFragment.StrategyCallback.DELETE_DATA
                    ),
                    null
                ).addToBackStack(null)
                .commit()
            dismiss()
        }

        //query
        binding.btnOptionTableQuery.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(
                    R.id.fcv_main,
                    DataTableFragment.newInstance(
                        tableName = tableName,
                        dbName = dbName,
                        strategyCallback = DataTableFragment.StrategyCallback.SHOW_ALL
                    ),
                    null
                ).addToBackStack(null)
                .commit()
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }
}