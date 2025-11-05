package com.naya.post5

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.naya.post5.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var statusAdapter: StatusAdaptor
    private lateinit var postingAdapter: PostingAdaptor

    private val statusList = mutableListOf<Status>()
    private val postList = mutableListOf<Posting>()

    private var selectedImageUri: Uri? = null

    private var pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            Toast.makeText(this, "Gambar ini berhasil dipilih!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusRecycler()
        setupPostRecycler()
        setupFabListener()

        pickImageLauncher = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                tempPreview?.setImageURI(it)
                tempGambarField?.setText("Gambar dipilih")
            }
        }
    }

    private fun setupStatusRecycler() {
        statusList.addAll(
            listOf(
                Status("Abu", R.drawable.profile1),
                Status("Baba", R.drawable.profile2),
                Status("Cinta", R.drawable.profile3),
                Status("Denis", R.drawable.profile4),
                Status("Evi", R.drawable.profile5),
                Status("Fathan", R.drawable.profile6),
                Status("Gandi", R.drawable.profile7)
            )
        )

        statusAdapter = StatusAdaptor(statusList)
        binding.rvStories.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = statusAdapter
        }
    }

    private fun setupPostRecycler() {
        postList.addAll(
            listOf(
                Posting(
                    id = 1,
                    username = "Abu",
                    caption = "Jus jeruk di siang bolong🍹",
                    profileRes = R.drawable.profile1,
                    imgRes = R.drawable.gambar1,
                    imageUri = null
                ),
                Posting(
                    id = 2,
                    username = "Cinta",
                    caption = "Info yang jual salad ada alpukatnya dong😋🍽️",
                    profileRes = R.drawable.profile3,
                    imgRes = R.drawable.gambar2,
                    imageUri = null
                ),
                Posting(
                    id = 3,
                    username = "Gandi",
                    caption = "Cheat day, yum!!🍔🍟",
                    profileRes = R.drawable.profile7,
                    imgRes = R.drawable.gambar3,
                    imageUri = null
                )
            )
        )

        postingAdapter = PostingAdaptor(
            postList,
            onEdit = { position -> showEditDialog(position) },
            onDelete = { position -> deletePost(position) }
        )

        binding.rvPosts.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = postingAdapter
        }
    }

    private fun setupFabListener() {
        binding.fabAddPost.setOnClickListener {
            showAddPostDialog()
        }
    }

    private var tempPreview: ImageView? = null
    private var tempGambarField: EditText? = null

    private fun showAddPostDialog() {
        val dialogView = layoutInflater.inflate(R.layout.tambah_posting, null)
        val username = dialogView.findViewById<EditText>(R.id.etUsername)
        val caption = dialogView.findViewById<EditText>(R.id.etCaption)
        val preview = dialogView.findViewById<ImageView>(R.id.ivPreview)
        val tambahGambar = dialogView.findViewById<EditText>(R.id.etTambahGambar)

        tempPreview = preview
        tempGambarField = tambahGambar

        tambahGambar.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        AlertDialog.Builder(this)
            .setTitle("Buat Post Baru")
            .setView(dialogView)
            .setPositiveButton("Posting") { dialog, _ ->
                val user = username.text.toString()
                val cap = caption.text.toString()

                if (user.isEmpty() || cap.isEmpty()) {
                    Toast.makeText(this, "Username dan Caption harus diisi yaa!", Toast.LENGTH_SHORT).show()
                } else {
                    val newPost = Posting(
                        id = System.currentTimeMillis(),
                        username = user,
                        caption = cap,
                        profileRes = R.drawable.profile1,
                        imgRes = R.drawable.gambar1,
                        imageUri = selectedImageUri?.toString()
                    )
                    postList.add(0, newPost)
                    postingAdapter.notifyItemInserted(0)
                    binding.rvPosts.scrollToPosition(0)
                    Toast.makeText(this, "Postingan berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                    selectedImageUri = null
                }
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }


    private fun showEditDialog(position: Int) {
        val post = postList[position]
        val dialogView = layoutInflater.inflate(R.layout.tambah_posting, null)
        val username = dialogView.findViewById<EditText>(R.id.etUsername)
        val caption = dialogView.findViewById<EditText>(R.id.etCaption)
        val preview = dialogView.findViewById<ImageView>(R.id.ivPreview)
        val btnGambar = dialogView.findViewById<EditText>(R.id.etTambahGambar)

        username.setText(post.username)
        caption.setText(post.caption)
        preview.setImageResource(post.imgRes)

        post.imageUri?.let {
            preview.setImageURI(Uri.parse(it))
        }

        btnGambar.setOnClickListener {
            pickImageLauncher.launch("image/*")
            Toast.makeText(this, "Pilih gambar dari galeri", Toast.LENGTH_SHORT).show()
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Postingan")
            .setView(dialogView)
            .setPositiveButton("Update") { dialog, _ ->
                val newUser = username.text.toString()
                val newCap = caption.text.toString()

                if (newUser.isEmpty() || newCap.isEmpty()) {
                    Toast.makeText(this, "Hey, Tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                } else {
                    post.username = newUser
                    post.caption = newCap

                    selectedImageUri?.let {
                        post.imageUri = it.toString()
                    }

                    postingAdapter.notifyItemChanged(position)
                    Toast.makeText(this, "Berhasil update!", Toast.LENGTH_SHORT).show()
                }

                selectedImageUri = null // reset
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deletePost(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Postingan")
            .setMessage("Yakin mau hapus postingan ini?")
            .setPositiveButton("Ya") { _, _ ->
                postList.removeAt(position)
                postingAdapter.notifyItemRemoved(position)
                Toast.makeText(this, "Postingan ini dihapus!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}
