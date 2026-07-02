package com.example.controleacesso

import android.content.Context
import com.example.controleacesso.data.local.AppDatabase
import com.example.controleacesso.data.repository.RoomAccessRepository
import com.example.controleacesso.service.AccessControlService
import com.example.controleacesso.service.AuthService
import com.example.controleacesso.service.LocalAccessControlService
import com.example.controleacesso.service.LocalAuthService

object ServiceLocator {
    @Volatile
    private var accessControlService: AccessControlService? = null

    @Volatile
    private var authService: AuthService? = null

    fun accessControlService(context: Context): AccessControlService {
        return accessControlService ?: synchronized(this) {
            accessControlService ?: run {
                val database = AppDatabase.getInstance(context)
                val repository = RoomAccessRepository(database.accessRecordDao())
                LocalAccessControlService(repository)
            }.also { accessControlService = it }
        }
    }

    fun authService(): AuthService {
        return authService ?: synchronized(this) {
            authService ?: LocalAuthService().also { authService = it }
        }
    }
}
