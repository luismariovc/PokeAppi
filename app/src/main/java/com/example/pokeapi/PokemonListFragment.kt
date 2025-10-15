package com.example.pokeapi

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pokeapi.adapter.PokemonAdapter
import com.example.pokeapi.databinding.FragmentPokemonListBinding
import com.example.pokeapi.model.Pokemon
import com.example.pokeapi.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PokemonListFragment : Fragment() {

    private var _binding: FragmentPokemonListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: PokemonAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPokemonListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ Adaptador inicialmente vacío
        adapter = PokemonAdapter(emptyList()) { pokemon ->
            val fragment = PokemonDetailFragment().apply {
                arguments = Bundle().apply {
                    putString("name", pokemon.name)
                    putString("url", pokemon.url)
                }
            }

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit()
        }

        // ✅ RecyclerView
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        // ✅ Llamada para traer los Pokémon
        fetchPokemons()
    }

    private fun fetchPokemons() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getPokemons()

                // 🔥 Convertir URL a imagen usando el ID del Pokémon
                val updatedList = response.results.map { pokemon ->
                    val id = pokemon.url.trimEnd('/').split("/").last()
                    val imageUrl =
                        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"
                    Pokemon(
                        name = pokemon.name,
                        url = pokemon.url,
                        imageUrl = imageUrl
                    )
                }

                withContext(Dispatchers.Main) {
                    adapter.actualizarLista(updatedList)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
