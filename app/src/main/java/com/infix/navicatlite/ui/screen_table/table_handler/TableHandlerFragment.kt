package com.infix.navicatlite.ui.screen_table.table_handler

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.infix.navicatlite.R
import com.infix.navicatlite.data.repository.TableRepository
import com.infix.navicatlite.data.source.sqlite.TableManager
import com.infix.navicatlite.databinding.FragmentTableHandlerBinding
import com.infix.navicatlite.ui.bottom_sheet.option_table_item.OptionTableItemBottomSheet
import kotlin.getValue

class TableHandlerFragment : Fragment() {
    private lateinit var binding: FragmentTableHandlerBinding
    private lateinit var adapter: TableHandlerAdapter

    private val tableHandlerViewModel: TableHandlerViewModel by activityViewModels {
        val tableRepository =
            TableRepository(requireActivity().applicationContext, TableManager.getInstance())
        TableHandlerViewModel.Factory(tableRepository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentTableHandlerBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRecyclerView()
        observeTableHandlerVM()
    }

    private fun observeTableHandlerVM() {
        //name database current
        tableHandlerViewModel.dbNameCur.observe(viewLifecycleOwner) { name ->
            if (name == null) return@observe
            tableHandlerViewModel.loadTablesState(name)
        }

        //tables loaded by name database current
        tableHandlerViewModel.tables.observe(viewLifecycleOwner) {lst ->
            if(lst == null) return@observe
            adapter.updateData(lst)
        }
    }

    private fun initRecyclerView() {
        adapter = TableHandlerAdapter { tableName ->
            val dbName =
                tableHandlerViewModel.dbNameCur.value?: return@TableHandlerAdapter
            OptionTableItemBottomSheet.newInstance(
                tableName,
                dbName
            ).show(requireActivity().supportFragmentManager, null)
        }

        binding.rvTableHandler.adapter = adapter
    }
}