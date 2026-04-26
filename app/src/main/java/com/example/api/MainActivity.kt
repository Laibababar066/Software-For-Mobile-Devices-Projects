package com.example.api

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class MainActivity : AppCompatActivity() {

    private lateinit var postInput: EditText
    private lateinit var addBtn: Button
    private lateinit var recyclerView: RecyclerView

    private lateinit var adapter: PostAdapter
    private val postList = mutableListOf<Post>()

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        postInput = findViewById(R.id.postInput)
        addBtn = findViewById(R.id.addBtn)
        recyclerView = findViewById(R.id.recyclerView)

        // Setup Adapter
        adapter = PostAdapter(
            postList,
            onEdit = { /* Add edit logic if needed */ },
            onDelete = { post -> deletePost(post) },
            onLike = { post -> likePost(post) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Start listening for posts in real-time
        loadPosts()

        // ➕ Add Post Button logic
        addBtn.setOnClickListener {
            val text = postInput.text.toString().trim()

            if (text.isEmpty()) {
                Toast.makeText(this, "Write something first 💕", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val docRef = db.collection("posts").document()

            val postMap = hashMapOf(
                "id" to docRef.id,
                "text" to text,
                "likes" to 0,
                "timestamp" to System.currentTimeMillis()
            )

            docRef.set(postMap)
                .addOnSuccessListener {
                    postInput.text.clear()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun loadPosts() {
        db.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(this, "Connection Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    postList.clear()
                    for (doc in snapshot.documents) {
                        val post = doc.toObject(Post::class.java)
                        if (post != null) {
                            postList.add(post)
                        }
                    }
                    adapter.notifyDataSetChanged()
                }
            }
    }

    private fun deletePost(post: Post) {
        if (post.id.isNotEmpty()) {
            db.collection("posts").document(post.id).delete()
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Delete failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun likePost(post: Post) {
        if (post.id.isNotEmpty()) {
            db.collection("posts").document(post.id)
                .update("likes", post.likes + 1)
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Like failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
