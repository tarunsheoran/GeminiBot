package com.example.geminibot

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.geminibot.UI.ChatAdapter
import com.example.geminibot.modal.ChatMessage
import com.example.geminibot.repository.ChatRepository
import com.example.truthlens.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var messageInput: EditText
    private lateinit var sendBtn: ImageButton
    private lateinit var chatAdapter: ChatAdapter
    private val chatList = mutableListOf<ChatMessage>()
    private val repository = ChatRepository()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.chatRecyclerView)
        messageInput = findViewById(R.id.messageInput)
        sendBtn = findViewById(R.id.sendBtn)

        chatAdapter = ChatAdapter(chatList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = chatAdapter

        sendBtn.setOnClickListener {
            sendMessage()
        }

        messageInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else false
        }
    }

    private fun sendMessage() {
        val text = messageInput.text.toString().trim()
        if (text.isEmpty()) return

        // Add user message
        val userMsg = ChatMessage(text, true)
        chatList.add(userMsg)
        chatAdapter.notifyItemInserted(chatList.size - 1)
        recyclerView.scrollToPosition(chatList.size - 1)
        messageInput.text.clear()

        // Add placeholder for bot
        val typingMsg = ChatMessage("Typing...", false)
        chatList.add(typingMsg)
        chatAdapter.notifyItemInserted(chatList.size - 1)
        recyclerView.scrollToPosition(chatList.size - 1)

        CoroutineScope(Dispatchers.IO).launch {
            val result = repository.sendMessage(text)
            withContext(Dispatchers.Main) {
                chatList.removeAt(chatList.size - 1) // remove "Typing..."
                chatAdapter.notifyItemRemoved(chatList.size)

                result.onSuccess { reply ->
                    chatList.add(ChatMessage(reply, false))
                }.onFailure { error ->
                    chatList.add(ChatMessage("Error: ${error.localizedMessage}", false))
                }

                chatAdapter.notifyItemInserted(chatList.size - 1)
                recyclerView.scrollToPosition(chatList.size - 1)
            }
        }
    }
}