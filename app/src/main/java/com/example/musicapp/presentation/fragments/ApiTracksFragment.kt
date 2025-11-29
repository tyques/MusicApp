package com.example.musicapp.presentation.fragments

import android.os.Bundle
import android.view.View
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.musicapp.R
import com.example.musicapp.databinding.FragmentTrackListBinding
import com.example.musicapp.presentation.adapter.TrackAdapter
import com.example.musicapp.presentation.viewmodel.MusicViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ApiTracksFragment : Fragment(R.layout.fragment_track_list) {

    private val viewModel: MusicViewModel by activityViewModels()
    private lateinit var binding: FragmentTrackListBinding
    private lateinit var adapter: TrackAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentTrackListBinding.bind(view)

        adapter = TrackAdapter { track ->
            viewModel.playTrack(track, adapter.currentList)
            findNavController().navigate(R.id.action_global_playerFragment)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        binding.etSearch.addTextChangedListener { text ->
            viewModel.searchApi(text.toString())
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.apiTracks.collectLatest { tracks ->
                adapter.submitList(tracks)
            }
        }
    }
}