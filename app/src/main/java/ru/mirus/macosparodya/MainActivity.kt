package ru.mirus.macosparodya

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ru.mirus.macosparodya.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: DesktopViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[DesktopViewModel::class.java]

        setupDock()
        setupDesktopContext()
    }

    private fun setupDock() {
        binding.iconFinder.setOnClickListener {
            animateIcon(it)
            openFinder()
        }
        binding.iconBrowser.setOnClickListener {
            animateIcon(it)
            openBrowser()
        }
        binding.iconNotes.setOnClickListener {
            animateIcon(it)
            openTextEdit()
        }
    }

    private fun animateIcon(view: View) {
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.2f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.2f, 1f)
        val set = AnimatorSet()
        set.playTogether(scaleX, scaleY)
        set.duration = 300
        set.interpolator = OvershootInterpolator()
        set.start()
    }

    private fun createWindow(title: String): MacOSWindowView {
        val window = MacOSWindowView(this)
        window.setTitle(title)

        // Начальные параметры окна
        val params = FrameLayout.LayoutParams(800, 600)
        params.topMargin = 100 + (binding.windowsLayer.childCount * 50) // Каскад
        params.leftMargin = 100 + (binding.windowsLayer.childCount * 50)
        window.layoutParams = params

        binding.windowsLayer.addView(window)
        return window
    }

    private fun openFinder() {
        val window = createWindow("Finder")
        val contentView = window.setContentLayout(R.layout.app_finder)

        val rv = contentView.findViewById<RecyclerView>(R.id.rv_files)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = FileAdapter(listOf("Documents", "Downloads", "Desktop", "Music", "Pictures", "Project_Final.pdf", "secret_plans.txt"))
    }

    private fun openBrowser() {
        val window = createWindow("Safari")
        val contentView = window.setContentLayout(R.layout.app_browser)

        val webView = contentView.findViewById<android.webkit.WebView>(R.id.webview)
        webView.webViewClient = WebViewClient()
        webView.settings.javaScriptEnabled = true
        webView.loadUrl("https://www.google.com")
    }

    private fun openTextEdit() {
        val window = createWindow("Notes")
        window.setContentLayout(R.layout.app_textedit)
        // EditText сохраняет состояние сам внутри View, пока окно не уничтожено
    }

    private fun setupDesktopContext() {
        binding.desktopContainer.setOnLongClickListener {
            // Здесь можно показать PopupMenu, но для примера просто меняем обои
            // binding.desktopContainer.setBackgroundColor(Color.DKGRAY)
            true
        }
    }
}