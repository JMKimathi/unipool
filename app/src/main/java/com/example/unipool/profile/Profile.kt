package com.example.unipool.profile

import androidx.compose.material3.MaterialTheme
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.unipool.auth.Role
import com.example.unipool.navigation.Routes
import com.example.unipool.splash.SplashViewModel
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Profile(navController: NavController, email: String) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val splashViewModel: SplashViewModel = viewModel()

    val user by splashViewModel.user.collectAsState()
    val userName by splashViewModel.userName.collectAsState()
    val userEmail by splashViewModel.userEmail.collectAsState()
    val userPhone by splashViewModel.userPhoneNumber.collectAsState()

    LaunchedEffect(email) {
        val fetchedUser = splashViewModel.checkUserRoleByEmail(email)
        if (fetchedUser == null) {
            Toast.makeText(context, "User role not found", Toast.LENGTH_SHORT)
                .show()
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hello, ${user?.name ?: "User"}!") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FilledIconButton(
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Color(0xFFD32F2F),
                            contentColor = Color.White
                        ),
                        onClick = {
                        scope.launch {
                            try {
                                supabaseClient.auth.signOut()
                                Toast.makeText(context, "Logged out", Toast.LENGTH_SHORT).show()
                                navController.navigate(Routes.LOGIN) {
                                    popUpTo(Routes.PROFILE) { inclusive = true }
                                }
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Logout failed: ${e.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar Icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile Picture",
                    tint = Color.Gray,
                    modifier = Modifier.size(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (user != null) {
                ProfileDetailRow(
                    label = "Name",
                    value = userName,
                    icon = Icons.Default.Person,
                    onTextChange = splashViewModel::onNameChange
                )
                ProfileDetailRow(
                    label = "Email",
                    value = userEmail,
                    icon = Icons.Default.Email,
                    onTextChange = splashViewModel::onEmailChange
                )
                ProfileDetailRow(
                    label = "Phone Number",
                    value = userPhone,
                    icon = Icons.Default.Phone,
                    onTextChange = splashViewModel::onPhoneNumberChange
                )
                ProfileDetailRow(
                    label = "Role",
                    value = user!!.role,
                    icon = Icons.Default.Info,
                    onTextChange = {}
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val role = user?.role ?: ""
                        if (role.isNotBlank()) {
                            if (role == Role.DRIVER.name) {
                                navController.navigate(Routes.DRIVER_UPDATE)
                            } else {
                                navController.navigate(Routes.CUSTOMER_UPDATE)
                            }
                        } else {
                            Toast.makeText(context, "User role not found", Toast.LENGTH_SHORT)
                                .show()
                        }

                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Update, contentDescription = "Update Profile")
                    Spacer(Modifier.width(8.dp))
                    if (user!!.role == Role.DRIVER.name) {
                        Text(
                            "Update Driver Profile",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    } else {
                        Text(
                            "Update Customer Profile",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            } else {
                Text("Loading profile...", modifier = Modifier.padding(top = 24.dp))
            }
        }
    }
}

@Composable
fun ProfileDetailRow(
    label: String,
    value: String,
    icon: ImageVector,
    onTextChange: (String) -> Unit = {}
) {
    OutlinedTextField(
        value = value,
        onValueChange = onTextChange, // ✅ FIXED LINE
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        leadingIcon = { Icon(icon, contentDescription = null) }
    )
}

@Preview(showBackground = true)
@Composable
fun ProfileDetailRowPreview() {
    ProfileDetailRow(label = "Name", value = "John Doe", icon = Icons.Default.Person)
}