package com.hlt.videomaker.aiart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.hlt.videomaker.R

class AiArtAdapter(
    private val styles: List<ArtStyleItem>,
    private val onItemClick: (ArtStyleItem) -> Unit
) : RecyclerView.Adapter<AiArtAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val styleCover: ImageView = view.findViewById(R.id.style_cover)
        val styleName: TextView = view.findViewById(R.id.style_name)
        val styleDimensions: TextView = view.findViewById(R.id.style_dimensions)
        val vipBadge: TextView = view.findViewById(R.id.vip_badge)
        val adsBadge: TextView = view.findViewById(R.id.ads_badge)
        val rootView: View = view.findViewById(R.id.root_view)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_art_gallery, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val style = styles[position]
        holder.styleName.text = style.name
        
        // Formulate standard layout aspect ratio / dimensions indicator
        val ratioText = if (style.width != null && style.height != null) {
            "${style.width}:${style.height} Size"
        } else {
            "3:4 Ratio"
        }
        holder.styleDimensions.text = ratioText

        // Handle badges based on unlock type
        when (style.unlockType) {
            "Pro", "LimitPro" -> {
                holder.vipBadge.visibility = View.VISIBLE
                holder.adsBadge.visibility = View.GONE
            }
            "Ad" -> {
                holder.vipBadge.visibility = View.GONE
                holder.adsBadge.visibility = View.VISIBLE
            }
            else -> {
                holder.vipBadge.visibility = View.GONE
                holder.adsBadge.visibility = View.GONE
            }
        }

        // Load the style cover image from the correct CDN URL used by InShot!
        val cdnUrl = "https://inshot.cc/VideoGuru/AiArt/${style.styleCoverFilePath}"
        com.bumptech.glide.Glide.with(holder.itemView.context)
            .load(cdnUrl)
            .placeholder(R.drawable.icon_sub_ai_art)
            .error(R.drawable.icon_sub_ai_art)
            .into(holder.styleCover)

        // Handle item click flow
        holder.rootView.setOnClickListener {
            onItemClick(style)
        }
    }

    override fun getItemCount(): Int = styles.size
}