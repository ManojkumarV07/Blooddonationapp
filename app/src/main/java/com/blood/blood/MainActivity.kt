package com.blood.blood

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.OnBackPressedCallback
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Phone
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.blood.blood.ui.theme.BloodTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.blood.blood.data.AppDatabase
import com.blood.blood.data.User
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.delay
import androidx.compose.material.icons.filled.History
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.blood.blood.data.SessionManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase
    private lateinit var sessionManager: SessionManager
    private var backPressedTime = 0L
    private val backPressInterval = 5000L // 5 seconds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            // First try to initialize database normally
            database = AppDatabase.getDatabase(this)
            android.util.Log.d("MainActivity", "Database initialized successfully")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Database initialization failed: ${e.message}")
            try {
                // If that fails, try to delete and recreate
                deleteDatabase("blood_donation_database")
                android.util.Log.d("MainActivity", "Deleted existing database")
                database = AppDatabase.getDatabase(this)
                android.util.Log.d("MainActivity", "Database recreated successfully")
            } catch (e2: Exception) {
                android.util.Log.e("MainActivity", "Database recreation failed: ${e2.message}")
                // If still fails, show error and exit
                Toast.makeText(this, "Failed to initialize database. Please reinstall the app.", Toast.LENGTH_LONG).show()
                finish()
                return
            }
        }
        
        sessionManager = SessionManager(this)
        enableEdgeToEdge()
        
        // Handle back press using OnBackPressedCallback
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (backPressedTime + backPressInterval > System.currentTimeMillis()) {
                    finish()
                } else {
                    Toast.makeText(this@MainActivity, "Press back again to exit", Toast.LENGTH_SHORT).show()
                    backPressedTime = System.currentTimeMillis()
                }
            }
        })
        
        setContent {
            BloodTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val snackbarHostState = remember { SnackbarHostState() }
                    val scope = rememberCoroutineScope()
                    var isLoginScreen by remember { mutableStateOf(true) }
                    var isAdminLogin by remember { mutableStateOf(false) }
                    var isAdminDashboard by remember { mutableStateOf(false) }
                    var isUserHome by remember { mutableStateOf(false) }
                    var currentUser by remember { mutableStateOf<User?>(null) }

                    // Check for existing user session
                    LaunchedEffect(Unit) {
                        val sessionManager = SessionManager(this@MainActivity)
                        if (sessionManager.isLoggedIn()) {
                            val email = sessionManager.getUserEmail()
                            val password = sessionManager.getUserPassword()
                            if (email != null && password != null) {
                                val user = database.userDao().getUser(email, password)
                                if (user != null) {
                                    currentUser = user
                                    if (user.isAdmin) {
                                        isAdminDashboard = true
                                    } else {
                                        isUserHome = true
                                    }
                                    isLoginScreen = false
                                }
                            }
                        }
                    }

                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { padding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                        ) {
                            if (isUserHome) {
                                UserHomeScreen(
                                    userName = currentUser?.name ?: "User",
                                    onLogout = {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Successfully logged out")
                                        }
                                        isUserHome = false
                                        isLoginScreen = true
                                        currentUser = null
                                        sessionManager.clearUserSession()
                                    },
                                    onAdminLogin = {
                                        isUserHome = false
                                        isAdminLogin = true
                                    },
                                    database = database
                                )
                            } else if (isAdminDashboard) {
                                AdminDashboardScreen(
                                    onLogoutClick = { 
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Successfully logged out")
                                        }
                                        isAdminDashboard = false
                                        isAdminLogin = false
                                        isLoginScreen = true
                                        currentUser = null
                                        sessionManager.clearUserSession()
                                    },
                                    database = database,
                                    sessionManager = sessionManager
                                )
                            } else if (isAdminLogin) {
                                AdminLoginScreen(
                                    onBackToLogin = { 
                                        if (sessionManager.isLoggedIn()) {
                                            isAdminLogin = false
                                            isUserHome = true
                                        } else {
                                            isAdminLogin = false
                                            isLoginScreen = true
                                        }
                                    },
                                    onLoginSuccess = { 
                                        isAdminDashboard = true
                                        isAdminLogin = false
                                        // Don't save admin session
                                    },
                                    database = database,
                                    sessionManager = sessionManager
                                )
                            } else if (isLoginScreen) {
                                LoginScreen(
                                    onLogin = { user ->
                                        currentUser = user
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Login successful!")
                                            isUserHome = true
                                        }
                                        sessionManager.saveUserSession(user)
                                    },
                                    database = database,
                                    onAdminClick = { isAdminLogin = true },
                                    onSignUpClick = { isLoginScreen = false }
                                )
                            } else {
                                SignUpScreen(
                                    onSignUpClick = { name, email, password ->
                                        scope.launch {
                                            val existingUser = database.userDao().getUserByEmail(email)
                                            if (existingUser != null) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Email already registered")
                                                }
                                            } else {
                                                val user = User(
                                                    name = name,
                                                    email = email,
                                                    password = password,
                                                    isAdmin = false
                                                )
                                                database.userDao().insertUser(user)
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Sign up successful!")
                                                }
                                                isLoginScreen = true
                                            }
                                        }
                                    },
                                    onBackClick = { isLoginScreen = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(
    onLogin: (User) -> Unit,
    database: AppDatabase,
    onAdminClick: () -> Unit,
    onSignUpClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Admin Login Button at the top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 16.dp)
        ) {
            TextButton(
                onClick = onAdminClick,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFE53935)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Icon",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
    Text(
                        text = "Admin Login",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Center content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Blood Drop and Heart Icon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Blood Drop",
                        modifier = Modifier.size(48.dp),
                        tint = Color(0xFFE53935)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Donate Blood,\nSave Lives",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFFE53935),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = "Welcome Back",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 8.dp),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Sign in to continue",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 32.dp),
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { 
                        email = it
                    },
                    label = { Text("Email") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Email Icon",
                            tint = Color(0xFFE53935)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    singleLine = true,
                    isError = showError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE53935),
                        focusedLabelColor = Color(0xFFE53935),
                        errorBorderColor = Color(0xFFE53935),
                        errorLabelColor = Color(0xFFE53935)
                    )
                )
                
                if (showError) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFE53935),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, bottom = 8.dp),
                        textAlign = TextAlign.Start
                    )
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = { 
                        password = it
                    },
                    label = { Text("Password") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Password Icon",
                            tint = Color(0xFFE53935)
                        )
                    },
                    trailingIcon = {
                        TextButton(
                            onClick = { passwordVisible = !passwordVisible },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color(0xFFE53935)
                            )
                        ) {
                            Text(
                                text = if (passwordVisible) "Hide" else "Show",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    singleLine = true,
                    isError = showError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE53935),
                        focusedLabelColor = Color(0xFFE53935),
                        errorBorderColor = Color(0xFFE53935),
                        errorLabelColor = Color(0xFFE53935)
                    )
                )
                
                if (showError) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFE53935),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, bottom = 16.dp),
                        textAlign = TextAlign.Start
                    )
                }

                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            showError = true
                            errorMessage = "Please enter both email and password"
                        } else {
                            scope.launch {
                                val user = database.userDao().getUser(email, password)
                                if (user != null) {
                                    onLogin(user)
                                } else {
                                    showError = true
                                    errorMessage = "Invalid email or password"
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE53935)
                    )
                ) {
                    Text(
                        "Login",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onSignUpClick) {
                    Text(
                        text = "Don't have an account? Sign up",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE53935)
                    )
                }
            }
        }
    }
}

@Composable
fun AdminLoginScreen(
    onBackToLogin: () -> Unit,
    onLoginSuccess: () -> Unit,
    database: AppDatabase,
    sessionManager: SessionManager
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val currentAdminEmail = "manojkumarvk23@gmail.com" // Super admin email
    val superAdminPassword = "qwertyuiop" // Super admin password

    // Ensure super admin account exists
    LaunchedEffect(Unit) {
        try {
            val superAdmin = database.userDao().getUser(currentAdminEmail, superAdminPassword)
            if (superAdmin == null) {
                // Create super admin account if it doesn't exist
                val newAdmin = User(
                    email = currentAdminEmail,
                    name = "Super Admin",
                    password = superAdminPassword,
                    isAdmin = true
                )
                database.userDao().insertUser(newAdmin)
            }
        } catch (e: Exception) {
            loginError = "Error initializing admin account"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Back to Login Button at the top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 16.dp)
        ) {
            TextButton(
                onClick = {
                    try {
                        if (sessionManager.isLoggedIn()) {
                            onBackToLogin()
                        } else {
                            onBackToLogin()
                        }
                    } catch (e: Exception) {
                        onBackToLogin()
                    }
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFE53935)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back Icon",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (sessionManager.isLoggedIn()) "Back to Home" else "Back to Login",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Center content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Admin Icon and Title
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Icon",
                        modifier = Modifier.size(48.dp),
                        tint = Color(0xFFE53935)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Admin",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFFE53935),
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Admin Login",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 8.dp),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Sign in to access admin panel",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 32.dp),
                    textAlign = TextAlign.Center
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { 
                            email = it
                            emailError = ""
                            loginError = ""
                        },
                        label = { Text("Email") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Email Icon",
                                tint = Color(0xFFE53935)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        singleLine = true,
                        isError = emailError.isNotEmpty() || loginError.isNotEmpty(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFE53935),
                            focusedLabelColor = Color(0xFFE53935),
                            errorBorderColor = Color(0xFFE53935),
                            errorLabelColor = Color(0xFFE53935)
                        )
                    )
                    
                    if (emailError.isNotEmpty()) {
                        Text(
                            text = emailError,
                            color = Color(0xFFE53935),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, bottom = 8.dp),
                            textAlign = TextAlign.Start
                        )
                    }

                    OutlinedTextField(
                        value = password,
                        onValueChange = { 
                            password = it
                            passwordError = ""
                            loginError = ""
                        },
                        label = { Text("Password") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Password Icon",
                                tint = Color(0xFFE53935)
                            )
                        },
                        trailingIcon = {
                            TextButton(
                                onClick = { passwordVisible = !passwordVisible },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = Color(0xFFE53935)
                                )
                            ) {
                                Text(
                                    text = if (passwordVisible) "Hide" else "Show",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        singleLine = true,
                        isError = passwordError.isNotEmpty() || loginError.isNotEmpty(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFE53935),
                            focusedLabelColor = Color(0xFFE53935),
                            errorBorderColor = Color(0xFFE53935),
                            errorLabelColor = Color(0xFFE53935)
                        )
                    )
                    
                    if (passwordError.isNotEmpty()) {
                        Text(
                            text = passwordError,
                            color = Color(0xFFE53935),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, bottom = 8.dp),
                            textAlign = TextAlign.Start
                        )
                    }
                    
                    if (loginError.isNotEmpty()) {
                        Text(
                            text = loginError,
                            color = Color(0xFFE53935),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, bottom = 16.dp),
                            textAlign = TextAlign.Start
                        )
                    }

                    Button(
                        onClick = {
                            if (validateLoginInput(email, password, { emailError = it }, { passwordError = it })) {
                                isLoading = true
                                scope.launch {
                                    try {
                                        // Check if it's the super admin
                                        if (email == currentAdminEmail && password == superAdminPassword) {
                                            onLoginSuccess()
                                        } else {
                                            // Check for regular admin
                                            val user = database.userDao().getUser(email, password)
                                            if (user != null && user.isAdmin) {
                                                onLoginSuccess()
                                            } else {
                                                loginError = "Invalid admin credentials"
                                            }
                                        }
                                    } catch (e: Exception) {
                                        loginError = "Error during login"
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE53935)
                        ),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Text(
                                "Login",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserHomeScreen(
    userName: String,
    onLogout: () -> Unit,
    onAdminLogin: () -> Unit,
    database: AppDatabase
) {
    var showAddDonor by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val users by database.userDao().getAllUsers().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    DashboardScreen(
        userName = userName,
        onLogout = onLogout,
        onAdminLogin = onAdminLogin,
        onAddDonor = { showAddDonor = true },
        onViewHistory = { showHistory = true },
        onSearchBlood = { /* Implementation needed */ },
        database = database
    )

    if (showAddDonor) {
        AddDonorDialog(
            onDismiss = { showAddDonor = false },
            onAddDonor = { name, email, bloodType, phoneNumber ->
                scope.launch {
                    try {
                        val existingUser = database.userDao().getUserByEmail(email)
                        if (existingUser != null) {
                            showError = true
                            errorMessage = "Email already registered"
                        } else {
                            val newUser = User(
                                name = name,
                                email = email,
                                password = "default",
                                isAdmin = false,
                                bloodType = bloodType,
                                phoneNumber = phoneNumber
                            )
                            database.userDao().insertUser(newUser)
                            showSuccess = true
                            showAddDonor = false
                        }
                    } catch (e: Exception) {
                        showError = true
                        errorMessage = "Error adding donor: ${e.message}"
                    }
                }
            }
        )
    }

    if (showHistory) {
        HistoryDialog(
            users = users,
            onDismiss = { showHistory = false }
        )
    }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { showSuccess = false },
            title = { Text("Success") },
            text = { Text("Donor added successfully!") },
            confirmButton = {
                TextButton(onClick = { showSuccess = false }) {
                    Text("OK")
                }
            }
        )
    }

    if (showError) {
        AlertDialog(
            onDismissRequest = { showError = false },
            title = { Text("Error") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showError = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun UserListDialog(
    users: List<User>,
    onDismiss: () -> Unit,
    isManageUsers: Boolean = false,
    onDeleteUser: (User) -> Unit = {}
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isManageUsers) "Manage Users" else "Total Users (${users.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
            ) {
                items(users) { user ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (user.bloodType.isNotEmpty()) {
                                    Text(
                                        text = "Blood Type: ${user.bloodType}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Text(
                                    text = "Joined: ${dateFormat.format(user.createdAt)}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (user.isAdmin) {
                                    Text(
                                        text = "Admin",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            if (isManageUsers && !user.isAdmin) {
                                IconButton(
                                    onClick = { onDeleteUser(user) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete User",
                                        tint = Color(0xFFE53935)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun StatisticsCard(
    title: String,
    count: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFCE4EC)
        ),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFE53935)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = count,
                style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFFE53935),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AdminDashboardScreen(
    onLogoutClick: () -> Unit,
    database: AppDatabase,
    sessionManager: SessionManager
) {
    var showAddAdmin by remember { mutableStateOf(false) }
    var showUserList by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var showAdminManagement by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf<User?>(null) }
    val scope = rememberCoroutineScope()
    val currentAdminEmail = "manojkumarvk23@gmail.com" // Super admin email
    val superAdminPassword = "qwertyuiop" // Super admin password
    val users by database.userDao().getAllUsers().collectAsState(initial = emptyList())

    // Ensure super admin account exists
    LaunchedEffect(Unit) {
        try {
            // First check if the super admin exists
            val existingAdmin = database.userDao().getUserByEmail(currentAdminEmail)
            if (existingAdmin == null) {
                // Create super admin account if it doesn't exist
                val newAdmin = User(
                    email = currentAdminEmail,
                    name = "Super Admin",
                    password = superAdminPassword,
                    isAdmin = true
                )
                database.userDao().insertUser(newAdmin)
                successMessage = "Super admin account created successfully"
                showSuccessDialog = true
            }
            isLoading = false
        } catch (e: Exception) {
            errorMessage = "Error initializing admin account: ${e.message}"
            showErrorDialog = true
            isLoading = false
        }
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = Color(0xFFE53935)
            )
        }
        return
    }

    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("Error") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(
                    onClick = { showErrorDialog = false },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFE53935)
                    )
                ) {
                    Text("OK")
                }
            }
        )
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("Success") },
            text = { Text(successMessage) },
            confirmButton = {
                TextButton(
                    onClick = { showSuccessDialog = false },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFE53935)
                    )
                ) {
                    Text("OK")
                }
            }
        )
    }

    if (showDeleteConfirmation != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = null },
            title = { Text("Confirm Deletion") },
            text = { 
                Text("Are you sure you want to remove ${showDeleteConfirmation?.name}? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            try {
                                showDeleteConfirmation?.let { user ->
                                    database.userDao().deleteUser(user)
                                    successMessage = "User deleted successfully"
                                    showSuccessDialog = true
                                }
                            } catch (e: Exception) {
                                errorMessage = "Error deleting user"
                                showErrorDialog = true
                            }
                            showDeleteConfirmation = null
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFE53935)
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmation = null }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAddAdmin) {
        AddAdminDialog(
            onDismiss = { showAddAdmin = false },
            onAddAdmin = { name, email, password ->
                scope.launch {
                    val existingUser = database.userDao().getUserByEmail(email)
                    if (existingUser != null) {
                        // Show error that email is already registered
                    } else {
                        val newAdmin = User(
                            name = name,
                            email = email,
                            password = password,
                            isAdmin = true
                        )
                        database.userDao().insertUser(newAdmin)
                        showAddAdmin = false
                    }
                }
            }
        )
    } else if (showAdminManagement) {
        AdminManagementScreen(
            users = users,
            isSuperAdmin = currentAdminEmail == "manojkumarvk23@gmail.com",
            onAddAdmin = { showAddAdmin = true },
            onDeleteAdmin = { admin ->
                scope.launch {
                    try {
                        database.userDao().deleteUser(admin)
                        successMessage = "Admin removed successfully"
                        showSuccessDialog = true
                    } catch (e: Exception) {
                        errorMessage = "Error removing admin"
                        showErrorDialog = true
                    }
                }
            },
            onBack = { showAdminManagement = false }
        )
    } else {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header with admin icon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Icon",
                        modifier = Modifier.size(40.dp),
                        tint = Color(0xFFE53935)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Admin Dashboard",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFE53935),
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // Logout button below the header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    TextButton(
                        onClick = onLogoutClick,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color(0xFFE53935)
                        )
                    ) {
                        Text("Logout")
                    }
                }
                
                // User Management Button
                Button(
                    onClick = { showUserList = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE53935)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Manage Users",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Manage Users")
                    }
                }

                // Admin Management Button
                Button(
                    onClick = { showAdminManagement = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE53935)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Management",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Manage Admin Accounts")
                    }
                }

                // Dashboard content
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFCE4EC)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Welcome, Admin",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFFE53935),
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "You have successfully logged in to the admin dashboard.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE53935)
                        )
                    }
                }
                
                // Dashboard stats
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatisticsCard(
                        title = "Total Users",
                        count = users.size.toString(),
                        onClick = { showUserList = true }
                    )
                    StatisticsCard(
                        title = "Total Donations",
                        count = "0",
                        onClick = { /* TODO: Implement donations */ }
                    )
                }
                
                // Recent activity
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFCE4EC)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Recent Activity",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFE53935),
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        ActivityItem(
                            title = "New user registered",
                            description = "John Doe registered as a donor",
                            time = "2 hours ago"
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = Color(0xFFE53935).copy(alpha = 0.2f)
                        )
                        
                        ActivityItem(
                            title = "Blood donation completed",
                            description = "Sarah Smith donated blood",
                            time = "5 hours ago"
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = Color(0xFFE53935).copy(alpha = 0.2f)
                        )
                        
                        ActivityItem(
                            title = "Admin settings updated",
                            description = "Notification preferences changed",
                            time = "1 day ago"
                        )
                    }
                }
            }

            if (showUserList) {
                UserListDialog(
                    users = users,
                    onDismiss = { showUserList = false },
                    isManageUsers = true,
                    onDeleteUser = { user ->
                        scope.launch {
                            try {
                                database.userDao().deleteUser(user)
                                successMessage = "User deleted successfully"
                                showSuccessDialog = true
                            } catch (e: Exception) {
                                errorMessage = "Error deleting user"
                                showErrorDialog = true
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ActivityItem(
    title: String,
    description: String,
    time: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium
        )
        
        Text(
            text = time,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SignUpScreen(
    onSignUpClick: (String, String, String) -> Unit,
    onBackClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var confirmPasswordError by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Blood Drop and Heart Icon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Blood Drop",
                modifier = Modifier.size(48.dp),
                tint = Color(0xFFE53935)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Blood",
                style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFFE53935),
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 8.dp),
            textAlign = TextAlign.Center
        )

        Text(
            text = "Sign up to get started",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 32.dp),
            textAlign = TextAlign.Center
        )

        OutlinedTextField(
            value = name,
            onValueChange = { 
                name = it
                nameError = ""
            },
            label = { Text("Full Name") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Name Icon",
                    tint = Color(0xFFE53935)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            singleLine = true,
            isError = nameError.isNotEmpty(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFE53935),
                focusedLabelColor = Color(0xFFE53935),
                errorBorderColor = Color(0xFFE53935),
                errorLabelColor = Color(0xFFE53935)
            )
        )
        
        if (nameError.isNotEmpty()) {
            Text(
                text = nameError,
                color = Color(0xFFE53935),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, bottom = 8.dp),
                textAlign = TextAlign.Start
            )
        }

        OutlinedTextField(
            value = email,
            onValueChange = { 
                email = it
                emailError = ""
            },
            label = { Text("Email") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = "Email Icon",
                    tint = Color(0xFFE53935)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            singleLine = true,
            isError = emailError.isNotEmpty(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFE53935),
                focusedLabelColor = Color(0xFFE53935),
                errorBorderColor = Color(0xFFE53935),
                errorLabelColor = Color(0xFFE53935)
            )
        )
        
        if (emailError.isNotEmpty()) {
            Text(
                text = emailError,
                color = Color(0xFFE53935),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, bottom = 8.dp),
                textAlign = TextAlign.Start
            )
        }

        OutlinedTextField(
            value = password,
            onValueChange = { 
                password = it
                passwordError = ""
            },
            label = { Text("Password") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Password Icon",
                    tint = Color(0xFFE53935)
                )
            },
            trailingIcon = {
                TextButton(
                    onClick = { passwordVisible = !passwordVisible },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFE53935)
                    )
                ) {
                    Text(
                        text = if (passwordVisible) "Hide" else "Show",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            singleLine = true,
            isError = passwordError.isNotEmpty(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFE53935),
                focusedLabelColor = Color(0xFFE53935),
                errorBorderColor = Color(0xFFE53935),
                errorLabelColor = Color(0xFFE53935)
            )
        )
        
        if (passwordError.isNotEmpty()) {
            Text(
                text = passwordError,
                color = Color(0xFFE53935),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, bottom = 8.dp),
                textAlign = TextAlign.Start
            )
        }

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { 
                confirmPassword = it
                confirmPasswordError = ""
            },
            label = { Text("Confirm Password") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Confirm Password Icon",
                    tint = Color(0xFFE53935)
                )
            },
            trailingIcon = {
                TextButton(
                    onClick = { passwordVisible = !passwordVisible },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFE53935)
                    )
                ) {
                    Text(
                        text = if (passwordVisible) "Hide" else "Show",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            singleLine = true,
            isError = confirmPasswordError.isNotEmpty(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFE53935),
                focusedLabelColor = Color(0xFFE53935),
                errorBorderColor = Color(0xFFE53935),
                errorLabelColor = Color(0xFFE53935)
            )
        )
        
        if (confirmPasswordError.isNotEmpty()) {
            Text(
                text = confirmPasswordError,
                color = Color(0xFFE53935),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, bottom = 16.dp),
                textAlign = TextAlign.Start
            )
        }

        Button(
            onClick = {
                if (validateSignUpInputWithErrors(
                    name, email, password, confirmPassword,
                    { nameError = it },
                    { emailError = it },
                    { passwordError = it },
                    { confirmPasswordError = it }
                )) {
                    onSignUpClick(name, email, password)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFE53935)
            )
        ) {
            Text(
                "Sign Up",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onBackClick) {
            Text(
                text = "Already have an account? Login",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE53935)
            )
        }
    }
}

@Composable
fun AddAdminDialog(
    onDismiss: () -> Unit,
    onAddAdmin: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { 
                showSuccess = false
                onDismiss()
            },
            title = { Text("Success") },
            text = { Text("Admin added successfully!") },
            confirmButton = {
                TextButton(onClick = { 
                    showSuccess = false
                    onDismiss()
                }) {
                    Text("OK")
                }
            }
        )
        return
    }

    if (showError) {
        AlertDialog(
            onDismissRequest = { showError = false },
            title = { Text("Error") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showError = false }) {
                    Text("OK")
                }
            }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Admin") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Name Icon",
                            tint = Color(0xFFE53935)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE53935),
                        focusedLabelColor = Color(0xFFE53935)
                    )
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Email Icon",
                            tint = Color(0xFFE53935)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE53935),
                        focusedLabelColor = Color(0xFFE53935)
                    )
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Password Icon",
                            tint = Color(0xFFE53935)
                        )
                    },
                    trailingIcon = {
                        TextButton(
                            onClick = { passwordVisible = !passwordVisible },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color(0xFFE53935)
                            )
                        ) {
                            Text(
                                text = if (passwordVisible) "Hide" else "Show",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE53935),
                        focusedLabelColor = Color(0xFFE53935)
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isBlank() || email.isBlank() || password.isBlank()) {
                        showError = true
                        errorMessage = "Please fill in all fields"
                    } else if (!email.contains("@")) {
                        showError = true
                        errorMessage = "Please enter a valid email address"
                    } else {
                        onAddAdmin(name, email, password)
                        showSuccess = true
                    }
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFE53935)
                )
            ) {
                Text("Add Admin")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFE53935)
                )
            ) {
                Text("Cancel")
            }
        }
    )
}

private fun validateLoginInput(
    email: String, 
    password: String,
    setEmailError: (String) -> Unit,
    setPasswordError: (String) -> Unit
): Boolean {
    var isValid = true
    
    if (email.isEmpty()) {
        setEmailError("Email field cannot be empty")
        isValid = false
    } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        setEmailError("Please enter a valid email")
        isValid = false
    }
    
    if (password.isEmpty()) {
        setPasswordError("Password field cannot be empty")
        isValid = false
    } else if (password.length < 6) {
        setPasswordError("Password must be at least 6 characters")
        isValid = false
    }
    
    return isValid
}

private fun validateSignUpInputWithErrors(
    name: String, 
    email: String, 
    password: String, 
    confirmPassword: String,
    setNameError: (String) -> Unit,
    setEmailError: (String) -> Unit,
    setPasswordError: (String) -> Unit,
    setConfirmPasswordError: (String) -> Unit
): Boolean {
    var isValid = true
    
    if (name.isEmpty()) {
        setNameError("Name field cannot be empty")
        isValid = false
    }
    
    if (email.isEmpty()) {
        setEmailError("Email field cannot be empty")
        isValid = false
    } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        setEmailError("Please enter a valid email")
        isValid = false
    }
    
    if (password.isEmpty()) {
        setPasswordError("Password field cannot be empty")
        isValid = false
    } else if (password.length < 6) {
        setPasswordError("Password must be at least 6 characters")
        isValid = false
    }
    
    if (confirmPassword.isEmpty()) {
        setConfirmPasswordError("Confirm password field cannot be empty")
        isValid = false
    } else if (password != confirmPassword) {
        setConfirmPasswordError("Passwords do not match")
        isValid = false
    }
    
    return isValid
}

@Composable
fun DashboardScreen(
    userName: String,
    onLogout: () -> Unit,
    onAdminLogin: () -> Unit,
    onAddDonor: () -> Unit,
    onViewHistory: () -> Unit,
    onSearchBlood: () -> Unit,
    database: AppDatabase
) {
    var bloodStock by remember { mutableStateOf(mapOf<String, Int>()) }
    var showSearchDialog by remember { mutableStateOf(false) }
    val users by database.userDao().getAllUsers().collectAsState(initial = emptyList())

    // Calculate blood stock from users (only donors, not admins)
    LaunchedEffect(users) {
        val bloodCount = mutableMapOf<String, Int>()
        users.filter { !it.isAdmin && it.bloodType.isNotEmpty() }.forEach { user ->
            val bloodType = user.bloodType
            bloodCount[bloodType] = bloodCount.getOrDefault(bloodType, 0) + 1
        }
        bloodStock = bloodCount
    }

    // Show search dialog when QuickActionButton is clicked
    if (showSearchDialog) {
        SearchBloodDialog(
            users = users,
            onDismiss = { showSearchDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Welcome",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = userName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFE53935),
                    fontWeight = FontWeight.Bold
                )
            }
            Row {
                IconButton(
                    onClick = onAdminLogin,
                    modifier = Modifier
                        .size(40.dp)
                        .padding(end = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Login",
                        tint = Color(0xFFE53935)
                    )
                }
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Logout",
                        tint = Color(0xFFE53935)
                    )
                }
            }
        }

        // Total Donors Card (only count donors, not admins)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            elevation = CardDefaults.cardElevation(4.dp),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF44336))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "Total Blood Donors: ${users.count { !it.isAdmin && it.bloodType.isNotEmpty() }}",
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Blood Quantity by Type
        Text(
            text = "Blood Quantity by Type",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFB71C1C)
        )

        Spacer(modifier = Modifier.height(8.dp))

        BloodQuantityTable(bloodStock)

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickActionButton(
                icon = Icons.Default.Person,
                label = "Add Donor",
                onClick = onAddDonor
            )
            QuickActionButton(
                icon = Icons.Default.History,
                label = "View History",
                onClick = onViewHistory
            )
            QuickActionButton(
                icon = Icons.Default.Search,
                label = "Search Blood",
                onClick = { showSearchDialog = true }
            )
        }
    }
}

@Composable
fun BloodQuantityTable(bloodStock: Map<String, Int>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Blood Type", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            Text("Quantity", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        }

        HorizontalDivider(color = Color.White, thickness = 2.dp)

        val bloodTypes = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

        bloodTypes.forEach { type ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(type, fontSize = 16.sp, color = Color.White)
                Text(bloodStock[type]?.toString() ?: "0", fontSize = 16.sp, color = Color.White)
            }
            HorizontalDivider(color = Color.White, thickness = 1.dp)
        }
    }
}

@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Card(
            modifier = Modifier.size(64.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFCE4EC)
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color(0xFFE53935),
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFE53935)
        )
    }
}

@Composable
fun AdminManagementScreen(
    users: List<User>,
    isSuperAdmin: Boolean,
    onAddAdmin: () -> Unit,
    onDeleteAdmin: (User) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBack,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFE53935)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Back to Dashboard")
                }
            }
            Text(
                text = "Admin Management",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFFE53935),
                fontWeight = FontWeight.Bold
            )
        }

        // Add Admin Button (only for super admin)
        if (isSuperAdmin) {
            Button(
                onClick = onAddAdmin,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE53935)
                )
            ) {
                Text("Add New Admin")
            }
        }

        // Admin List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(users.filter { it.isAdmin }) { admin ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFCE4EC)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = admin.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = admin.email,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (isSuperAdmin) {
                            Text(
                                text = "Password: ${admin.password}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        if (isSuperAdmin && admin.email != "manojkumarvk23@gmail.com") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onDeleteAdmin(admin) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFE53935)
                                )
                            ) {
                                Text("Remove Admin")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBloodDialog(
    users: List<User>,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredUsers = users.filter { 
        !it.isAdmin && 
        it.bloodType.isNotEmpty() && 
        (searchQuery.isEmpty() || it.bloodType.contains(searchQuery, ignoreCase = true))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Search Blood Availability",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search by Blood Type") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color(0xFFE53935)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE53935),
                        focusedLabelColor = Color(0xFFE53935)
                    )
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                ) {
                    if (filteredUsers.isEmpty()) {
                        item {
                            Text(
                                text = if (searchQuery.isEmpty()) 
                                    "No donors found" 
                                else 
                                    "No donors found with blood type: $searchQuery",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        items(filteredUsers) { user ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Blood Type: ${user.bloodType}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Phone: ${user.phoneNumber}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Email: ${user.email}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun AddDonorDialog(
    onDismiss: () -> Unit,
    onAddDonor: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var bloodType by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    val bloodTypes = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Donor") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Name Icon",
                            tint = Color(0xFFE53935)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE53935),
                        focusedLabelColor = Color(0xFFE53935)
                    )
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Email Icon",
                            tint = Color(0xFFE53935)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE53935),
                        focusedLabelColor = Color(0xFFE53935)
                    )
                )
                Box {
                    OutlinedTextField(
                        value = bloodType,
                        onValueChange = { bloodType = it },
                        label = { Text("Blood Type") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.LocalHospital,
                                contentDescription = "Blood Type Icon",
                                tint = Color(0xFFE53935)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFE53935),
                            focusedLabelColor = Color(0xFFE53935)
                        ),
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expanded = true }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Select Blood Type",
                                    tint = Color(0xFFE53935)
                                )
                            }
                        }
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        bloodTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    bloodType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Phone Number") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Phone Icon",
                            tint = Color(0xFFE53935)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE53935),
                        focusedLabelColor = Color(0xFFE53935)
                    )
                )
                if (showError) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFE53935),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isBlank() || email.isBlank() || bloodType.isBlank() || phoneNumber.isBlank()) {
                        showError = true
                        errorMessage = "Please fill in all fields"
                    } else if (!email.contains("@")) {
                        showError = true
                        errorMessage = "Please enter a valid email address"
                    } else {
                        onAddDonor(name, email, bloodType, phoneNumber)
                    }
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFE53935)
                )
            ) {
                Text("Add Donor")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFE53935)
                )
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun HistoryDialog(
    users: List<User>,
    onDismiss: () -> Unit
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Donation History",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
            ) {
                items(users.filter { !it.isAdmin && it.bloodType.isNotEmpty() }) { user ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Blood Type: ${user.bloodType}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Phone: ${user.phoneNumber}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Email: ${user.email}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Joined: ${dateFormat.format(user.createdAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}