package com.carrie.carriejourneyfirstlevel.adapter

import android.graphics.Canvas
import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.DiffUtil.Callback
import androidx.recyclerview.widget.DiffUtil.DiffResult.NO_POSITION
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.ListUpdateCallback
import androidx.recyclerview.widget.RecyclerView
import com.carrie.carriejourneyfirstlevel.Apartment
import com.carrie.carriejourneyfirstlevel.R
import com.carrie.carriejourneyfirstlevel.adapter.ApartmentAdapter.ApartmentViewHolder

class ApartmentAdapter(private val onItemClick:(Apartment) -> Unit) :
    ListAdapter<Apartment, ApartmentViewHolder>(ApartmentDiffCallback) {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApartmentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_apartment, parent, false)
        return ApartmentViewHolder(view)
    }

    override fun onBindViewHolder(vh: ApartmentViewHolder, pos: Int) {
        val entity = getItem(pos)
        vh.name.text = entity.name
        vh.rent.text = "${entity.rent / 10000}万円"
        vh.minutes.text = "徒步${entity.minutes}分"
    }


    inner class ApartmentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name = itemView.findViewById<TextView>(R.id.tv_name)
        val rent = itemView.findViewById<TextView>(R.id.tv_rent)
        val minutes = itemView.findViewById<TextView>(R.id.tv_station)

        init {
            itemView.setOnClickListener {
                val pos = bindingAdapterPosition
                if(pos != RecyclerView.NO_POSITION){
                    onItemClick.invoke(getItem(pos))
                }
            }
        }

    }

    object  ApartmentDiffCallback: DiffUtil.ItemCallback<Apartment>(){
        override fun areItemsTheSame(p0: Apartment,
                                     p1: Apartment): Boolean {
            return p0.id == p1.id
        }

        override fun areContentsTheSame(p0: Apartment,
                                        p1: Apartment): Boolean {
            return p0 == p1
        }
    }




}

