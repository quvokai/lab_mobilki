package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import androidx.fragment.app.Fragment

class AuthorsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_authors, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val listView = view.findViewById<ListView>(R.id.listViewAuthors)

        val names = resources.getStringArray(R.array.authors_names)
        val photos = resources.getStringArray(R.array.authors_photos)

        val authors = names.mapIndexed { index, name ->
            Author(name, photos.getOrElse(index) { "author1" })
        }

        listView.adapter = AuthorAdapter(requireContext(), authors)
    }
}