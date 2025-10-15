package com.example.pokeapi

import android.animation.ObjectAnimator
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.pokeapi.databinding.FragmentPokemonDetailBinding
import com.example.pokeapi.model.PokemonDetailResponse
import com.example.pokeapi.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PokemonDetailFragment : Fragment() {

    private var _binding: FragmentPokemonDetailBinding? = null
    private val binding get() = _binding!!

    private var pokemonName: String? = null
    private var pokemonUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pokemonName = arguments?.getString("name")
        pokemonUrl = arguments?.getString("url")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPokemonDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        pokemonName?.let { fetchPokemonDetail(it) }
    }

    private fun fetchPokemonDetail(name: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response: PokemonDetailResponse = RetrofitClient.instance.getPokemonDetail(name)
                withContext(Dispatchers.Main) {
                    bindData(response)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun bindData(pokemon: PokemonDetailResponse) {
        // Fondo dinámico según el primer tipo
        val typeColor = getTypeColor(pokemon.types[0].type.name)
        binding.rootLayout.setBackgroundColor(typeColor)

        // Nombre
        binding.tvName.text = pokemon.name.capitalize()

        // Imagen con fade-in
        Glide.with(this)
            .load(pokemon.sprites.front_default)
            .into(binding.ivPokemon)

        // Tipos
        binding.llTypes.removeAllViews()
        pokemon.types.forEach { type ->
            val tv = TextView(requireContext()).apply {
                text = type.type.name.capitalize()
                setPadding(16, 8, 16, 8)
                setTextColor(Color.WHITE)
                setBackgroundColor(getTypeColor(type.type.name))
            }
            binding.llTypes.addView(tv)
        }

        // Altura y peso
        binding.tvHeight.text = "Altura: ${pokemon.height}"
        binding.tvWeight.text = "Peso: ${pokemon.weight}"

        // Habilidades
        binding.tvAbilities.text = "Habilidades: ${pokemon.abilities.joinToString { it.ability.name }}"

        // Estadísticas con barras animadas
        binding.llStats.removeAllViews()
        binding.llStats.addView(binding.tvStatsTitle) // título
        pokemon.stats.forEach { stat ->
            val statLabel = TextView(requireContext()).apply {
                text = "${stat.stat.name.capitalize()}: ${stat.base_stat}"
            }
            val progressBar = ProgressBar(requireContext(), null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 200
                progress = 0
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 24)
            }

            binding.llStats.addView(statLabel)
            binding.llStats.addView(progressBar)

            // Animación de barra
            val animator = ObjectAnimator.ofInt(progressBar, "progress", 0, stat.base_stat)
            animator.duration = 800
            animator.start()
        }
    }

    private fun getTypeColor(type: String): Int {
        return when(type.lowercase()) {
            "fire" -> ContextCompat.getColor(requireContext(), R.color.fire)
            "water" -> ContextCompat.getColor(requireContext(), R.color.water)
            "grass" -> ContextCompat.getColor(requireContext(), R.color.grass)
            "electric" -> ContextCompat.getColor(requireContext(), R.color.electric)
            "psychic" -> ContextCompat.getColor(requireContext(), R.color.psychic)
            "rock" -> ContextCompat.getColor(requireContext(), R.color.rock)
            "ground" -> ContextCompat.getColor(requireContext(), R.color.ground)
            else -> ContextCompat.getColor(requireContext(), R.color.purple_500)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
