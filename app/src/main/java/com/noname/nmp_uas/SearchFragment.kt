package com.noname.nmp_uas

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SearchFragment : Fragment() {

    private var query: String = ""
    private var selectedGenre: String = HomeData.ALL_GENRES
    private lateinit var resultAdapter: SongRowAdapter
    private lateinit var recGenres: RecyclerView
    private lateinit var txtResultInfo: TextView
    private lateinit var txtEmpty: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val edtSearch = view.findViewById<EditText>(R.id.edtSearch)
        recGenres = view.findViewById(R.id.recGenres)
        val recResults = view.findViewById<RecyclerView>(R.id.recResults)
        txtResultInfo = view.findViewById(R.id.txtResultInfo)
        txtEmpty = view.findViewById(R.id.txtEmpty)

        val lmGenres = LinearLayoutManager(requireContext())
        lmGenres.orientation = LinearLayoutManager.HORIZONTAL
        recGenres.layoutManager = lmGenres

        recResults.layoutManager = LinearLayoutManager(requireContext())
        resultAdapter = SongRowAdapter(ArrayList())
        recResults.adapter = resultAdapter

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                query = s?.toString() ?: ""
                refreshResults()
            }
        })

        if (HomeData.allSongs().isEmpty()) {
            HomeData.loadFromServer(requireContext()) {
                if (!isAdded) return@loadFromServer
                setupGenreAdapter()
                refreshResults()
            }
        } else {
            setupGenreAdapter()
            refreshResults()
        }
    }

    private fun setupGenreAdapter() {
        recGenres.adapter = GenreAdapter(HomeData.genres(), selectedGenre) { genre ->
            selectedGenre = genre
            refreshResults()
        }
    }

    private fun refreshResults() {
        val results = HomeData.search(query, selectedGenre)
        resultAdapter.submit(results)
        txtResultInfo.text = getString(R.string.search_result_count, results.size)
        txtEmpty.visibility = if (results.isEmpty()) View.VISIBLE else View.GONE
    }
}