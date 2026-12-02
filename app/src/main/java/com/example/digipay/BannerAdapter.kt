
package com.example.digipay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class BannerItem(
    val title: String,
    val description: String,
    val action: String,
    val background: Int
)

class BannerAdapter(
    private val bannerList: List<BannerItem>
) : RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

    class BannerViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val container: FrameLayout =
            itemView.findViewById(R.id.bannerContainer)

        val title: TextView =
            itemView.findViewById(R.id.tvBannerTitle)

        val description: TextView =
            itemView.findViewById(R.id.tvBannerDescription)

        val action: TextView =
            itemView.findViewById(R.id.tvBannerAction)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BannerViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_banner, parent, false)

        return BannerViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: BannerViewHolder,
        position: Int
    ) {
        val banner = bannerList[position]

        holder.title.text = banner.title
        holder.description.text = banner.description
        holder.action.text = banner.action

        holder.container.setBackgroundResource(banner.background)
    }

    override fun getItemCount(): Int {
        return bannerList.size
    }
}
