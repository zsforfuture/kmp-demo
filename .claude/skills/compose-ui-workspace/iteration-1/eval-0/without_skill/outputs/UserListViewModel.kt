package com.zs.kmptest.ui.userlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zs.kmptest.model.UserDto
import com.zs.kmptest.network.ApiResult
import com.zs.kmptest.network.KtorClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserListViewModel : ViewModel() {

    private val ktorClient = KtorClient()

    private val _uiState = MutableStateFlow<UserListUiState>(UserListUiState.Loading)
    val uiState: StateFlow<UserListUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = UserListUiState.Loading
            val result: ApiResult<List<UserDto>> =
                ktorClient.get("https://jsonplaceholder.typicode.com/users")
            when (result) {
                is ApiResult.Success -> {
                    _uiState.value = UserListUiState.Success(result.data)
                }
                is ApiResult.Error -> {
                    _uiState.value = UserListUiState.Error(result.message)
                }
            }
        }
    }
}

sealed class UserListUiState {
    data object Loading : UserListUiState()
    data class Success(val users: List<UserDto>) : UserListUiState()
    data class Error(val message: String) : UserListUiState()
}
