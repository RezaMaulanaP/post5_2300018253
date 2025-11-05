package com.example.post5_2300018253

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.post5_2300018253.databinding.ActivityMainBinding
import com.example.post5_2300018253.databinding.DialogAddPostBinding

class MainActivity : AppCompatActivity(), PostAdapter.OnPostMenuClickListener {

    private lateinit var binding: ActivityMainBinding
    private val storyList = mutableListOf<Story>()
    private val postList = mutableListOf<Post>()

    private lateinit var storyAdapter: StoryAdapter
    private lateinit var postAdapter: PostAdapter

    private var selectedImageUri: Uri? = null
    private var dialogPostImagePreview: ImageView? = null

    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                dialogPostImagePreview?.let { imageView ->
                    imageView.setImageURI(it)
                    imageView.visibility = View.VISIBLE
                }
            }
        }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupData()
        setupRecyclerViews()
        setupClickListeners()
    }

    private fun setupData() {
        storyList.add(Story("leclerc", R.drawable.leclerc))
        storyList.add(Story("lewis", R.drawable.lewis))
        storyList.add(Story("max", R.drawable.max))
        storyList.add(Story("rossi", R.drawable.rossi))
        storyList.add(Story("schumacher", R.drawable.schumacher))
        storyList.add(Story("stoner", R.drawable.stoner))
        storyList.add(Story("vettel", R.drawable.vettel))

        postList.add(
            Post(
                "leclerc", R.drawable.leclerc,
                R.drawable.free_practice, "Free Practice"
            )
        )
        postList.add(
            Post(
                "lewis", R.drawable.rossi,
                R.drawable.podium_rossi, "1st Podium!"
            )
        )
        postList.add(
            Post(
                "max", R.drawable.lewis,
                R.drawable.holiday, "Holiday Time"
            )
        )
    }

    private fun setupRecyclerViews() {
        storyAdapter = StoryAdapter(storyList)
        binding.rvStories.apply {
            adapter = storyAdapter
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
        }

        postAdapter = PostAdapter(this, postList, this) // 'this' sebagai listener
        binding.rvPosts.apply {
            adapter = postAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun setupClickListeners() {
        binding.fabAdd.setOnClickListener {
            showAddPostDialog()
        }
    }

    private fun showAddPostDialog() {
        val dialogBinding = DialogAddPostBinding.inflate(layoutInflater)

        selectedImageUri = null
        dialogPostImagePreview = dialogBinding.ivPostPreview

        val builder = AlertDialog.Builder(this)
        builder.setView(dialogBinding.root)


        dialogBinding.btnAddImage.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        builder.setPositiveButton("Simpan", null)
        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }

        val dialog = builder.create()
        dialog.setOnShowListener {
            val saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            saveButton.setOnClickListener {
                val username = dialogBinding.etUsername.text.toString().trim()
                val caption = dialogBinding.etCaption.text.toString().trim()

                if (username.isEmpty() || caption.isEmpty() || selectedImageUri == null) {
                    Toast.makeText(this, "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
                } else {
                    val newPost = Post(
                        username,
                        R.drawable.prof_default,
                        selectedImageUri!!,
                        caption
                    )

                    postAdapter.addPost(newPost)
                    binding.rvPosts.scrollToPosition(0)
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    private fun showEditPostDialog(position: Int, post: Post) {
        val dialogBinding = DialogAddPostBinding.inflate(layoutInflater)

        selectedImageUri = null
        dialogPostImagePreview = dialogBinding.ivPostPreview

        dialogBinding.tvDialogTitle.text = getString(R.string.edit_post)
        dialogBinding.etUsername.setText(post.username)
        dialogBinding.etCaption.setText(post.caption)

        Glide.with(this).load(post.postImage).into(dialogBinding.ivPostPreview)
        dialogBinding.ivPostPreview.visibility = View.VISIBLE

        dialogBinding.btnAddImage.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        val builder = AlertDialog.Builder(this)
        builder.setView(dialogBinding.root)
        builder.setPositiveButton("Simpan", null)
        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }

        val dialog = builder.create()
        dialog.setOnShowListener {
            val saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            saveButton.setOnClickListener {
                val newUsername = dialogBinding.etUsername.text.toString().trim()
                val newCaption = dialogBinding.etCaption.text.toString().trim()

                if (newUsername.isEmpty() || newCaption.isEmpty()) {
                    Toast.makeText(this, "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
                } else {

                    val updatedImage: Any = selectedImageUri ?: post.postImage

                    val updatedPost = post.copy(
                        username = newUsername,
                        caption = newCaption,
                        postImage = updatedImage
                    )

                    postAdapter.updatePost(position, updatedPost)

                    Toast.makeText(this, "Post diperbarui", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }


    override fun onEditClicked(position: Int, post: Post) {
        showEditPostDialog(position, post)
    }

    override fun onDeleteClicked(position: Int, post: Post) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Post")
            .setMessage("Yakin ingin menghapus post '${post.caption}'?")
            .setPositiveButton("Hapus") { dialog, _ ->
                postAdapter.deletePost(position)

                Toast.makeText(this, "Hapus ${post.username}", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}