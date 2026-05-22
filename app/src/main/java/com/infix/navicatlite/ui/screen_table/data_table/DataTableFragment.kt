package com.infix.navicatlite.ui.screen_table.data_table

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.google.android.material.snackbar.Snackbar
import com.infix.navicatlite.R
import com.infix.navicatlite.data.repository.TableRepository
import com.infix.navicatlite.data.source.sqlite.TableManager
import com.infix.navicatlite.databinding.FragmentDataTableBinding
import com.infix.navicatlite.ui.screen_table.table_handler.TableHandlerViewModel
import com.infix.navicatlite.ui.screen_table.table_handler.insert_or_update_table.InsertOrUpdateTableFragment
import com.infix.navicatlite.utils.SnackbarUtils
import java.io.Serializable
import kotlin.getValue

class DataTableFragment : Fragment() {
    private var dbName: String? = null
    private var tableName: String? = null
    private var strategyCallback: StrategyCallback? = null
    private var map: Map<String, String>? = null

    private lateinit var adapter: DataTableAdapter
    private lateinit var binding: FragmentDataTableBinding

    private val tableHandlerViewModel: TableHandlerViewModel by activityViewModels {
        val tableRepository =
            TableRepository(requireActivity().applicationContext, TableManager.getInstance())
        TableHandlerViewModel.Factory(tableRepository)
    }

    enum class StrategyCallback : Serializable {
        UPDATE_DATA, NONE, DELETE_DATA, SHOW_ALL
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            dbName = it.getString(ARG_DATABASE_NAME)
            tableName = it.getString(ARG_TABLE_NAME)
            strategyCallback = it.getSerializable(ARG_STRATEGY_CALLBACK) as StrategyCallback?
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentDataTableBinding
            .inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (tableName != null && dbName != null)
            tableHandlerViewModel.loadAllDataOfTable(dbName!!, tableName!!)
        observeTableHandlerVM()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        map = null
        tableHandlerViewModel.setMessageState(null)
    }

    private fun observeTableHandlerVM() {
        //records
        tableHandlerViewModel.records.observe(viewLifecycleOwner) { lstMap ->
            if (lstMap != null)
                initRecyclerView((lstMap))
        }

        //dynamic field - trigger when records loaded
        tableHandlerViewModel.dynamicFields.observe(viewLifecycleOwner) { dynamicFieldModels ->
            Log.d("SVU", ""+dynamicFieldModels)
            if (dynamicFieldModels == null) return@observe
            if (strategyCallback == StrategyCallback.UPDATE_DATA && this.map != null) {
                for (field in dynamicFieldModels) {
                    val oldValueFromMap = this.map!![field.columnName] ?: ""
                    field.currentValue = oldValueFromMap
                    field.oldValue = oldValueFromMap
                }

                goToInsertOrUpdateFragment()
            }
        }

        //message state
        tableHandlerViewModel.notifyMessage.observe(viewLifecycleOwner) {msg ->
            if(msg == null) return@observe
            SnackbarUtils.showSnackbarBasic(
                binding.root,
                msg,
                Snackbar.LENGTH_SHORT
            )
        }
    }

    private fun initRecyclerView(records: List<Map<String, String>>) {
        if (strategyCallback == null && tableName == null && dbName == null) return
        adapter = DataTableAdapter(records) { map ->
            when (strategyCallback!!) {
                StrategyCallback.UPDATE_DATA -> {
                    this.map = map
                    tableHandlerViewModel.loadStructureOfTable(dbName!!, tableName!!)
                }

                StrategyCallback.NONE -> {}
                StrategyCallback.DELETE_DATA -> {
                    SnackbarUtils.showSnackbarConfirm(
                        binding.root,
                        "Bạn có chắc muốn xóa?"
                    ){
                        Log.d("SVU", "$dbName $tableName")
                        tableHandlerViewModel.handleDeleteData(dbName, tableName, map)}
                }

                StrategyCallback.SHOW_ALL -> {}
            }
        }

        binding.rvDataTable.adapter = adapter
    }

    private fun goToInsertOrUpdateFragment() {
        if (tableName != null && dbName != null)
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(
                    R.id.fcv_main,
                    InsertOrUpdateTableFragment.newInstance(
                        tableName = tableName!!,
                        dbName = dbName!!,
                        isInsert = false
                    ),
                    null
                ).addToBackStack(null)
                .commit()
    }

    companion object {
        const val ARG_DATABASE_NAME = "ARG_DATABASE_NAME"
        const val ARG_TABLE_NAME = "ARG_TABLE_NAME"
        const val ARG_STRATEGY_CALLBACK = "ARG_STRATEGY_CALLBACK"

        @JvmStatic
        fun newInstance(dbName: String, tableName: String, strategyCallback: StrategyCallback) =
            DataTableFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TABLE_NAME, tableName)
                    putString(ARG_DATABASE_NAME, dbName)
                    putSerializable(ARG_STRATEGY_CALLBACK, strategyCallback)
                }
            }
    }
}