package com.goals.network

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.goals.network.data.User
import com.goals.network.repository.NetworkRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    
    private lateinit var tvResult: TextView
    private lateinit var progressBar: ProgressBar
    private val repository = NetworkRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        tvResult = findViewById(R.id.tvResult)
        progressBar = findViewById(R.id.progressBar)
        
        setupClickListeners()
    }

    private fun setupClickListeners() {
        findViewById<Button>(R.id.btnGetUsers).setOnClickListener {
            fetchUsers()
        }

        findViewById<Button>(R.id.btnGetUser).setOnClickListener {
            fetchUserById(1)
        }

        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            loginTest()
        }

        findViewById<Button>(R.id.btnCreateUser).setOnClickListener {
            createNewUser()
        }
    }

    private fun fetchUsers() {
        showLoading(true)
        CoroutineScope(Dispatchers.Main).launch {
            val result = repository.getUsers()
            showLoading(false)
            
            result.onSuccess { users ->
                val sb = StringBuilder()
                sb.appendLine("✅ 获取用户列表成功:")
                sb.appendLine("共 ${users.size} 个用户")
                sb.appendLine()
                users.forEach { user ->
                    sb.appendLine("ID: ${user.id}, 用户名: ${user.username}, 邮箱: ${user.email}")
                }
                tvResult.text = sb.toString()
            }.onFailure { error ->
                tvResult.text = "❌ 错误: ${error.message}"
                Toast.makeText(this@MainActivity, error.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fetchUserById(userId: Int) {
        showLoading(true)
        CoroutineScope(Dispatchers.Main).launch {
            val result = repository.getUserById(userId)
            showLoading(false)
            
            result.onSuccess { user ->
                val sb = StringBuilder()
                sb.appendLine("✅ 获取用户详情成功:")
                sb.appendLine("ID: ${user.id}")
                sb.appendLine("用户名: ${user.username}")
                sb.appendLine("邮箱: ${user.email}")
                tvResult.text = sb.toString()
            }.onFailure { error ->
                tvResult.text = "❌ 错误: ${error.message}"
                Toast.makeText(this@MainActivity, error.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loginTest() {
        showLoading(true)
        CoroutineScope(Dispatchers.Main).launch {
            val result = repository.login("testuser", "password123")
            showLoading(false)
            
            result.onSuccess { response ->
                val sb = StringBuilder()
                sb.appendLine("✅ 登录成功:")
                sb.appendLine("Token: ${response.token}")
                sb.appendLine("用户ID: ${response.user.id}")
                sb.appendLine("用户名: ${response.user.username}")
                sb.appendLine("邮箱: ${response.user.email}")
                tvResult.text = sb.toString()
            }.onFailure { error ->
                tvResult.text = "❌ 错误: ${error.message}"
                Toast.makeText(this@MainActivity, error.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun createNewUser() {
        showLoading(true)
        CoroutineScope(Dispatchers.Main).launch {
            val newUser = User(
                id = 0,
                username = "newuser_${System.currentTimeMillis()}",
                email = "newuser@example.com"
            )
            val result = repository.createUser(newUser)
            showLoading(false)
            
            result.onSuccess { user ->
                val sb = StringBuilder()
                sb.appendLine("✅ 创建用户成功:")
                sb.appendLine("ID: ${user.id}")
                sb.appendLine("用户名: ${user.username}")
                sb.appendLine("邮箱: ${user.email}")
                tvResult.text = sb.toString()
            }.onFailure { error ->
                tvResult.text = "❌ 错误: ${error.message}"
                Toast.makeText(this@MainActivity, error.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
}