package com.example.pokeapi

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.pokeapi.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Cargar el fragment de lista de Pokémon como contenido principal
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, PokemonListFragment())
            .commit()
    }
}
