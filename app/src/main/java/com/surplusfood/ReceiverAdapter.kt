// In file: com/surplusfood/adapter/ReceiverAdapter.kt

package com.surplusfood.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.surplusfood.R
import com.surplusfood.data.Donation

class ReceiverAdapter(
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<ReceiverAdapter.ReceiverViewHolder>() {

    private var availableItems = listOf<Donation>()

    interface OnItemClickListener {
        fun onItemClick(donationId: String)
    }

    fun submitList(list: List<Donation>) {
        availableItems = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReceiverViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.receiver_item, parent, false)
        return ReceiverViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReceiverViewHolder, position: Int) {
        holder.bind(availableItems[position])
    }

    override fun getItemCount(): Int = availableItems.size

    inner class ReceiverViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val foodName: TextView = itemView.findViewById(R.id.tv_request_name)
        private val location: TextView = itemView.findViewById(R.id.tv_location_value)

        init {
            itemView.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    listener.onItemClick(availableItems[adapterPosition].id)
                }
            }
        }

        fun bind(donation: Donation) {
            foodName.text = donation.name
            location.text = donation.location
        }
    }
}