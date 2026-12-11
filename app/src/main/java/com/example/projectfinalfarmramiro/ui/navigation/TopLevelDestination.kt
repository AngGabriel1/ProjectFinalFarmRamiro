package com.example.projectfinalfarmramiro.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.projectfinalfarmramiro.R
import androidx.navigation3.runtime.NavKey
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Pets

enum class TopLevelDestination(
    val key: NavKey,
    @param:StringRes val label: Int,
    val icon: ImageVector)
{
    ANIMALS(MyAnimals, R.string.nav_animals, Icons.Outlined.Pets),
    FARMERS(Farmers, R.string.nav_farmers, Icons.Outlined.Groups),
    PROFILE(Profile, R.string.nav_profile, Icons.Outlined.Person),
}
