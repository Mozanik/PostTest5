package com.naya.post5

import android.view.ViewGroup
import android.view.inputmethod.InputBinding
import androidx.recyclerview.widget.RecyclerView
import com.naya.post5.databinding.ItemStatusBinding
import android.view.LayoutInflater

class StatusAdaptor(private val status: List<Status>) :
    RecyclerView.Adapter<StatusAdaptor.ViewHolder>() {

    inner class ViewHolder(val binding: ItemStatusBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStatusBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = status[position]
        holder.binding.tvUsername.text = item.username
        holder.binding.imgProfile.setImageResource(item.imageRes)
    }

    override fun getItemCount(): Int = status.size

}