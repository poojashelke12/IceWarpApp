package com.example.icewarp.data.db

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.icewarp.Database

object DatabaseHelper {

    fun createDatabase(context: Context): Database {
        val driver = AndroidSqliteDriver(
            schema = Database.Schema,
            context = context,
            name = "icewarp.db"
        )
        return Database(driver)
    }
}
