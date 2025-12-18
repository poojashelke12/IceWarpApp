package com.example.icewarp.data.db

import com.example.icewarp.Database
import io.reactivex.rxjava3.core.Completable

class UserRepository(private val db: Database) {

    fun insertUser(username: String, token: String, host: String) =
        Completable.fromAction {
            db.userQueries.insertUser(username, token, host)
        }

    fun deleteAllUsers() =
        Completable.fromAction {
            db.userQueries.deleteAll()
        }
}
