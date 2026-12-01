package com.sadaqat.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    data object Lock : Screen("lock")
    data object Home : Screen("home")
    data object Donors : Screen("donors")
    data object Expenses : Screen("expenses")
    data object Reports : Screen("reports")
    data object Settings : Screen("settings")
    data object AddDonor : Screen("add_donor")
    data object AddExpense : Screen("add_expense")

    data object EditDonor : Screen("edit_donor/{id}") {
        fun create(id: Long) = "edit_donor/$id"
    }

    data object DonorDetail : Screen("donor/{id}") {
        fun create(id: Long) = "donor/$id"
    }
    data object AddDonation : Screen("add_donation/{id}") {
        fun create(id: Long) = "add_donation/$id"
    }
    data object EditDonation : Screen("edit_donation/{donorId}/{donationId}") {
        fun create(donorId: Long, donationId: Long) = "edit_donation/$donorId/$donationId"
    }
    data object MonthDetail : Screen("month/{year}/{month}") {
        fun create(year: Int, month: Int) = "month/$year/$month"
    }
}

data class BottomItem(val screen: Screen, val label: String, val icon: ImageVector)

val bottomItems = listOf(
    BottomItem(Screen.Home, "الرئيسية", Icons.Filled.Home),
    BottomItem(Screen.Donors, "المتبرعون", Icons.Filled.Groups),
    BottomItem(Screen.Expenses, "المصروفات", Icons.Filled.ReceiptLong),
    BottomItem(Screen.Reports, "التقارير", Icons.Filled.BarChart)
)
