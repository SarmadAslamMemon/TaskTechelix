package com.task.tasktec.presentation.contactlist.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.task.tasktec.databinding.ItemClassRosterBinding
import com.task.tasktec.presentation.model.ClassRosterUiModel

class ClassRosterAdapter(
    private val viewPool: RecyclerView.RecycledViewPool,
    private val prefetchCount: Int = 5
) : ListAdapter<ClassRosterUiModel, ClassRosterAdapter.ClassRosterViewHolder>(ClassRosterDiffCallback) {

    init {
        setHasStableIds(true)
        viewPool.setMaxRecycledViews(0, 10)
    }

    override fun getItemId(position: Int): Long = getItem(position).attendeeId.hashCode().toLong()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClassRosterViewHolder {
        val binding = ItemClassRosterBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ClassRosterViewHolder(binding, viewPool, prefetchCount)
    }

    override fun onBindViewHolder(holder: ClassRosterViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onViewRecycled(holder: ClassRosterViewHolder) {
        super.onViewRecycled(holder)
        holder.clearContacts()
    }

    class ClassRosterViewHolder(
        private val binding: ItemClassRosterBinding,
        viewPool: RecyclerView.RecycledViewPool,
        prefetchCount: Int
    ) : RecyclerView.ViewHolder(binding.root) {

        private val contactAdapter = ContactListAdapter()

        init {
            binding.childRecyclerView.apply {
                val lm = LinearLayoutManager(
                    binding.root.context,
                    LinearLayoutManager.HORIZONTAL,
                    false
                ).also { it.initialPrefetchItemCount = prefetchCount }
                layoutManager = lm
                adapter = contactAdapter
                setRecycledViewPool(viewPool)
                isNestedScrollingEnabled = false
                setItemViewCacheSize(8)
            }
        }

        fun bind(item: ClassRosterUiModel) {
            binding.title.text = item.name
            binding.time.text = item.formattedTime
            contactAdapter.submitList(item.contacts)
        }

        fun clearContacts() {
            contactAdapter.submitList(null)
        }
    }

    companion object ClassRosterDiffCallback : DiffUtil.ItemCallback<ClassRosterUiModel>() {
        override fun areItemsTheSame(oldItem: ClassRosterUiModel, newItem: ClassRosterUiModel): Boolean {
            return oldItem.attendeeId == newItem.attendeeId
        }

        override fun areContentsTheSame(oldItem: ClassRosterUiModel, newItem: ClassRosterUiModel): Boolean {
            return oldItem == newItem
        }
    }
}
