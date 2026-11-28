
package com.rahmouni.tv
import androidx.appcompat.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.Editable
import android.text.TextWatcher
import android.graphics.Typeface
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var channelList: RecyclerView
    private lateinit var emptyText: TextView
    private lateinit var searchInput: EditText
    private lateinit var channelAdapter: ChannelAdapter

    private val prefs by lazy {
        getSharedPreferences("RahmouniTV", MODE_PRIVATE)
    }

    private val channels = mutableListOf<Channel>()
    private val filteredChannels = mutableListOf<Channel>()

    private val green = Color.rgb(0, 220, 120)
    private val dark = Color.rgb(12, 17, 23)
    private val panel = Color.rgb(23, 30, 38)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        buildInterface()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 10, 12, 10)
            setBackgroundColor(Color.rgb(17, 24, 31))
        }

        val title = TextView(this).apply {
            text = "RAHMOUNI TV"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        val settingsButton = Button(this).apply {
            text = "⚙ الاشتراك"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(0, 130, 75))
            setOnClickListener { showSettings() }
        }

        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(settingsButton)

        root.addView(header)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val videoPanel = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        playerView = PlayerView(this).apply {
            useController = true
        }

        videoPanel.addView(
            playerView,
            FrameLayout.LayoutParams(-1, -1)
        )

        content.addView(
            videoPanel,
            LinearLayout.LayoutParams(0, -1, 2f)
        )

        val listPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(panel)
        }

        val listTitle = TextView(this).apply {
            text = "القنوات"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(green)
            setPadding(8, 12, 8, 12)
        }

        listPanel.addView(listTitle)

        searchInput = EditText(this).apply {
            hint = "بحث عن قناة..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 14f
            setSingleLine(true)
            setPadding(10, 6, 10, 6)
        }

        listPanel.addView(searchInput)

        channelAdapter = ChannelAdapter(filteredChannels) { channel ->
            playChannel(channel)
        }

        channelList = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = channelAdapter
        }

        emptyText = TextView(this).apply {
            text = "أضف اشتراكك لعرض القنوات"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val listFrame = FrameLayout(this)

        listFrame.addView(channelList, FrameLayout.LayoutParams(-1, -1))
        listFrame.addView(emptyText, FrameLayout.LayoutParams(-1, -1))

        listPanel.addView(
            listFrame,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        content.addView(
            listPanel,
            LinearLayout.LayoutParams(0, -1, 1f)
        )

        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        setContentView(root)

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterChannels(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        updateEmptyMessage()
        loadSavedSubscription()
    }

    
private fun updateEmptyMessage() {
    if (!::emptyText.isInitialized) return

    if (channels.isEmpty()) {
        emptyText.text = "أضف اشتراكك لعرض القنوات"
        emptyText.visibility = View.VISIBLE
    } else if (filteredChannels.isEmpty()) {
        emptyText.text = "لا توجد قناة بهذا الاسم"
        emptyText.visibility = View.VISIBLE
    } else {
        emptyText.visibility = View.GONE
    }
}


        val serverInput = EditText(this).apply {
            hint = "رابط السيرفر (http://example.com)"
            setSingleLine(true)
            setText(prefs.getString("server", ""))
        }

        val userInput = EditText(this).apply {
            hint = "اسم المستخدم"
            setSingleLine(true)
            setText(prefs.getString("username", ""))
        }

        val passInput = EditText(this).apply {
            hint = "كلمة المرور"
            setSingleLine(true)
            inputType = 129
            setText(prefs.getString("password", ""))
        }

        layout.addView(serverInput)
        layout.addView(userInput)
        layout.addView(passInput)

        AlertDialog.Builder(this)
            .setTitle("إعداد اشتراك Xtream")
            .setView(layout)
            .setNegativeButton("إلغاء", null)
            .setPositiveButton("حفظ واتصال") { _, _ ->
                val server = serverInput.text.toString().trim()
                val username = userInput.text.toString().trim()
                val password = passInput.text.toString().trim()

                if (server.isBlank() || username.isBlank() || password.isBlank()) {
                    Toast.makeText(this, "أكمل جميع البيانات", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                prefs.edit()
                    .putString("server", server)
                    .putString("username", username)
                    .putString("password", password)
                    .apply()

                loadXtream(server, username, password)
            }
            .show()
    }

    private fun loadSavedSubscription() {
        val server = prefs.getString("server", "") ?: ""
        val username = prefs.getString("username", "") ?: ""
        val password = prefs.getString("password", "") ?: ""

        if (server.isNotBlank() && username.isNotBlank() && password.isNotBlank()) {
            loadXtream(server, username, password)
        }
    }

    private fun loadXtream(server: String, username: String, password: String) {
        emptyText.text = "جارٍ تحميل القنوات..."
        emptyText.visibility = View.VISIBLE

        thread {
            try {
                val result = XtreamApi(server, username, password).getLiveChannels()

                runOnUiThread {
                    channels.clear()
                    channels.addAll(result)
                    filterChannels(searchInput.text.toString())

                    Toast.makeText(
                        this,
                        "تم تحميل ${channels.size} قناة",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    emptyText.text = "فشل الاتصال بالسيرفر"
                    emptyText.visibility = View.VISIBLE
                    Toast.makeText(
                        this,
                        e.message ?: "خطأ في الاتصال",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun filterChannels(query: String) {
        filteredChannels.clear()

        filteredChannels.addAll(
            channels.filter {
                it.name.contains(query, ignoreCase = true)
            }
        )

        channelAdapter.notifyDataSetChanged()
        updateEmptyMessage()
    }

    private fun updateEmptyMessage() {
        if (!::emptyText.isInitialized) return

        emptyText.visibility =
            if (filteredChannels.isEmpty()) View.VISIBLE else View.GONE

        if (channels.isEmpty()) {
            emptyText.text = "أضف اشتراكك لعرض القنوات"
        } else if (filteredChannels.isEmpty()) {
            emptyText.text = "لا توجد قناة بهذا الاسم"
        }
    }

    private fun playChannel(channel: Channel) {
        if (channel.url.isBlank()) return

        if (player == null) {
            player = ExoPlayer.Builder(this).build()
            playerView.player = player
        }

        player?.setMediaItem(MediaItem.fromUri(channel.url))
        player?.prepare()
        player?.play()
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }
}
