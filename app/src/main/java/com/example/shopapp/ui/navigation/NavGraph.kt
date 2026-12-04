
package com.example.shopapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.shopapp.repository.SettingsRepository
import com.example.shopapp.ui.screens.CartScreen
import com.example.shopapp.ui.screens.MainMenuScreen
import com.example.shopapp.ui.screens.ProductDetailsScreen
import com.example.shopapp.ui.screens.SettingsScreen
import com.example.shopapp.ui.viewmodel.CartViewModel
import com.example.shopapp.ui.viewmodel.ProductDetailsViewModel
import com.example.shopapp.ui.viewmodel.ProductsViewModel
import com.example.shopapp.ui.viewmodel.SettingsViewModel
import com.example.shopapp.ui.viewmodel.SettingsViewModelFactory
import android.widget.Toast
import com.example.shopapp.ui.screens.ReceiptScreen
import com.example.shopapp.ui.viewmodel.ReceiptViewModel
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.shopapp.model.Receipt
import com.example.shopapp.ui.viewmodel.PdfExportViewModel
import com.example.shopapp.ui.viewmodel.PdfSaveState


private object Routes {
    const val MAIN = "main"
    const val DETAILS = "product_details/{productId}"
    const val CART = "cart"
    const val SETTINGS = "settings"
    const val RECEIPT = "receipt/{orderId}"

    fun receipt(orderId: Long) = "receipt/$orderId"

    fun details(productId: Int) = "product_details/$productId"
}

@Composable
fun ShopNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.MAIN
    ) {
        composable(Routes.MAIN) {
            val cartViewModel: CartViewModel = viewModel()
            val cartState by cartViewModel.uiState.collectAsState()

            val productsViewModel: ProductsViewModel = viewModel()
            val productsState by productsViewModel.uiState.collectAsState()

            val context = LocalContext.current

            val settingsRepository = remember {
                SettingsRepository(context)
            }

            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(settingsRepository)
            )

            val settings by settingsViewModel.settings.collectAsState()

            MainMenuScreen(
                state = productsState,
                onRetry = productsViewModel::loadProducts,
                cartCount = cartState.totalCount,
                onProductClick = { product ->
                    navController.navigate(Routes.details(product.id))
                },
                onCartClick = {
                    navController.navigate(Routes.CART)
                },
                onSettingsClick = {
                    navController.navigate(Routes.SETTINGS)
                },
                onAddToCart = cartViewModel::onAddToCart,
                sortOrder = settings.sortOrder
            )
        }

        composable(Routes.CART) {
            val cartViewModel: CartViewModel = viewModel()

            CartScreen(
                viewModel = cartViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onOrderCreated = { orderId ->
                    navController.navigate(Routes.receipt(orderId)) {
                        popUpTo(Routes.CART) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(
            route = Routes.RECEIPT,
            arguments = listOf(
                navArgument("orderId") {
                    type = NavType.LongType
                }
            )
        ) {
            val receiptViewModel: ReceiptViewModel = viewModel()
            val state by receiptViewModel.uiState.collectAsState()
            val context = LocalContext.current

            val pdfViewModel: PdfExportViewModel = viewModel()
            val pdfState by pdfViewModel.state.collectAsState()
            var pendingReceipt by remember { mutableStateOf<Receipt?>(null) }

            val saveLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.CreateDocument("application/pdf")
            ) { uri: Uri? ->
                pendingReceipt?.let {
                    pdfViewModel.onLocationChosen(uri, it, context.contentResolver)
                }
            }

            LaunchedEffect(pdfState) {
                when (val s = pdfState) {
                    is PdfSaveState.Success -> {
                        Toast.makeText(context, "PDF saved", Toast.LENGTH_SHORT).show()
                        pdfViewModel.onMessageShown()
                    }
                    is PdfSaveState.Error -> {
                        Toast.makeText(context, "Error: ${s.message}", Toast.LENGTH_LONG).show()
                        pdfViewModel.onMessageShown()
                    }
                    else -> Unit
                }
            }

            ReceiptScreen(
                state = state,
                onBackToShop = {
                    navController.popBackStack(Routes.MAIN, inclusive = false)
                },
                onDownloadPdf = { receipt ->
                    pendingReceipt = receipt
                    saveLauncher.launch("Wearify-${receipt.orderId}.pdf")
                }
            )
        }

        composable(Routes.SETTINGS) {
            val context = LocalContext.current

            val settingsRepository = remember(context) {
                SettingsRepository(context)
            }

            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(settingsRepository)
            )

            SettingsScreen(
                viewModel = settingsViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Routes.DETAILS,
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val productId = requireNotNull(
                backStackEntry.arguments?.getInt("productId")
            )

            val productViewModel: ProductDetailsViewModel = viewModel(
                key = "product_details_$productId",
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(
                        modelClass: Class<T>
                    ): T {
                        return ProductDetailsViewModel(productId) as T
                    }
                }
            )

            ProductDetailsScreen(
                viewModel = productViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
