package com.infix.navicatlite.ui.screen_table.create

import android.os.Bundle
import android.os.Handler
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.google.android.material.snackbar.Snackbar
import com.infix.navicatlite.data.model.ColumnModel
import com.infix.navicatlite.data.repository.DatabaseRepository
import com.infix.navicatlite.data.repository.TableRepository
import com.infix.navicatlite.data.source.sqlite.DatabaseManager
import com.infix.navicatlite.data.source.sqlite.TableManager
import com.infix.navicatlite.databinding.FragmentCreateTableBinding
import com.infix.navicatlite.utils.SnackbarUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.getValue

class CreateTableFragment : Fragment() {
    private lateinit var binding: FragmentCreateTableBinding
    private lateinit var adapter: CreateTableAdapter

    private val createTableViewModel: CreateTableViewModel by activityViewModels {
        val dbRepository =
            DatabaseRepository(requireActivity().applicationContext, DatabaseManager.getInstance())
        val tableRepository =
            TableRepository(requireActivity().applicationContext, TableManager.getInstance())
        CreateTableViewModel.Factory(dbRepository, tableRepository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentCreateTableBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeCreateTableVM()
        setEvent()
    }

    override fun onDestroy() {
        super.onDestroy()
        createTableViewModel.setTableWithDatabase(null)
    }

    private fun setEvent() {
        //submit amount column
        binding.btnSubmitAmountCol.setOnClickListener {
            try {
                val amount = binding.edtAmountCol.text.toString().toInt()
                if (amount < 1)
                    SnackbarUtils.showSnackbarBasic(
                        binding.root,
                        "Số lượng phải lớn hơn 0",
                        Snackbar.LENGTH_SHORT
                    )
                else
                    createTableViewModel.setListColumn(amount)
            } catch (_: Exception) {
                SnackbarUtils.showSnackbarBasic(
                    binding.root,
                    "Vui lòng thử lại",
                    Snackbar.LENGTH_SHORT
                )
            }
        }

        //btn submit create table
        binding.btnSubmitCreateTable.setOnClickListener {
            val currentColumns = createTableViewModel.columnModels.value
                ?:return@setOnClickListener

            if (validateColumnInput(currentColumns)) {
                createTableViewModel.submitAndCreateTable(currentColumns)
            }
        }
    }

    private fun observeCreateTableVM() {
        //Table with Db
        createTableViewModel.tableWithDatabase.observe(viewLifecycleOwner) { tableWithDatabase ->
            if (tableWithDatabase == null) return@observe
            createTableViewModel.loadExistingTableInDb(tableWithDatabase.dbName)
        }

        //list column models
        createTableViewModel.columnModels.observe(viewLifecycleOwner) { columnModels ->
            if (columnModels == null) return@observe
            if (createTableViewModel.tablesInDb.value == null) return@observe
            initRecyclerView(columnModels, createTableViewModel.tablesInDb.value!!)
        }

       //create success?
        createTableViewModel.createTableSuccess.observe(viewLifecycleOwner) {isSuccess ->
            if (isSuccess == null) return@observe
            if(isSuccess) {
                createTableViewModel.resetStates()
                SnackbarUtils.showSnackbarBasic(binding.root, "Tạo thành công", Snackbar.LENGTH_SHORT)

                Handler(requireActivity().mainLooper).postDelayed({
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                }, 1000)
            }else
                SnackbarUtils.showSnackbarBasic(binding.root, "Tạo thất bại", Snackbar.LENGTH_SHORT)

        }
    }

    fun initRecyclerView(columnList: MutableList<ColumnModel>, existingTables: List<String>) {
        adapter = CreateTableAdapter(
            columnList,
            existingTables,
            { _, checked ->
                if (checked && existingTables.isEmpty())
                    SnackbarUtils.showSnackbarBasic(
                        binding.root, "Database chưa có bảng nào khác để làm Khóa ngoại!",
                        Snackbar.LENGTH_SHORT
                    )
            },
            { pos, selectedTableName, spnRefColumn ->
                val tableWithDb =
                    createTableViewModel.tableWithDatabase.value ?: return@CreateTableAdapter

                createTableViewModel.loadColumnByTable(
                    tableWithDb!!.dbName,
                    selectedTableName,
                    spnRefColumn,
                    requireContext()
                )
            }
        )

        binding.rvCreateTable.adapter = adapter
        binding.groupAmountColSubmit.visibility = View.GONE
        binding.btnSubmitCreateTable.visibility = View.VISIBLE
    }

    private fun validateColumnInput(columnList: MutableList<ColumnModel>): Boolean {
        if (columnList.isEmpty()) {
            SnackbarUtils.showSnackbarBasic(
                binding.root, "Bảng phải có ít nhất một cột!",
                Snackbar.LENGTH_SHORT
            )
            return false
        }

//        var hasPrimaryKey = false
        val checkedColumnNames = HashSet<String>()

        for (i in columnList.indices) {
            val column = columnList[i]
            val lineNumber = i + 1

            if (column.columnName.isEmpty()) {
                SnackbarUtils.showSnackbarBasic(
                    binding.root, "Dòng $lineNumber: Tên cột không được để trống!",
                    Snackbar.LENGTH_SHORT
                )
                return false
            }

            val namePattern = "^[a-zA-Z_][a-zA-Z0-9_]*$".toRegex()
            if (!column.columnName.matches(namePattern)) {
                SnackbarUtils.showSnackbarBasic(
                    binding.root,
                    "Dòng $lineNumber: Tên cột '${column.columnName}' không hợp lệ! Chỉ được chứa chữ cái, số, dấu gạch dưới và không bắt đầu bằng số.",
                    Snackbar.LENGTH_SHORT
                )
                return false
            }

            if (checkedColumnNames.contains(column.columnName.lowercase())) {
                SnackbarUtils.showSnackbarBasic(
                    binding.root,
                    "Dòng $lineNumber: Tên cột '${column.columnName}' đã tồn tại trong bảng! Tên cột không được trùng nhau.",
                    Snackbar.LENGTH_SHORT
                )
                return false
            }
            checkedColumnNames.add(column.columnName.lowercase())

//            if (column.isPrimaryKey) {
//                hasPrimaryKey = true
//            }

            if (column.isForeignKey) {
                if (column.referencedTable.isNullOrEmpty() || column.referencedColumn.isNullOrEmpty()) {
                    SnackbarUtils.showSnackbarBasic(
                        binding.root,
                        "Dòng $lineNumber: Bạn chưa chọn Bảng cha hoặc Cột cha tham chiếu cho Khóa ngoại!",
                        Snackbar.LENGTH_SHORT
                    )
                    return false
                }
            }
        }

        return true
    }
}