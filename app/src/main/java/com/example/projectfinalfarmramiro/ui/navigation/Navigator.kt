package com.example.projectfinalfarmramiro.ui.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

class Navigator(private val backstack: NavBackStack<NavKey>) {

    val current : NavKey? get() = backstack.lastOrNull()

    fun navigate(key: NavKey){
        backstack.add(key)
    }

    fun goBack(): Boolean =
       if(backstack.size > 1) {backstack.removeLastOrNull(); true} else false


}
