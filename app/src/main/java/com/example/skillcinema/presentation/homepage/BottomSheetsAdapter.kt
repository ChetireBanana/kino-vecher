package com.example.skillcinema.presentation.homepage

import android.annotation.SuppressLint
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter

import androidx.recyclerview.widget.RecyclerView
import com.example.skillcinema.databinding.ItemBottomSheetBinding

class BottomSheetsAdapter: RecyclerView.Adapter<BottomSheetViewHolder>() {
    private var data: List<String> = emptyList()

    @SuppressLint("NotifyDataSetChanged")
   fun setData(data: List<String>) {
       Log.d("setData", data.toString())
        this.data = data
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BottomSheetViewHolder {
        return BottomSheetViewHolder(
            ItemBottomSheetBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int = data.size


    override fun onBindViewHolder(holder: BottomSheetViewHolder, position: Int) {
        val item = data[position]
        holder.binding.message.text = item
    }
}

class BottomSheetViewHolder(val binding: ItemBottomSheetBinding) : RecyclerView.ViewHolder(binding.root)