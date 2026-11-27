package com.example.library

import com.google.gson.reflect.TypeToken

data class User (
    var id: Int = 0,
    var login: String = "",
    var password: String = "",
    var role: String = "User"
)