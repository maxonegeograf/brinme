package com.smapp.brinme.storage

import com.smapp.brinme.data.User

interface UserStorage {
    fun saveUser(user: User)
    fun getUser(): User?
    fun clearUser()
}