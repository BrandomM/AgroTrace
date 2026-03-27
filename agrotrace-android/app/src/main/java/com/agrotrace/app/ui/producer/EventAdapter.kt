package com.agrotrace.app.ui.producer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.agrotrace.app.data.models.EventModel
import com.agrotrace.app.databinding.ItemEventBinding
import com.agrotrace.app.utils.toReadableDate

/**
 * Adapter para la lista de eventos de trazabilidad en el detalle del lote.
 * Reutilizado también en la vista de trazabilidad del consumidor.
 */
class EventAdapter : ListAdapter<EventModel, EventAdapter.EventViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class EventViewHolder(private val binding: ItemEventBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(event: EventModel) {
            binding.tvEventLabel.text = event.eventLabel ?: event.eventType
            binding.tvEventDate.text = event.timestamp.toReadableDate()
            binding.tvEventDescription.text = event.description ?: "Sin descripción"
            binding.tvEventLocation.text = event.location ?: "Sin ubicación"
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<EventModel>() {
        override fun areItemsTheSame(a: EventModel, b: EventModel) = a.id == b.id
        override fun areContentsTheSame(a: EventModel, b: EventModel) = a == b
    }
}
