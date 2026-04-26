package com.example.api

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PostAdapter(
    private val list: MutableList<Post>,
    private val onEdit: (Post) -> Unit,
    private val onDelete: (Post) -> Unit,
    private val onLike: (Post) -> Unit
) : RecyclerView.Adapter<PostAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(R.id.postText)
        val editBtn: Button = view.findViewById(R.id.editBtn)
        val deleteBtn: Button = view.findViewById(R.id.deleteBtn)
        val likeBtn = view.findViewById<Button>(R.id.likeBtn)
        val likeCount = view.findViewById<TextView>(R.id.likeCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.post_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val post = list[position]
        holder.text.text = post.text
        holder.likeCount.text = "${post.likes} likes"

        holder.likeBtn.setOnClickListener {
            onLike(post)
        }

        holder.editBtn.setOnClickListener {
            onEdit(post)
        }

        holder.deleteBtn.setOnClickListener {
            onDelete(post)
        }
    }
}
