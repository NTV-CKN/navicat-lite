package com.infix.navicatlite.ui.screen_database.create_database

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import com.google.android.material.snackbar.Snackbar
import com.infix.navicatlite.R
import com.infix.navicatlite.data.repository.DatabaseRepository
import com.infix.navicatlite.data.source.sqlite.DatabaseManager
import com.infix.navicatlite.databinding.FragmentCreateDatabaseBinding
import com.infix.navicatlite.ui.screen_database.DatabaseViewModel
import com.infix.navicatlite.utils.SnackbarUtils
import kotlin.getValue

class CreateDatabaseFragment : Fragment() {
    private lateinit var binding: FragmentCreateDatabaseBinding
    private val databaseViewModel: DatabaseViewModel by activityViewModels {
        val dbRepository = DatabaseRepository(requireActivity().applicationContext, DatabaseManager.getInstance())
        DatabaseViewModel.Factory(dbRepository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCreateDatabaseBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSpinnerEncoding()
        setupClickListeners()
        observeViewModel()
    }

    private fun observeViewModel() {
        databaseViewModel.notifyMessage.observe(viewLifecycleOwner) {msg ->
            if(msg == null) return@observe
            SnackbarUtils.showSnackbarBasic(binding.root, msg, Snackbar.LENGTH_SHORT)
            databaseViewModel.setNotifyMessageState(null)
        }
    }

    private fun setupSpinnerEncoding() {
        val adapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.sqlite_encodings,
            android.R.layout.simple_spinner_item
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerEncodingDb.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnCancel.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        binding.btnSubmit.setOnClickListener {
            val dbName = binding.edtEnterNameDb.text.toString().trim()
            val selectedEncoding = binding.spinnerEncodingDb.selectedItem.toString()

            if (dbName.isEmpty()) {
                binding.edtEnterNameDb.error = "Vui lòng nhập tên Database"
                return@setOnClickListener
            }

            databaseViewModel.createDatabase(dbName, selectedEncoding)
        }
    }
}