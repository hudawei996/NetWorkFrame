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
        // 抽取网络请求共性前的写法：
        // showLoading(true)
        //        CoroutineScope(Dispatchers.Main).launch {
        //            val result = repository.getUsers()
        //            showLoading(false)
        //
        //            result.onSuccess { users ->
        //                val sb = StringBuilder()
        //                sb.appendLine("✅ 获取用户列表成功:")
        //                sb.appendLine("共 ${users.size} 个用户")
        //                sb.appendLine()
        //                users.forEach { user ->
        //                    sb.appendLine("ID: ${user.id}, 用户名: ${user.username}, 邮箱: ${user.email}")
        //                }
        //                tvResult.text = sb.toString()
        //            }.onFailure { error ->
        //                tvResult.text = "❌ 错误: ${error.message}"
        //                Toast.makeText(this@MainActivity, error.message, Toast.LENGTH_SHORT).show()
        //            }
        //        }


        // 抽取网络请求共性后的写法：
        executeNetworkRequest(
            request = { repository.getUsers() },
            onSuccess = { users ->
                val sb = StringBuilder()
                sb.appendLine("✅ 获取用户列表成功:")
                sb.appendLine("共 ${users.size} 个用户")
                sb.appendLine()
                users.forEach { user ->
                    sb.appendLine("ID: ${user.id}, 用户名: ${user.username}, 邮箱: ${user.email}")
                }
                tvResult.text = sb.toString()
            }
        )
    }

    private fun fetchUserById(userId: Int) {
        executeNetworkRequest(
            request = { repository.getUserById(userId) },
            onSuccess = { user ->
                val sb = StringBuilder()
                sb.appendLine("✅ 获取用户详情成功:")
                sb.appendLine("ID: ${user.id}")
                sb.appendLine("用户名: ${user.username}")
                sb.appendLine("邮箱: ${user.email}")
                tvResult.text = sb.toString()
            }
        )
    }

    private fun loginTest() {
        executeNetworkRequest(
            request = { repository.login("testuser", "password123") },
            onSuccess = { response ->
                val sb = StringBuilder()
                sb.appendLine("✅ 登录成功:")
                sb.appendLine("Token: ${response.token}")
                sb.appendLine("用户ID: ${response.user.id}")
                sb.appendLine("用户名: ${response.user.username}")
                sb.appendLine("邮箱: ${response.user.email}")
                tvResult.text = sb.toString()
            }
        )
    }

    private fun createNewUser() {
        executeNetworkRequest(
            request = {
                val newUser = User(
                    id = 0,
                    username = "newuser_${System.currentTimeMillis()}",
                    email = "newuser@example.com"
                )
                repository.createUser(newUser)
            },
            onSuccess = { user ->
                val sb = StringBuilder()
                sb.appendLine("✅ 创建用户成功:")
                sb.appendLine("ID: ${user.id}")
                sb.appendLine("用户名: ${user.username}")
                sb.appendLine("邮箱: ${user.email}")
                tvResult.text = sb.toString()
            }
        )
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    /**
     * 通用网络请求处理函数
     * @param request 网络请求suspend函数
     * @param onSuccess 成功回调，接收结果数据
     * @param onErrorText 错误时的显示文本构建函数（可选，默认显示错误信息）
     * @param onError 错误处理回调（可选，如果提供则完全自定义错误处理，否则使用默认处理）
     * 
     * 使用示例：
     * 1. 使用默认错误处理：
     *    executeNetworkRequest(
     *        request = { repository.getUsers() },
     *        onSuccess = { users -> /* 处理成功 */ }
     *    )
     * 
     * 2. 自定义错误文本：
     *    executeNetworkRequest(
     *        request = { repository.getUsers() },
     *        onSuccess = { users -> /* 处理成功 */ },
     *        onErrorText = { error -> "自定义错误: ${error.message}" }
     *    )
     * 
     * 3. 完全自定义错误处理：
     *    executeNetworkRequest(
     *        request = { repository.getUsers() },
     *        onSuccess = { users -> /* 处理成功 */ },
     *        onError = { error ->
     *            // 自定义错误处理逻辑
     *            Log.e("Network", "Error: ${error.message}")
     *            tvResult.text = "发生错误"
     *        }
     *    )
     */
    private fun <T> executeNetworkRequest(
        request: suspend () -> Result<T>,
        onSuccess: (T) -> Unit,
        onErrorText: ((Throwable) -> String)? = null,
        onError: ((Throwable) -> Unit)? = null
    ) {
        showLoading(true)
        CoroutineScope(Dispatchers.Main).launch {
            val result = request()
            showLoading(false)
            
            result.onSuccess { data ->
                onSuccess(data)
            }.onFailure { error ->
                // 如果提供了自定义错误处理，则使用自定义处理
                if (onError != null) {
                    onError(error)
                } else {
                    // 否则使用默认错误处理
                    val errorText = onErrorText?.invoke(error) ?: "❌ 错误: ${error.message}"
                    tvResult.text = errorText
                    Toast.makeText(this@MainActivity, error.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}