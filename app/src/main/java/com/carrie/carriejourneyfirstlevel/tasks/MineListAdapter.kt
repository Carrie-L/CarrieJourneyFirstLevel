package com.carrie.carriejourneyfirstlevel.tasks

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class MineListAdapter : RecyclerView.Adapter<MineListAdapter.MineViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup,
                                    viewType: Int): MineViewHolder {
        val view = LayoutInflater.from()
    }

    override fun onBindViewHolder(p0: MineViewHolder, p1: Int) {
        TODO("Not yet implemented")
    }

    override fun getItemCount(): Int {
        TODO("Not yet implemented")
    }


    inner class MineViewHolder(itemView:View) : RecyclerView.ViewHolder(itemView) {

    }
}