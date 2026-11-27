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

class SignUpActivity : AppCompatActivity() {

    private val gson = Gson()
    private var userId = -1
    private lateinit var file: File
    private var users = mutableListOf<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)

        file = File(filesDir, "users.json")
        users=loadUsers()

        val etLogin: EditText = findViewById(R.id.etLogin)
        val etPassword: EditText = findViewById(R.id.etPassword)
        val btnSignIn: Button = findViewById(R.id.btnSignIn)
        val btnBack: Button = findViewById(R.id.btnBack)

        btnSignIn.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString()
            val role = "User"

            if(login.isEmpty()||password.isEmpty()){
                Toast.makeText(this, "Fill the lines correctly", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (users.any{it.login==login}){
                Toast.makeText(this, "This login has exist", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val s = users.find { it.id == userId }
                ?: User().also {
                    it.id = (users.maxOfOrNull { st -> st.id } ?: 0) + 1
                    users.add(it)
                }
            s.login = login
            s.password=password
            s.role=role
            file.writeText(gson.toJson(users))
            val intent = Intent(this, SignInActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnBack.setOnClickListener {
            val intent = Intent(this, SignInActivity::class.java)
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