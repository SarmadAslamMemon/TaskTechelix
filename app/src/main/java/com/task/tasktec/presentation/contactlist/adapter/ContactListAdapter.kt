package com.task.tasktec.presentation.contactlist.adapter

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.task.tasktec.databinding.ItemContactBinding
import com.task.tasktec.presentation.model.ContactUiModel

class ContactListAdapter : ListAdapter<ContactUiModel, ContactListAdapter.ContactViewHolder>(ContactDiffCallback) {

    private val placeholder = ColorDrawable(Color.parseColor("#E0E0E0"))

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long = getItem(position).id.hashCode().toLong()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val binding = ItemContactBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        holder.bind(getItem(position), placeholder)
    }

    override fun onViewRecycled(holder: ContactViewHolder) {
        super.onViewRecycled(holder)
        holder.clearImage()
    }

    class ContactViewHolder(
        private val binding: ItemContactBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(contact: ContactUiModel, placeholder: ColorDrawable) {
            binding.contactName.text = contact.name
            Glide.with(itemView)
                .load(contact.imageUrl)
                .circleCrop()
                .placeholder(placeholder)
                .into(binding.contactImage)
        }

        fun clearImage() {
            Glide.with(itemView).clear(binding.contactImage)
        }
    }

    companion object ContactDiffCallback : DiffUtil.ItemCallback<ContactUiModel>() {
        override fun areItemsTheSame(oldItem: ContactUiModel, newItem: ContactUiModel): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ContactUiModel, newItem: ContactUiModel): Boolean {
            return oldItem == newItem
        }
    }
}
