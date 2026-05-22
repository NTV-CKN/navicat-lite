package com.infix.navicatlite.ui.bottom_sheet.choose_database

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.infix.navicatlite.R
import com.infix.navicatlite.data.repository.DatabaseRepository
import com.infix.navicatlite.data.repository.TableRepository
import com.infix.navicatlite.data.source.sqlite.DatabaseManager
import com.infix.navicatlite.data.source.sqlite.TableManager
import com.infix.navicatlite.databinding.FragmentDatabaseExistBottomSheetBinding
import com.infix.navicatlite.ui.screen_database.DatabaseAdapter
import com.infix.navicatlite.ui.screen_database.DatabaseViewModel
import com.infix.navicatlite.ui.screen_table.table_handler.TableHandlerFragment
import com.infix.navicatlite.ui.screen_table.table_handler.TableHandlerViewModel
import kotlin.getValue

//this class will show databases existing, when click into database item -> Navigate to @TableHandlerFragment
class DatabasesExistBottomSheet: BottomSheetDialogFragment() {
    private lateinit var binding: FragmentDatabaseExistBottomSheetBinding
    private lateinit var adapter: DatabaseAdapter

    private val databaseViewModel: DatabaseViewModel by activityViewModels {
        val dbRepository = DatabaseRepository(requireActivity().applicationContext, DatabaseManager.getInstance())
        DatabaseViewModel.Factory(dbRepository)
    }

    private val tableHandlerViewModel: TableHandlerViewModel by activityViewModels {
        val tableRepository =
            TableRepository(requireActivity().applicationContext, TableManager.getInstance())
        TableHandlerViewModel.Factory(tableRepository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentDatabaseExistBottomSheetBinding
            .inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRecyclerView()
        observeDatabaseVM()
    }

    private fun observeDatabaseVM() {
        databaseViewModel.existingDatabases.observe(viewLifecycleOwner) {lst ->
            if(lst == null) return@observe
            adapter.updateData(lst)
        }
        databaseViewModel.loadExistingDatabases()
    }

    private fun initRecyclerView() {
            adapter = DatabaseAdapter(
                {_, dbName ->
                    tableHandlerViewModel.setDbNameCur(dbName)
                    dismiss()
                    goToTableHandlerFragment()
                },
                { _, _ -> }, false)

            binding.rvDatabaseExistBs.adapter = adapter

    }

    private fun goToTableHandlerFragment() {
        val transaction = requireActivity().supportFragmentManager.beginTransaction()
        transaction.replace(R.id.fcv_main, TableHandlerFragment(), null)
        transaction.addToBackStack(null)

        transaction.commit()
    }
}