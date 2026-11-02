package com.example.detalle_sant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.detalle_sant.data.UserManager
import com.example.detalle_sant.ui.CreateDetailScreen
import com.example.detalle_sant.ui.CreateSignatureScreen
import com.example.detalle_sant.ui.HistoryScreen
import com.example.detalle_sant.ui.HomeScreen
import com.example.detalle_sant.ui.CustomersListScreen
import com.example.detalle_sant.ui.LoginScreen
import com.example.detalle_sant.ui.ProfileScreen
import com.example.detalle_sant.ui.RegisterScreen
import com.example.detalle_sant.ui.SignaturesListScreen
import com.example.detalle_sant.ui.theme.Detalle_SantTheme
import kotlinx.coroutines.flow.firstOrNull

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Detalle_SantTheme {
                val navController = rememberNavController()
                val context = LocalContext.current
                val userManager = remember { UserManager(context) }

                var startDestination by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    val userName = userManager.userNameFlow.firstOrNull()
                    startDestination = if (!userName.isNullOrBlank()) "home" else "login"
                }

                val userName by userManager.userNameFlow.collectAsState(initial = null)

                if (startDestination != null) {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = startDestination!!,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("login") {
                                LoginScreen(
                                    onNavigateToRegister = { navController.navigate("register") },
                                    onNavigateToHome = { navController.navigate("home") { popUpTo("login") { inclusive = true } } }
                                )
                            }
                            composable("register") { RegisterScreen(onNavigateToLogin = { navController.popBackStack() }) }
                            composable("home") {
                                HomeScreen(
                                    userName = userName,
                                    onLogout = { navController.navigate("login") { popUpTo("home") { inclusive = true } } },
                                    onNavigateToProfile = { navController.navigate("profile") },
                                    onNavigateToHistory = { navController.navigate("history") },
                                    onNavigateToCreateDetail = { navController.navigate("create_detail") },
                                    onNavigateToSignatures = { navController.navigate("signatures_list") },
                                    onNavigateToCustomers = { navController.navigate("customers_list") }
                                )
                            }
                            composable("profile") { ProfileScreen(onNavigateUp = { navController.navigateUp() }) }
                            composable("history") {
                                HistoryScreen(
                                    onNavigateUp = { navController.navigateUp() },
                                    onEditDetail = { detailId ->
                                        navController.navigate("create_detail/$detailId")
                                    }
                                )
                            }
                            composable("signatures_list") {
                                SignaturesListScreen(
                                    onNavigateUp = { navController.navigateUp() },
                                    onEditSignature = { signatureId ->
                                        navController.navigate("edit_signature/$signatureId")
                                    }
                                )
                            }
                            composable("customers_list") {
                                CustomersListScreen(onNavigateUp = { navController.navigateUp() })
                            }
                            // Ruta para Crear (sin ID)
                            composable("create_detail") {
                                CreateDetailScreen(
                                    onNavigateUp = { navController.navigateUp() },
                                    onCreateSignature = { role ->
                                        navController.navigate("create_signature/${role.name}")
                                    },
                                    detailId = null
                                )
                            }
                            // Ruta para Editar (con ID)
                            composable(
                                route = "create_detail/{detailId}",
                                arguments = listOf(navArgument("detailId") { type = NavType.LongType })
                            ) {
                                val detailId = it.arguments?.getLong("detailId")
                                CreateDetailScreen(
                                    onNavigateUp = { navController.navigateUp() },
                                    onCreateSignature = { role ->
                                        navController.navigate("create_signature/${role.name}")
                                    },
                                    detailId = detailId
                                )
                            }
                            composable(
                                route = "create_signature/{role}",
                                arguments = listOf(navArgument("role") { type = NavType.StringType })
                            ) {
                                val role = it.arguments?.getString("role")
                                CreateSignatureScreen(
                                    roleName = role,
                                    onNavigateUp = { navController.navigateUp() }
                                )
                            }
                            composable(
                                route = "edit_signature/{signatureId}",
                                arguments = listOf(navArgument("signatureId") { type = NavType.LongType })
                            ) {
                                val signatureId = it.arguments?.getLong("signatureId")
                                CreateSignatureScreen(
                                    roleName = null,
                                    onNavigateUp = { navController.navigateUp() },
                                    signatureId = signatureId
                                )
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
            }
        }
    }
}