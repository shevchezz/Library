package com.example.library

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.net.URL

class CardActivity : AppCompatActivity() {

    private val gson = Gson()
    private lateinit var file: File
    private var books = mutableListOf<Book>()
    private var bookId = -1
    private lateinit var imagePhoto: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_card)

        file = File(filesDir, "books.json")
        imagePhoto = findViewById(R.id.imgPhoto)
        val etUrl = findViewById<EditText>(R.id.etURL)
        val btnShowPhoto = findViewById<Button>(R.id.btShowPhoto)
        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etAuthor = findViewById<EditText>(R.id.etAuthor)
        val etPages = findViewById<EditText>(R.id.etPages)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnDelete = findViewById<Button>(R.id.btnDelete)
        val btnBack = findViewById<Button>(R.id.btnBack)

        val login = intent.getStringExtra("Login")
        val isAdmin = login == "Admin"
        bookId = intent.getIntExtra("bookId", -1)

        books = loadBooks()
        val book = books.find { it.id == bookId }

        if (book != null) {
            etTitle.setText(book.title)
            etAuthor.setText(book.author)
            etPages.setText(book.pages.toString())
            etUrl.setText(book.photoUrl)
            showPhoto(book.photoUrl)
        }

        btnBack.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("Login", login)
            startActivity(intent)
            finish()
        }

        if (!isAdmin) {
            listOf(etTitle, etAuthor, etPages).forEach {
                it.isEnabled = false
            }
            etUrl.visibility = View.GONE
            btnShowPhoto.visibility = View.GONE
            btnSave.visibility = View.GONE
            btnDelete.visibility = View.GONE
            return
        }
        btnDelete.visibility = if (book == null) View.GONE else View.VISIBLE

        btnShowPhoto.setOnClickListener {
            showPhoto(etUrl.text.toString().trim())
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val author = etAuthor.text.toString().trim()
            val pages = etPages.text.toString().toIntOrNull()
            if (title.isEmpty() || author.isEmpty() || pages == null) {
                Toast.makeText(this, "Заполните все поля правильно", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val s = books.find { it.id == bookId }
                ?: Book().also {
                    it.id = (books.maxOfOrNull { st -> st.id } ?: 0) + 1
                    books.add(it)
                }
            s.title = title
            s.author = author
            s.pages = pages
            s.photoUrl = etUrl.text.toString().trim()
            file.writeText(gson.toJson(books))
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("Login", login)
            startActivity(intent)
            finish()
        }
        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Remove book?")
                .setPositiveButton("Yes") { _, _ ->
                    books.removeAll { it.id == bookId }
                    file.writeText(gson.toJson(books))

                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("Login", login)
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("No", null)
                .show()
        }



    }
    private fun loadBooks(): MutableList<Book> {
        if (!file.exists()) return mutableListOf()
        val type = object : TypeToken<MutableList<Book>>() {}.type
        val list: MutableList<Book>? = gson.fromJson(file.readText(), type)
        return list ?: mutableListOf()
    }
    private fun showPhoto(url: String) {
        if (url.isEmpty()) return

        Thread {
            try {
                val bitmap = BitmapFactory.decodeStream(URL(url).openStream())
                runOnUiThread {
                    if (bitmap != null) imagePhoto.setImageBitmap(bitmap)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
}