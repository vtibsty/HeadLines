package com.heima.headlines.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.heima.headlines.R

class ChannelBarAdapter(
    private val channelList: MutableList<String>,
    private var selectedPos: Int,
    private val onChannelClick: (String) -> Unit // 点击频道的回调
) : RecyclerView.Adapter<ChannelBarAdapter.TagViewHolder>(){

    // ViewHolder：绑定频道标签
    inner class TagViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTag: TextView = itemView.findViewById(R.id.tv_channel_name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TagViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_channel_tag, parent, false)
        return TagViewHolder(view)
    }

    override fun onBindViewHolder(holder: TagViewHolder, position: Int) {
        val channel = channelList[position]
        holder.tvTag.text = channel

        // 选中态：橙色文字+下划线；默认态：深灰文字
        if (position == selectedPos) {
            holder.tvTag.setTextColor(holder.itemView.resources.getColor(R.color.color_ff7f24))
            holder.tvTag.setBackgroundResource(R.drawable.bg_channel_selected)
        } else {
            holder.tvTag.setTextColor(holder.itemView.resources.getColor(R.color.color_333333))
            holder.tvTag.setBackgroundResource(android.R.color.transparent)
        }

        // 点击事件：切换选中态 + 触发内容加载
        holder.itemView.setOnClickListener {
            if(selectedPos != position){
                val oldPos = selectedPos
                selectedPos = position
                notifyItemChanged(oldPos) // 刷新旧选中项
                notifyItemChanged(position) // 刷新新选中项
                onChannelClick(channel) // 通知加载对应内容
                // 自动滚动到选中频道，避免遮挡
                (holder.itemView.parent as RecyclerView).scrollToPosition(position)
            }
        }
    }

    override fun getItemCount() = channelList.size

    // 更新频道列表（编辑频道后调用）
    fun updateChannels(newChannels: List<String>, newSelectedPos: Int = 0) {
        channelList.clear()
        channelList.addAll(newChannels)
        selectedPos = newSelectedPos
        notifyDataSetChanged()
    }
}