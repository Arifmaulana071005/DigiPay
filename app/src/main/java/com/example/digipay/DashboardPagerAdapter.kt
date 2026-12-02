
package com.example.digipay

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class DashboardPagerAdapter(
    activity: FragmentActivity
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {

        return when (position) {

            0 -> TransaksiFragment()

            1 -> MenuAgenFragment()

            2 -> PanduanFragment()

            else -> TransaksiFragment()
        }
    }
}
