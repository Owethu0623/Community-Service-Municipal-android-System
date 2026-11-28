package com.municipal.msmp.presentation.screens.login

import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.DemoAccountSummary
import com.municipal.msmp.domain.model.UserRoleType

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val rememberMe: Boolean = false,
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val authErrorMessage: String? = null,
    val isDemonstrationMode: Boolean = true,
    val localAccounts: List<DemoAccountSummary> = emptyList(),
    val isProvisionDialogVisible: Boolean = false,
    val provisionFirstName: String = "",
    val provisionLastName: String = "",
    val provisionEmail: String = "",
    val provisionPhoneNumber: String = "",
    val provisionPassword: String = "",
    val isProvisionPasswordVisible: Boolean = false,
    val provisionRole: UserRoleType = UserRoleType.CITIZEN,
    val provisionDepartmentCode: String = "ROADS_TRANSPORT",
    val provisionAccountStatus: AccountStatus = AccountStatus.ACTIVE,
    val isProvisionLoading: Boolean = false,
    val provisionErrorMessage: String? = null,
    val demoStatusBannerMessage: String? = null
)

sealed interface LoginNavigationEvent {
    data class NavigateToDashboard(val role: UserRoleType) : LoginNavigationEvent
}
