package com.example.projectfinalfarmramiro.ui.navigation
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Splash : NavKey
@Serializable data object Login : NavKey
@Serializable data object Register : NavKey
@Serializable data object MyAnimals : NavKey
@Serializable data object CreateAnimal : NavKey
@Serializable data class AnimalDetail(val id: Int) : NavKey
@Serializable data class EditAnimal(val id: Int) : NavKey
@Serializable data object Farmers : NavKey
@Serializable data class FarmerDetail(val id: Int) : NavKey
@Serializable data object Profile : NavKey