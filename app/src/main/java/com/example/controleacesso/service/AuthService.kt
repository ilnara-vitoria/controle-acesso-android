package com.example.controleacesso.service

interface AuthService {
    fun autenticar(usuario: String, senha: String): Boolean
}

class LocalAuthService : AuthService {
    override fun autenticar(usuario: String, senha: String): Boolean {
        return usuario.trim().isNotEmpty() && senha.trim().isNotEmpty()
    }
}
