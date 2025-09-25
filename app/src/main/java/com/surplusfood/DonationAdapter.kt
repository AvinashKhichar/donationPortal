package com.surplusfood

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.surplusfood.data.Donation

class DonationAdapter(
    private val userType: UserType,
    private val listener: OnDonationClickListener
) : RecyclerView.Adapter<DonationAdapter.DonationViewHolder>() {

    private var donations = listOf<Donation>()

    enum class UserType {
        ADMIN, DONOR
    }

    interface OnDonationClickListener {
        fun onItemClick(donation: Donation)
        fun onApproveClick(donation: Donation)
        fun onRejectClick(donation: Donation)
    }

    fun submitList(list: List<Donation>) {
        donations = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonationViewHolder {
        val layoutId = if (viewType == VIEW_TYPE_PENDING) R.layout.pending_card else R.layout.approved_card
        val view = LayoutInflater.from(parent.context).inflate(layoutId, parent, false)
        return DonationViewHolder(view)
    }

    override fun onBindViewHolder(holder: DonationViewHolder, position: Int) {
        holder.bind(donations[position])
    }

    override fun getItemCount(): Int = donations.size

    override fun getItemViewType(position: Int): Int {
        return if (donations[position].state == "pending") VIEW_TYPE_PENDING else VIEW_TYPE_APPROVED
    }

    inner class DonationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val foodName: TextView = itemView.findViewById(R.id.tv_request_name)
        private val location: TextView = itemView.findViewById(R.id.tv_location_value)
        private val actionButtonsContainer: View? = itemView.findViewById(R.id.action_buttons_container)
        private val approveButton: Button? = itemView.findViewById(R.id.btn_approve)
        private val rejectButton: Button? = itemView.findViewById(R.id.btn_reject)

        init {
            itemView.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    listener.onItemClick(donations[adapterPosition])
                }
            }
        }

        fun bind(donation: Donation) {
            foodName.text = donation.name
            location.text = donation.location

            if (getItemViewType() == VIEW_TYPE_PENDING) {
                if (userType == UserType.ADMIN) {
                    actionButtonsContainer?.visibility = View.VISIBLE
                    approveButton?.setOnClickListener { listener.onApproveClick(donation) }
                    rejectButton?.setOnClickListener { listener.onRejectClick(donation) }
                } else {
                    // For Donors, hide the action buttons on pending items
                    actionButtonsContainer?.visibility = View.GONE
                }
            }
        }
    }

    companion object {
        private const val VIEW_TYPE_PENDING = 1
        private const val VIEW_TYPE_APPROVED = 2
    }
}
