package com.example.icewarp.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.icewarp.R
import com.example.icewarp.data.api.RetrofitClient
import com.example.icewarp.data.db.DatabaseHelper
import com.example.icewarp.data.db.UserRepository
import com.example.icewarp.ui.channel.ChannelActivity
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers

class LoginActivity : AppCompatActivity() {

    private lateinit var etHost: EditText
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var progressBar: ProgressBar

    private val disposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etHost = findViewById(R.id.etHost)
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        progressBar = findViewById(R.id.progressBar)

        btnLogin.setOnClickListener {
            validateAndLogin()
        }
    }

    private fun validateAndLogin() {
        val host = etHost.text.toString().trim()
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString().trim()

        when {
            host.isEmpty() -> {
                etHost.error = "Host required"
                return
            }
            username.isEmpty() -> {
                etUsername.error = "Email required"
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(username).matches() -> {
                etUsername.error = "Invalid email"
                return
            }
            password.isEmpty() -> {
                etPassword.error = "Password required"
                return
            }
            password.length < 6 -> {
                etPassword.error = "Minimum 6 characters"
                return
            }
        }

        login(host, username, password)
    }

    private fun login(host: String, username: String, password: String) {
        progressBar.visibility = View.VISIBLE

        val api = RetrofitClient.createApi(host)
        val database = DatabaseHelper.createDatabase(this)
        val userRepo = UserRepository(database)

        val d = api.login(username, password)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .flatMapCompletable { response ->
                if (!response.ok || response.token.isEmpty()) {
                    throw Throwable("Login failed")
                }

                // 🔥 IMPORTANT FIX
                userRepo.deleteAllUsers()

                userRepo.insertUser(
                    response.email,
                    response.token,
                    response.host
                )
            }
            .subscribe({
                progressBar.visibility = View.GONE
                startActivity(Intent(this, ChannelActivity::class.java))
                finish()
            }, { error ->
                progressBar.visibility = View.GONE
                Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
            })

        disposable.add(d)
    }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }
}
