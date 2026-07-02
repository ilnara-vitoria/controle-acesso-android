package com.example.controleacesso.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.controleacesso.R
import com.example.controleacesso.data.model.AccessRecord
import com.example.controleacesso.util.AccessFormatters

class AccessRecordAdapter(
    private val onOpenRecordClick: ((AccessRecord) -> Unit)? = null
) : RecyclerView.Adapter<AccessRecordAdapter.AccessRecordViewHolder>() {
    private val records = mutableListOf<AccessRecord>()

    fun submitList(items: List<AccessRecord>) {
        val diffResult = DiffUtil.calculateDiff(AccessRecordDiffCallback(records, items))
        records.clear()
        records.addAll(items)
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AccessRecordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_access_record, parent, false)
        return AccessRecordViewHolder(view)
    }

    override fun onBindViewHolder(holder: AccessRecordViewHolder, position: Int) {
        holder.bind(records[position], onOpenRecordClick)
    }

    override fun getItemCount(): Int = records.size

    class AccessRecordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivFoto: ImageView = itemView.findViewById(R.id.ivFotoPessoa)
        private val tvNome: TextView = itemView.findViewById(R.id.tvItemNome)
        private val tvDocumento: TextView = itemView.findViewById(R.id.tvItemDocumento)
        private val tvDestino: TextView = itemView.findViewById(R.id.tvItemDestino)
        private val tvEntrada: TextView = itemView.findViewById(R.id.tvItemEntrada)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvItemStatus)
        private val tvAlerta: TextView = itemView.findViewById(R.id.tvItemAlerta)

        fun bind(record: AccessRecord, onOpenRecordClick: ((AccessRecord) -> Unit)?) {
            val context = itemView.context
            tvNome.text = context.getString(
                R.string.record_name_type,
                record.nome,
                record.tipoPessoa
            )
            tvDocumento.text = context.getString(R.string.record_document, record.documento)
            tvDestino.text = context.getString(R.string.record_sector, record.setorDestino)
            tvEntrada.text = context.getString(
                R.string.record_entry,
                AccessFormatters.dateTime(record.entradaEm)
            )
            tvStatus.text = context.getString(
                R.string.record_status_duration,
                AccessFormatters.status(record),
                AccessFormatters.elapsedTime(record.entradaEm, record.saidaEm)
            )

            val overLimit = AccessFormatters.isOverLimit(record)
            tvAlerta.isVisible = overLimit
            tvAlerta.text = context.getString(R.string.record_over_limit)
            itemView.setBackgroundResource(
                if (overLimit) R.drawable.bg_record_alert else R.drawable.bg_record_item
            )

            if (record.fotoUri.isNullOrBlank()) {
                ivFoto.setImageResource(R.drawable.ic_person_placeholder)
            } else {
                ivFoto.setImageURI(record.fotoUri.toUri())
            }

            val canClose = record.saidaEm == null && onOpenRecordClick != null
            itemView.isClickable = canClose
            itemView.isFocusable = canClose
            itemView.contentDescription = if (canClose) {
                context.getString(R.string.record_click_to_exit, record.nome)
            } else {
                context.getString(R.string.record_history_description, record.nome)
            }
            itemView.setOnClickListener {
                if (canClose) {
                    onOpenRecordClick?.invoke(record)
                }
            }
        }
    }

    private class AccessRecordDiffCallback(
        private val oldItems: List<AccessRecord>,
        private val newItems: List<AccessRecord>
    ) : DiffUtil.Callback() {
        override fun getOldListSize(): Int = oldItems.size

        override fun getNewListSize(): Int = newItems.size

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldItems[oldItemPosition].id == newItems[newItemPosition].id
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldItems[oldItemPosition] == newItems[newItemPosition]
        }
    }
}
