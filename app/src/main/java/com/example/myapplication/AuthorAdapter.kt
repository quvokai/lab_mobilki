package com.example.myapplication

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView

class AuthorAdapter(
    private val context: Context,
    private val authors: List<Author>
) : BaseAdapter() {

    override fun getCount(): Int = authors.size

    override fun getItem(position: Int): Any = authors[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_author, parent, false)

        val author = authors[position]

        val tvName = view.findViewById<TextView>(R.id.tvAuthorName)
        val ivPhoto = view.findViewById<ImageView>(R.id.ivAuthorPhoto)

        tvName.text = author.name

        val imageResId = context.resources.getIdentifier(
            author.photoResName, "drawable", context.packageName
        )
        if (imageResId != 0) {
            ivPhoto.setImageResource(imageResId)
        }

        return view
    }
}