package com.example.library

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Adapter
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class MainActivity : AppCompatActivity() {

    private val gson = Gson()
    private lateinit var fileUsers: File
    private lateinit var fileBooks: File
    private var users = mutableListOf<User>()
    private var books = mutableListOf<Book>()
    private var role = "User"
    private lateinit var lvBooks: ListView
    public lateinit var tvRole: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        fileUsers = File(filesDir, "users.json")
        fileBooks = File(filesDir, "books.json")
        users = loadUsers()
        val login = intent.getStringExtra("Login")
        val isAdmin = login == "Admin"
        val etSearch: EditText = findViewById(R.id.etSearch)
        val spFilter: Spinner = findViewById(R.id.spFilter)
        val btnAdd: Button = findViewById(R.id.btnAdd)
        val items = listOf("from lower", "from bigger")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_item)
        spFilter.adapter = adapter
        lvBooks = findViewById(R.id.lvBooks)
        val btnBack: Button = findViewById(R.id.btnBack)
        tvRole = findViewById(R.id.tvRole)


        btnAdd.visibility = if (isAdmin) View.VISIBLE else View.GONE
        btnAdd.setOnClickListener { openForm(-1) }

        lvBooks.setOnItemClickListener { _, _, position, _ ->
            openForm(books[position].id)
        }

        btnBack.setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }

        spFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                when (position) {
                    0 -> {
                        books.sortBy { it.pages }
                    }

                    1 -> {
                        books.sortByDescending { it.pages }
                    }
                }
                showList()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        etSearch.addTextChangedListener { text ->
            val txt = text.toString()
            books = loadBooks()

            if (txt.isNotEmpty()) {
                books = books.filter { it.title.startsWith(txt, ignoreCase = true) }.toMutableList()
            }

            when (spFilter.selectedItemPosition) {
                0 -> books.sortBy { it.pages }
                1 -> books.sortByDescending { it.pages }
            }

            showList()
        }
        if (isAdmin) {
            etSearch.visibility = View.GONE
            spFilter.visibility = View.GONE
        }
        books = loadBooks()
        tvRole.text = books.count().toString()


    }

    private fun showList() {
        val lines = books.map {
            "${it.title}, написанная ${it.author}, страниц ${it.pages} "
        }

        lvBooks.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, lines)
    }

    override fun onResume() {
        super.onResume()
        books = loadBooks()
        tvRole.text = books.count().toString()
        val lines = books.map {
            "${it.title}, написанная ${it.author}, страниц ${it.pages} "
        }
        lvBooks.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, lines)

    }

    private fun loadBooks(): MutableList<Book> {
        if (!fileBooks.exists()) return mutableListOf()
        val type = object : TypeToken<MutableList<Book>>() {}.type
        val list: MutableList<Book>? = gson.fromJson(fileBooks.readText(), type)
        return list ?: mutableListOf()
    }


    private fun openForm(bookId: Int) {
        val login = intent.getStringExtra("Login")
        val intent = Intent(this, CardActivity::class.java)
        intent.putExtra("Login", login)
        intent.putExtra("bookId", bookId)
        startActivity(intent)
        finish()
    }

    private fun loadUsers(): MutableList<User>{
        if (!fileUsers.exists()) return mutableListOf()
        val type = object : TypeToken<MutableList<User>>() {}.type
        val list: MutableList<User>? = gson.fromJson(fileUsers.readText(), type)
        return list ?: mutableListOf()
    }

}