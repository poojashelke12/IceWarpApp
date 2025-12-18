package com.example.icewarp.ui.channel

import android.widget.ProgressBar
import android.content.Intent
import android.graphics.Color
import android.graphics.PorterDuff
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.icewarp.R
import com.example.icewarp.data.api.RetrofitClient
import com.example.icewarp.data.db.DatabaseHelper
import com.example.icewarp.ui.login.LoginActivity
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.schedulers.Schedulers
import com.example.icewarp.data.model.Channel

//class ChannelActivity : AppCompatActivity() {
//
//    private lateinit var adapter: ChannelAdapter
//    private val db by lazy { DatabaseHelper.createDatabase(this) }
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_channel)
//
//        setupToolbar()
//        setupRecyclerView()
//        loadChannels()
//    }
//
//    private fun setupToolbar() {
//        val toolbar = findViewById<Toolbar>(R.id.toolbar)
//        setSupportActionBar(toolbar)
//
//        supportActionBar?.apply {
//            setDisplayHomeAsUpEnabled(true)
//            setDisplayShowHomeEnabled(true)
//        }
//
//
//        toolbar.navigationIcon?.setColorFilter(
//            Color.BLACK,
//            PorterDuff.Mode.SRC_ATOP
//        )
//    }
//
//    override fun onSupportNavigateUp(): Boolean {
//        db.userQueries.deleteAll()
//        startActivity(Intent(this, LoginActivity::class.java))
//        finish()
//        return true
//    }
//
//    private fun setupRecyclerView() {
//        val rv = findViewById<RecyclerView>(R.id.rvChannels)
//        rv.layoutManager = LinearLayoutManager(this)
//        adapter = ChannelAdapter(emptyList())
//        rv.adapter = adapter
//    }
//
//    private fun loadChannels() {
//        val user = db.userQueries.selectAll().executeAsList().firstOrNull()
//        if (user == null) {
//            startActivity(Intent(this, LoginActivity::class.java))
//            finish()
//            return
//        }
//
//        val api = RetrofitClient.createApi(user.host)
//        val token = user.token
//
//        api.getChannels(token)
//            .subscribeOn(Schedulers.io())
//            .observeOn(AndroidSchedulers.mainThread())
//            .subscribe({ response ->
//
//                db.channelQueries.deleteAll()
//
//                response.channels.forEach {
//                    db.channelQueries.insertChannel(
//                        it.id,
//                        it.name,
//                        it.groupFolderName
//                    )
//                }
//
//                val channelsForAdapter =
//                    db.channelQueries.selectAll().executeAsList().map {
//                        Channel(
//                            id = it.id,
//                            name = it.name,
//                            groupFolderName = it.groupFolderName
//                        )
//                    }
//
//                adapter.updateData(channelsForAdapter)
//
//            }, {
//                it.printStackTrace()
//            })
//    }
//
//
//}

class ChannelActivity : AppCompatActivity() {

    private lateinit var adapter: ChannelAdapter
    private val db by lazy { DatabaseHelper.createDatabase(this) }

    private lateinit var progressBar: ProgressBar
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_channel)

        setupToolbar()
        setupViews()
        loadChannels()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        toolbar.navigationIcon?.setColorFilter(
            Color.BLACK,
            PorterDuff.Mode.SRC_ATOP
        )
    }

    override fun onSupportNavigateUp(): Boolean {
        db.userQueries.deleteAll()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
        return true
    }

    private fun setupViews() {
        recyclerView = findViewById(R.id.rvChannels)
        progressBar = findViewById(R.id.progressBar)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ChannelAdapter(emptyList())
        recyclerView.adapter = adapter
    }

    private fun loadChannels() {
        val user = db.userQueries.selectAll().executeAsList().firstOrNull()
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val api = RetrofitClient.createApi(user.host)
        val token = user.token

        // Show loader
        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE

        api.getChannels(token)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ response ->

                // Hide loader
                progressBar.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE

                db.channelQueries.deleteAll()

                response.channels.forEach {
                    db.channelQueries.insertChannel(
                        it.id,
                        it.name,
                        it.groupFolderName
                    )
                }

                val channelsForAdapter =
                    db.channelQueries.selectAll().executeAsList().map {
                        Channel(
                            id = it.id,
                            name = it.name,
                            groupFolderName = it.groupFolderName
                        )
                    }

                adapter.updateData(channelsForAdapter)

            }, { error ->
                // Hide loader
                progressBar.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE

                error.printStackTrace()
                Toast.makeText(this, "Failed to load channels", Toast.LENGTH_SHORT).show()
            })
    }
}

