package com.example.icewarp.ui.channel

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.icewarp.R
import com.example.icewarp.data.model.Channel


class ChannelAdapter(
    private var list: List<Channel>
) : RecyclerView.Adapter<ChannelAdapter.ChannelViewHolder>() {

    inner class ChannelViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvChannelName)
        val desc: TextView = view.findViewById(R.id.tvChannelDesc)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChannelViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_channel, parent, false)
        return ChannelViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChannelViewHolder, position: Int) {
        val channel = list[position]
        holder.name.text = channel.name
        holder.desc.text = channel.groupFolderName ?: "Channel"
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<Channel>) {
        list = newList
        notifyDataSetChanged()
    }
}


