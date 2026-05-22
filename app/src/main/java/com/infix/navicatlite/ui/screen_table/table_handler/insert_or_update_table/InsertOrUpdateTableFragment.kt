package com.infix.navicatlite.ui.screen_table.table_handler.insert_or_update_table

import android.content.ContentValues
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.google.android.material.snackbar.Snackbar
import com.infix.navicatlite.R
import com.infix.navicatlite.data.model.DynamicFieldModel
import com.infix.navicatlite.data.repository.TableRepository
import com.infix.navicatlite.data.source.sqlite.TableManager
import com.infix.navicatlite.databinding.FragmentInsertOrUpdateTableBinding
import com.infix.navicatlite.ui.screen_table.table_handler.TableHandlerViewModel
import com.infix.navicatlite.utils.SnackbarUtils
import kotlin.getValue

class InsertOrUpdateTableFragment : Fragment() {
    private lateinit var binding: FragmentInsertOrUpdateTableBinding
    private lateinit var adapter: DynamicFormAdapter

    private val tableHandlerViewModel: TableHandlerViewModel by activityViewModels {
        val tableRepository =
            TableRepository(requireActivity().applicationContext, TableManager.getInstance())
        TableHandlerViewModel.Factory(tableRepository)
    }

    private var dbName: String? = null
    private var tableName: String? = null
    private var isInsert: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            dbName = it.getString(ARG_DATABASE_NAME)
            tableName = it.getString(ARG_TABLE_NAME)
            isInsert = it.getBoolean(ARG_IS_INSERT)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentInsertOrUpdateTableBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeTableHandlerVM()
        setEvent()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        tableHandlerViewModel.resetStates()
    }

    private fun setEvent() {
        //save data
        binding.btnSave.setOnClickListener {
            if (isInsert == null) return@setOnClickListener
            if (isInsert!!)
                tableHandlerViewModel.handleInsertData(
                    dbName,
                    tableName
                )
            else
                SnackbarUtils.showSnackbarConfirm(
                    binding.root,
                    "Bạn có chắc muốn cập nhật?"
                ){
                    tableHandlerViewModel.handleUpdateData(dbName, tableName)
                }
        }
    }

    private fun observeTableHandlerVM() {
        //observe message
        tableHandlerViewModel.notifyMessage.observe(viewLifecycleOwner) { msg ->
            if(msg == null) return@observe
            SnackbarUtils.showSnackbarBasic(
                binding.root,
                msg,
                Snackbar.LENGTH_SHORT
            )
        }

        //observe dynamic field when load structure of table name
        tableHandlerViewModel.dynamicFields.observe(viewLifecycleOwner) { lst ->
            if (lst == null) return@observe
            isInsert?.let { initRecyclerView(lst, it) }
        }

        if (dbName != null && tableName != null && isInsert != null) {
            if (isInsert!!)
                tableHandlerViewModel.loadStructureOfTable(dbName!!, tableName!!)
        }
    }

    private fun initRecyclerView(lst: List<DynamicFieldModel>, isInsert: Boolean) {
        adapter = DynamicFormAdapter(lst, isInsert)
        binding.rcvDynamicForm.adapter = adapter
    }

    companion object {
        private const val ARG_TABLE_NAME = "arg_table_name"
        private const val ARG_DATABASE_NAME = "arg_database_name"
        private const val ARG_IS_INSERT = "arg_is_insert"

        fun newInstance(
            tableName: String,
            dbName: String,
            isInsert: Boolean
        ): InsertOrUpdateTableFragment {
            val fragment = InsertOrUpdateTableFragment()
            val args = Bundle().apply {
                putString(ARG_TABLE_NAME, tableName)
                putString(ARG_DATABASE_NAME, dbName)
                putBoolean(ARG_IS_INSERT, isInsert)
            }
            fragment.arguments = args
            return fragment
        }
    }
}