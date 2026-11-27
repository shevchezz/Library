package com.example.library

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class SignInActivity : AppCompatActivity() {

    private val gson = Gson()
    private lateinit var file: File
    private var users = mutableListOf<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_in)

        file = File(filesDir, "users.json")
        users = loadUsers()

        val etLogin: EditText = findViewById(R.id.etLogin)
        val etPassword: EditText = findViewById(R.id.etPassword)
        val btnSignIn: Button = findViewById(R.id.btnSignIn)
        val btnSignUp: Button = findViewById(R.id.btnSignUp)


        btnSignIn.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString()

            if(!users.any{it.login==login&&it.password==password}){
                Toast.makeText(this, "Incorrect login or password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("Login", login)
            startActivity(intent)
            finish()
        }

        btnSignUp.setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
            finish()
        }

    }

    private fun loadUsers(): MutableList<User>{
        if (!file.exists()) return mutableListOf()
        val type = object : TypeToken<MutableList<User>>() {}.type
        val list: MutableList<User>? = gson.fromJson(file.readText(), type)
        return list ?: mutableListOf()
    }

}