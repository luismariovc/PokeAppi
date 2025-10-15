package com.example.pokeapi

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.pokeapi.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // ✅ BOTÓN: Ir a registro (esto ya lo tenías correcto)
        binding.btnGoRegister.setOnClickListener {
            binding.loginLayout.visibility = View.GONE
            binding.fragmentContainer.visibility = View.VISIBLE

            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, RegisterFragment())
                .addToBackStack(null)
                .commit()
        }

        // ✅ BOTÓN: Iniciar sesión (aquí estaba el problema)
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {

                            // ✅ Ir al fragmento de Pokémon al iniciar sesión
                            supportFragmentManager.beginTransaction()
                                .replace(R.id.fragmentContainer, PokemonListFragment())
                                .commit()

                            binding.fragmentContainer.visibility = View.VISIBLE
                            binding.loginLayout.visibility = View.GONE
                        } else {
                            binding.etPassword.error = "Correo o contraseña incorrectos"
                        }
                    }
            } else {
                binding.etEmail.error = "Ingresa tu correo"
                binding.etPassword.error = "Ingresa tu contraseña"
            }
        }
    }

    // ✅ Para regresar desde el registro al login
    fun showLogin() {
        supportFragmentManager.popBackStack()
        binding.fragmentContainer.visibility = View.GONE
        binding.loginLayout.visibility = View.VISIBLE
    }
}
