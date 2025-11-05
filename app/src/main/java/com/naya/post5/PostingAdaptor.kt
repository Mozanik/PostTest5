package com.naya.post5

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.naya.post5.databinding.ItemPostingBinding

class PostingAdaptor (
    private val postList: MutableList<Posting>,
    private val onEdit: (Int) -> Unit,
    private val onDelete: (Int) -> Unit
    ) : RecyclerView.Adapter<PostingAdaptor.PostViewHolder>() {

        inner class PostViewHolder(val binding: ItemPostingBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
            val binding = ItemPostingBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return PostViewHolder(binding)
        }

        override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
            val item = postList[position]
            val binding = holder.binding

            binding.tvUsername.text = item.username
            binding.tvCaption.text = item.caption
            binding.ivProfile.setImageResource(item.profileRes)
            if (item.imageUri != null) {
                binding.ivPost.setImageURI(Uri.parse(item.imageUri))
            } else {
                binding.ivPost.setImageResource(item.imgRes)
            }

            binding.ivMore.setOnClickListener { v ->
                val popup = PopupMenu(v.context, v)
                popup.menuInflater.inflate(R.menu.menu_posting, popup.menu)

                popup.setOnMenuItemClickListener { menuItem ->
                    when (menuItem.itemId) {
                        R.id.action_edit -> {
                            onEdit(position)
                            true
                        }
                        R.id.action_delete -> {
                            onDelete(position)
                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            }
        }

        override fun getItemCount(): Int = postList.size
    }



