package com.pratyush.minios

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.*
import android.text.InputType
import kotlin.math.abs

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 15, 28)
    private val glass = Color.argb(175, 255, 255, 255)
    private val accent = Color.rgb(170, 208, 255)
    private lateinit var root: LinearLayout
    private var page = "Home"
    private var drawer = false
    private var shade = false
    private var wallpaper = 0
    private val apps = listOf(
        Triple("Instagram","◎","Social"), Triple("Messages","✉","Chat"),
        Triple("Music","♫","Audio"), Triple("Gallery","▧","Photos"),
        Triple("Browser","◉","Web"), Triple("Notes","▤","Tools"),
        Triple("Calculator","＋","Tools"), Triple("Settings","⚙","System")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wallpaper = getPreferences(0).getInt("wallpaper", 0)
        render()
    }

    private fun panel(color: Int = glass, radius: Float = 28f): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = radius; setStroke(1, Color.argb(55,255,255,255)) }

    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun button(label: String, action: () -> Unit): TextView =
        text(label, 15f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER; setPadding(15,13,15,13); background = panel()
            setOnClickListener { action() }
        }

    private fun column(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(20,18,20,20)
    }

    private fun addCard(parent: LinearLayout, child: View, height: Int = -2) {
        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(16,14,16,14); background = panel()
            addView(child, LinearLayout.LayoutParams(-1, height))
        }
        val lp = LinearLayout.LayoutParams(-1, -2); lp.setMargins(0,7,0,7)
        parent.addView(wrap, lp)
    }

    private fun render() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18,12,18,12)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                when(wallpaper) {
                    1 -> intArrayOf(Color.rgb(32,20,65), Color.rgb(15,45,67))
                    2 -> intArrayOf(Color.rgb(5,58,67), Color.rgb(15,22,43))
                    else -> intArrayOf(Color.rgb(28,34,65), bg, Color.rgb(55,31,76))
                })
        }
        setContentView(root)
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        top.addView(text("◈  MINIOS", 14f, accent, true), LinearLayout.LayoutParams(0,48,1f))
        top.addView(button("⌄  Quick panel") { page = "Quick Settings"; render() })
        root.addView(top)
        when(page) {
            "Home" -> home()
            "App drawer" -> appDrawer()
            "Quick Settings" -> quickSettings()
            "Notifications" -> notifications()
            else -> appPage(page)
        }
        val nav = LinearLayout(this).apply { gravity = Gravity.CENTER; setPadding(0,10,0,0) }
        nav.addView(button("⌂") { page="Home"; render() })
        nav.addView(button("▦") { page="App drawer"; render() }, LinearLayout.LayoutParams(0,-2,1f))
        nav.addView(button("◉") { page="Quick Settings"; render() })
        root.addView(nav)
        var downY = 0f
        root.setOnTouchListener { _, e ->
            when(e.action) {
                MotionEvent.ACTION_DOWN -> { downY=e.y; true }
                MotionEvent.ACTION_UP -> {
                    val dy=e.y-downY
                    if (dy > 90 && downY < 100) { page="Quick Settings"; render() }
                    else if (dy < -90 && page=="Home") { page="App drawer"; render() }
                    true
                }
                else -> true
            }
        }
    }

    private fun scroll(parent: LinearLayout): LinearLayout {
        val sv = ScrollView(this)
        sv.addView(parent)
        root.addView(sv, LinearLayout.LayoutParams(-1,0,1f))
        return parent
    }

    private fun home() {
        val body = column()
        body.addView(text("MONDAY  •  YOUR SPACE", 12f, accent, true))
        body.addView(text(java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date()), 66f, Color.WHITE, true))
        body.addView(text(java.text.SimpleDateFormat("EEEE, d MMMM", java.util.Locale.getDefault()).format(java.util.Date()), 16f, Color.LTGRAY))
        val spacer = View(this); body.addView(spacer, LinearLayout.LayoutParams(1,24))
        addCard(body, text("Good evening ✦\nYour little digital world is ready.", 18f, Color.WHITE, true))
        body.addView(text("YOUR APPS", 12f, accent, true).apply { setPadding(4,20,0,8) })
        val grid = GridLayout(this).apply { columnCount=4 }
        apps.forEach { a ->
            val item = LinearLayout(this).apply {
                orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(4,10,4,10)
                addView(TextView(this@MainActivity).apply {
                    text=a.second; textSize=27f; gravity=Gravity.CENTER; setTextColor(Color.WHITE)
                    background=panel(Color.argb(75,255,255,255),22f)
                }, LinearLayout.LayoutParams(58,58))
                addView(text(a.first,11f).apply { gravity=Gravity.CENTER; setPadding(0,5,0,0) })
                setOnClickListener { page=a.first; render() }
            }
            grid.addView(item, GridLayout.LayoutParams().apply {
                width=0; height=-2; columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f)
                setMargins(2,4,2,4)
            })
        }
        body.addView(grid)
        scroll(body)
    }

    private fun appDrawer() {
        val body=column()
        body.addView(text("All apps",30f,Color.WHITE,true))
        val search=EditText(this).apply {
            hint="Search apps"; setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY)
            background=panel(Color.argb(65,255,255,255)); setPadding(15,12,15,12)
        }
        body.addView(search)
        val list=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        fun fill(q:String) {
            list.removeAllViews()
            apps.filter { it.first.contains(q,true) }.forEach { a ->
                addCard(list,button("${a.second}     ${a.first}       ›") { page=a.first; render() })
            }
        }
        fill("")
        search.addTextChangedListener(object: android.text.TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int) {}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int) { fill(s.toString()) }
            override fun afterTextChanged(s:android.text.Editable?) {}
        })
        body.addView(list)
        scroll(body)
    }

    private fun quickSettings() {
        val body=column()
        body.addView(text("Control centre",30f,Color.WHITE,true))
        body.addView(text("Tap a tile to toggle its demo state.",13f,Color.LTGRAY))
        val tiles=listOf("Wi-Fi  •  On","Bluetooth  •  On","Airplane mode","Do not disturb","Flashlight","Battery saver")
        val grid=GridLayout(this).apply { columnCount=2 }
        tiles.forEach { t -> grid.addView(button(t) { it as? View; (it as? TextView)?.text=t.substringBefore("  •") + "  •  Off" },
            GridLayout.LayoutParams().apply { width=0; columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f); setMargins(5,8,5,8) }) }
        body.addView(grid)
        addCard(body,text("Brightness",15f,Color.WHITE,true))
        val seek=SeekBar(this); seek.progress=75; body.addView(seek)
        addCard(body,button("Notifications  →") { page="Notifications"; render() })
        scroll(body)
    }

    private fun notifications() {
        val body=column()
        body.addView(text("Notifications",30f,Color.WHITE,true))
        listOf("MiniOS  •  Welcome to your new space","Messages  •  You are all caught up","System  •  Everything is running smoothly").forEach {
            addCard(body,text(it,15f,Color.WHITE))
        }
        scroll(body)
    }

    private fun appPage(name:String) {
        val body=column()
        val head=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
        head.addView(button("‹") { page="Home"; render() })
        head.addView(text("   $name",25f,Color.WHITE,true))
        body.addView(head)
        when(name) {
            "Instagram" -> {
                addCard(body,text("◎  Instagram     •     Stories",17f,Color.WHITE,true))
                addCard(body,text("＋  Your story       ◉  friends       ◉  explore",14f,accent))
                addCard(body,text("A little inspiration for today ✨\n\nA slow morning, good music and new ideas.\n\n♡  2,481 likes     ◯  128 comments",17f,Color.WHITE))
                addCard(body,text("Another day, another tiny adventure 🌊\n\n♡  986 likes     ◯  42 comments",17f,Color.WHITE))
                body.addView(button("＋  Create post") { Toast.makeText(this,"Demo composer coming soon",Toast.LENGTH_SHORT).show() })
            }
            "Messages" -> listOf("Alex  •  Hey! What's up?","Sam  •  Sent you a photo","Design Club  •  Meeting at 5?").forEach { addCard(body,button(it) { Toast.makeText(this,"Demo conversation",Toast.LENGTH_SHORT).show() }) }
            "Music" -> {
                addCard(body,text("♫  NOW PLAYING",13f,accent,true))
                addCard(body,text("Midnight City\nMiniOS Radio  •  Demo track",25f,Color.WHITE,true),130)
                body.addView(button("▶   Play demo") { Toast.makeText(this,"Demo player UI",Toast.LENGTH_SHORT).show() })
            }
            "Gallery" -> {
                val grid=GridLayout(this).apply { columnCount=2 }
                listOf("Sunset","Ocean","City lights","Memories").forEach { title ->
                    grid.addView(TextView(this).apply { text="▧\n\n$title"; gravity=Gravity.CENTER; textSize=18f; setTextColor(Color.WHITE); background=panel(Color.argb(75,255,255,255)); setPadding(20,30,20,30) },
                        GridLayout.LayoutParams().apply { width=0; columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f); setMargins(5,5,5,5) })
                }
                body.addView(grid)
            }
            "Browser" -> {
                val url=EditText(this).apply { hint="Search or enter address"; setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY); background=panel(); setPadding(12,12,12,12) }
                body.addView(url); addCard(body,text("Your browser preview\nSearch UI prototype — no external page loaded.",16f,Color.WHITE))
                body.addView(button("Search") { Toast.makeText(this,"Browser prototype",Toast.LENGTH_SHORT).show() })
            }
            "Notes" -> {
                val note=EditText(this).apply { hint="Write something..."; minLines=7; gravity=Gravity.TOP; setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY); background=panel(); setPadding(14,14,14,14) }
                body.addView(note)
            }
            "Calculator" -> {
                val input=EditText(this).apply { hint="Enter a calculation"; inputType=InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED; setTextColor(Color.WHITE); background=panel() }
                body.addView(input); body.addView(button("Calculate") { Toast.makeText(this,"Calculator prototype",Toast.LENGTH_SHORT).show() })
            }
            "Settings" -> {
                addCard(body,text("Appearance",19f,Color.WHITE,true))
                body.addView(button("Wallpaper 1  •  Midnight") { wallpaper=0; saveTheme(); render() })
                body.addView(button("Wallpaper 2  •  Violet") { wallpaper=1; saveTheme(); render() })
                body.addView(button("Wallpaper 3  •  Ocean") { wallpaper=2; saveTheme(); render() })
                addCard(body,text("MiniOS v0.1.0\nA concept interface running inside Android.",14f,Color.LTGRAY))
            }
            else -> addCard(body,text("$name is part of the MiniOS app collection.",16f))
        }
        scroll(body)
    }

    private fun saveTheme() { getPreferences(0).edit().putInt("wallpaper",wallpaper).apply() }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        page = if (page=="Home") "Home" else "Home"
        render()
    }
}
