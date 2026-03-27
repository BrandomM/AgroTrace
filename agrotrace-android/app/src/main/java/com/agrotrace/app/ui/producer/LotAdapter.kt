package com.agrotrace.app.ui.producer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.agrotrace.app.data.models.LotModel
import com.agrotrace.app.databinding.ItemLotBinding
import com.agrotrace.app.utils.toReadableDate

/**
 * Adapter del RecyclerView de lotes en el dashboard del productor.
 */
class LotAdapter(
    private val onItemClick: (LotModel) -> Unit
) : ListAdapter<LotModel, LotAdapter.LotViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LotViewHolder {
        val binding = ItemLotBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LotViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LotViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LotViewHolder(private val binding: ItemLotBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(lot: LotModel) {
            binding.tvLotName.text = lot.name
            binding.tvLotId.text = "ID: ${lot.lotId.take(8)}..."
            binding.tvLotLocation.text = lot.location ?: "Sin ubicación"
            binding.tvLotDate.text = lot.createdAt.toReadableDate()
            binding.tvEventCount.text = "${lot.events?.size ?: 0} eventos"
            binding.root.setOnClickListener { onItemClick(lot) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<LotModel>() {
        override fun areItemsTheSame(a: LotModel, b: LotModel) = a.lotId == b.lotId
        override fun areContentsTheSame(a: LotModel, b: LotModel) = a == b
    }
}
