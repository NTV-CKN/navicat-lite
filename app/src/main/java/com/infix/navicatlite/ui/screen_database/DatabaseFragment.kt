package com.infix.navicatlite.ui.screen_database

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.google.android.material.snackbar.Snackbar
import com.infix.navicatlite.R
import com.infix.navicatlite.data.repository.DatabaseRepository
import com.infix.navicatlite.data.source.sqlite.DatabaseManager
import com.infix.navicatlite.databinding.FragmentDatabaseBinding
import com.infix.navicatlite.databinding.FragmentHomeBinding
import com.infix.navicatlite.ui.screen_database.create_database.CreateDatabaseFragment
import com.infix.navicatlite.utils.SnackbarUtils

class DatabaseFragment : Fragment() {
    private lateinit var binding: FragmentDatabaseBinding
    private lateinit var adapter: DatabaseAdapter
    private val databaseViewModel: DatabaseViewModel by activityViewModels {
        val dbRepository = DatabaseRepository(requireActivity().applicationContext, DatabaseManager.getInstance())
        DatabaseViewModel.Factory(dbRepository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentDatabaseBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModel()
        initRecyclerView()
        setupEvent()
    }

    private fun setupEvent() {
        //fab clicked
        binding.fabCreateDb.setOnClickListener {
            val transaction = requireActivity().supportFragmentManager.beginTransaction()
            transaction.replace(
                R.id.fcv_main,
                CreateDatabaseFragment()
            )
            transaction.addToBackStack(null)

            transaction.commit()
        }
    }

    private fun observeViewModel() {
        //list existing db
        databaseViewModel.loadExistingDatabases()
        databaseViewModel.existingDatabases.observe(viewLifecycleOwner) { lst ->
            if (lst == null) return@observe
            adapter.updateData(lst)
        }

        //message notify
        databaseViewModel.notifyMessage.observe(viewLifecycleOwner) {msg ->
            if(msg == null) return@observe
            SnackbarUtils.showSnackbarBasic(binding.root, msg, Snackbar.LENGTH_SHORT)
            databaseViewModel.setNotifyMessageState(null)
        }
    }

    private fun initRecyclerView() {
        adapter = DatabaseAdapter(
            {_,_ ->},
            { _, databaseName ->
                SnackbarUtils.showSnackbarConfirm(
                    binding.root,
                    "Bạn có chắc chắn muốn xóa $databaseName?"
                ) {
                    databaseViewModel.deleteDatabase(databaseName)
                    databaseViewModel.loadExistingDatabases()
                }
            })

        binding.rvDb.adapter = adapter

    }
}