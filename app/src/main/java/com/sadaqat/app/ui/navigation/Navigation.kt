package com.sadaqat.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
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
    data object Sections : Screen("sections")
    data object Recurring : Screen("recurring")
    data object Settings : Screen("settings")
    data object AddDonor : Screen("add_donor")
    data object AddExpense : Screen("add_expense")
    data object AddRecurring : Screen("add_recurring")

    data object SectionDetail : Screen("section/{id}") {
        fun create(id: Long) = "section/$id"
    }
    data object AddCase : Screen("add_case/{sectionId}") {
        fun create(sectionId: Long) = "add_case/$sectionId"
    }
    data object EditCase : Screen("edit_case/{sectionId}/{caseId}") {
        fun create(sectionId: Long, caseId: Long) = "edit_case/$sectionId/$caseId"
    }
    data object RecurringDetail : Screen("recurring/{id}") {
        fun create(id: Long) = "recurring/$id"
    }
    data object EditRecurring : Screen("edit_recurring/{id}") {
        fun create(id: Long) = "edit_recurring/$id"
    }
    data object PayRecurring : Screen("pay_recurring/{id}") {
        fun create(id: Long) = "pay_recurring/$id"
    }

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
    BottomItem(Screen.Sections, "الحالات", Icons.Filled.Folder),
    BottomItem(Screen.Expenses, "المصروفات", Icons.Filled.ReceiptLong)
)
