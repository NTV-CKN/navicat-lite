package com.infix.navicatlite.ui.bottom_sheet.for_create_table

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import com.infix.navicatlite.R
import com.infix.navicatlite.data.model.TableWithDatabase
import com.infix.navicatlite.data.repository.DatabaseRepository
import com.infix.navicatlite.data.repository.TableRepository
import com.infix.navicatlite.data.source.sqlite.DatabaseManager
import com.infix.navicatlite.data.source.sqlite.TableManager
import com.infix.navicatlite.databinding.FragmentChooseDbForTableBottomSheetBinding
import com.infix.navicatlite.ui.home.HomeViewModel
import com.infix.navicatlite.ui.home.ScreenNavigateEnum
import com.infix.navicatlite.ui.screen_database.DatabaseAdapter
import com.infix.navicatlite.ui.screen_database.DatabaseViewModel
import com.infix.navicatlite.ui.screen_table.create.CreateTableViewModel
import com.infix.navicatlite.utils.SnackbarUtils
import kotlin.getValue

class ChooseDbForTableBottomSheet: BottomSheetDialogFragment() {
    private lateinit var binding: FragmentChooseDbForTableBottomSheetBinding
    private lateinit var adapter: DatabaseAdapter

    private val databaseViewModel: DatabaseViewModel by activityViewModels {
        val dbRepository = DatabaseRepository(requireActivity().applicationContext, DatabaseManager.getInstance())
        DatabaseViewModel.Factory(dbRepository)
    }

    private val chooseDbForTableViewModel: ChooseDbForTableViewModel by activityViewModels {
        val dbRepository = DatabaseRepository(requireActivity().applicationContext, DatabaseManager.getInstance())
        ChooseDbForTableViewModel.Factory(dbRepository)
    }

    private val createTableViewModel: CreateTableViewModel by activityViewModels {
        val dbRepository = DatabaseRepository(requireActivity().applicationContext, DatabaseManager.getInstance())
        val tableRepository = TableRepository(requireActivity().applicationContext, TableManager.getInstance())
        CreateTableViewModel.Factory(dbRepository, tableRepository)
    }

    private val homeViewModel: HomeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentChooseDbForTableBottomSheetBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        chooseDbForTableViewModel.getDbName()?.let {
            binding.tvLabelYourChoiceDb.text = getString(R.string.choose_database_for_table, it)
        }?:  run {
            binding.tvLabelYourChoiceDb.text = getString(R.string.choose_database_for_table, "Chưa chọn")
        }

        setEvent()
        observeChooseDbForTableVM()
        observeDatabaseVM()
        initRecyclerView()
    }

    private fun setEvent() {
        binding.btnSubmitTable.setOnClickListener {
            val dbName = chooseDbForTableViewModel.getDbName()
            val tableName = binding.edtNameTable.text.toString()
            if(dbName == null || (dbName.isEmpty() || tableName.isEmpty()))
                SnackbarUtils.showSnackbarBasic(
                    binding.root,
                    "Chọn database và tên bảng",
                    Snackbar.LENGTH_SHORT
                )
            else
                chooseDbForTableViewModel.isTableNameNotExistInDb(dbName, tableName)
        }
    }

    private fun initRecyclerView() {
        adapter = DatabaseAdapter(
            {_, dbName ->
                binding.tvLabelYourChoiceDb.text = getString(R.string.choose_database_for_table, dbName)
                chooseDbForTableViewModel.setDbName(dbName)
            },
            { _, _ -> }, false)

        binding.rvDb.adapter = adapter
    }

    private fun observeChooseDbForTableVM() {
        chooseDbForTableViewModel.dataReady.observe(viewLifecycleOwner) {isReady ->
            isReady?.let {
                if(!it) return@let
                dismiss()
                homeViewModel.setNavigateScreenState(ScreenNavigateEnum.CREATE_TABLE_SCREEN)

                createTableViewModel.setTableWithDatabase(
                    TableWithDatabase(chooseDbForTableViewModel.getDbName()!!, binding.edtNameTable.text.toString())
                )

                chooseDbForTableViewModel.setDataReadyState(false)
                chooseDbForTableViewModel.setDbName(null)
            }
        }

        chooseDbForTableViewModel.notifyMessage.observe(viewLifecycleOwner) {msg ->
            msg?.let {
                SnackbarUtils.showSnackbarBasic(binding.root, msg, Snackbar.LENGTH_SHORT)
                chooseDbForTableViewModel.setNotifyMessage(null)
            }
        }
    }

    private fun observeDatabaseVM() {
        databaseViewModel.loadExistingDatabases()
        databaseViewModel.existingDatabases.observe(viewLifecycleOwner) { lst ->
            if (lst == null) return@observe
            adapter.updateData(lst)
            if(lst.isEmpty())
                SnackbarUtils.showSnackbarBasic(binding.root, "Chưa có Database", Snackbar.LENGTH_SHORT)
        }
    }
}