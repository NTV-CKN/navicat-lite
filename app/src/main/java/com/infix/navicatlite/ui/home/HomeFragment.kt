package com.infix.navicatlite.ui.home

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.infix.navicatlite.R
import com.infix.navicatlite.databinding.FragmentHomeBinding
import com.infix.navicatlite.ui.bottom_sheet.choose_database.DatabasesExistBottomSheet
import com.infix.navicatlite.ui.bottom_sheet.for_create_table.ChooseDbForTableBottomSheet
import com.infix.navicatlite.ui.screen_database.DatabaseFragment
import com.infix.navicatlite.ui.screen_table.create.CreateTableFragment
import kotlin.getValue

class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private val homeViewModel: HomeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setEvent()
        observeHomeVM()
    }

    private fun observeHomeVM() {
        homeViewModel.navigateScreen.observe(viewLifecycleOwner) {screenNavigateEnum ->
            if(screenNavigateEnum == null) return@observe
            goToScreenByOption(screenNavigateEnum)
            homeViewModel.setNavigateScreenState(null)
        }
    }

    private fun setEvent() {
        //db
        binding.btnGoToScreenDb.setOnClickListener{goToDatabaseScreen()}
        //create table
        binding.btnCreateTable.setOnClickListener { ChooseDbForTableBottomSheet().show(requireActivity().supportFragmentManager, null) }
        //handle with tables
        binding.btnHandleTables.setOnClickListener {
            DatabasesExistBottomSheet()
                .show(requireActivity().supportFragmentManager, null)
        }
    }

    private fun goToScreenByOption(enum: ScreenNavigateEnum) {
        when(enum) {
            ScreenNavigateEnum.CREATE_TABLE_SCREEN -> goToCreateTableScreen()
        }
    }

    private fun goToCreateTableScreen() {
        val transaction = requireActivity().supportFragmentManager.beginTransaction()
        transaction.replace(
            R.id.fcv_main,
            CreateTableFragment()
        )
        transaction.addToBackStack(null)

        transaction.commit()
    }

    private fun goToDatabaseScreen() {
        val transaction = requireActivity().supportFragmentManager.beginTransaction()
        transaction.replace(
            R.id.fcv_main,
            DatabaseFragment()
        )
        transaction.addToBackStack(null)

        transaction.commit()
    }
}