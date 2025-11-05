package com.example.post5_2300018253
import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.post5_2300018253.databinding.ItemPostBinding


class PostAdapter(
    private val context: Context,
    private var postList: MutableList<Post>,
    private val listener: OnPostMenuClickListener
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    interface OnPostMenuClickListener {
        fun onEditClicked(position: Int, post: Post)
        fun onDeleteClicked(position: Int, post: Post)
    }

    inner class PostViewHolder(val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: Post) {
            binding.tvPostUsername.text = post.username
            binding.tvPostCaption.text = post.caption

            binding.ivPostProfile.setImageResource(post.profileImage)

            when (post.postImage) {
                is Int -> {
                    Glide.with(context)
                        .load(post.postImage as Int)
                        .into(binding.ivPostImage)
                }
                is Uri -> {
                    Glide.with(context)
                        .load(post.postImage as Uri)
                        .into(binding.ivPostImage)
                }
            }

            binding.ivPostMenu.setOnClickListener { view ->
                val currentPosition = bindingAdapterPosition
                if (currentPosition != RecyclerView.NO_POSITION) {
                    showPopupMenu(view, currentPosition, post)
                }
            }
        }
    }

    private fun showPopupMenu(view: View, position: Int, post: Post) {
        val popupMenu = PopupMenu(context, view)
        popupMenu.menu.add("Edit")
        popupMenu.menu.add("Hapus")

        popupMenu.setOnMenuItemClickListener { menuItem ->
            when (menuItem.title) {
                "Edit" -> {
                    listener.onEditClicked(position, post)
                    true
                }
                "Hapus" -> {
                    listener.onDeleteClicked(position, post)
                    true
                }
                else -> false
            }
        }
        popupMenu.show()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun getItemCount(): Int = postList.size

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(postList[position])
    }

    fun addPost(post: Post) {
        postList.add(0, post)
        notifyItemInserted(0)
    }

    fun updatePost(position: Int, updatedPost: Post) {
        postList[position] = updatedPost
        notifyItemChanged(position)
    }

    fun deletePost(position: Int) {
        postList.removeAt(position)
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, postList.size)
    }
}