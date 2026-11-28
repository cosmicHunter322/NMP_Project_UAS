package com.noname.nmp_uas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeShellFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home_shell, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val bottomNav = view.findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { showTab(HomeFragment()); true }
                R.id.nav_search -> { showTab(SearchFragment()); true }
                R.id.nav_library -> { showTab(LibraryFragment()); true }
                else -> false
            }
        }

        // Pertama kali dibuka: tampilkan tab Home
        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_home
        }
    }

    private fun showTab(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(R.id.shellContainer, fragment)
            .commit()
    }
}
