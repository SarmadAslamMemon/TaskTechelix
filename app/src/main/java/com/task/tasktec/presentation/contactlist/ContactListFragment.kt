package com.task.tasktec.presentation.contactlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.task.tasktec.R
import com.task.tasktec.databinding.FragmentContactListBinding
import com.task.tasktec.presentation.contactlist.adapter.ClassRosterAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ContactListFragment : Fragment() {

    private var _binding: FragmentContactListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ContactListViewModel by viewModels()
    private val viewPool = RecyclerView.RecycledViewPool()
    private lateinit var rosterAdapter: ClassRosterAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        setupSwitch()
        observeViewModel()
    }

    private fun setupSwitch() {
        applyHeaderColor(isOn = binding.instructorSwitch.isChecked, animate = false)
        binding.instructorSwitch.setOnCheckedChangeListener { isChecked ->
            applyHeaderColor(isOn = isChecked, animate = true)
        }
    }

    private fun applyHeaderColor(isOn: Boolean, animate: Boolean) {
        val colorOff = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.white)
        val colorOn  = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.header_instructor_on)
        val targetColor = if (isOn) colorOn else colorOff

        if (!animate) {
            binding.headerContainer.setBackgroundColor(targetColor)
            return
        }

        val currentColor = (binding.headerContainer.background as? android.graphics.drawable.ColorDrawable)
            ?.color ?: colorOff

        android.animation.ValueAnimator.ofObject(
            android.animation.ArgbEvaluator(),
            currentColor,
            targetColor
        ).apply {
            duration = 300L
            addUpdateListener { animator ->
                binding.headerContainer.setBackgroundColor(animator.animatedValue as Int)
            }
            start()
        }
    }

    private fun setupRecyclerView() {
        val spanCount = resources.getInteger(R.integer.roster_span_count)
        val prefetchCount = resources.getInteger(R.integer.contact_prefetch_count)
        rosterAdapter = ClassRosterAdapter(viewPool, prefetchCount)
        binding.rvClassRoster.apply {
            layoutManager = GridLayoutManager(context, spanCount).also {
                it.recycleChildrenOnDetach = true
            }
            adapter = rosterAdapter
            setHasFixedSize(true)
            setItemViewCacheSize(4)
        }
    }

    private fun setupSearch() {
        binding.etSearch.doOnTextChanged { text, _, _, _ ->
            viewModel.search(text.toString())
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    binding.rvClassRoster.visibility = if (state.isLoading) View.GONE else View.VISIBLE
                    when {
                        state.isLoading -> Unit
                        state.error != null -> Toast.makeText(context, state.error, Toast.LENGTH_SHORT).show()
                        else -> rosterAdapter.submitList(state.rosters)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvClassRoster.adapter = null
        _binding = null
    }
}
