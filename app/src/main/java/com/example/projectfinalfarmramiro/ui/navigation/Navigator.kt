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

    fun replaceTop(key: NavKey){
        backstack.removeLastOrNull()
        backstack.add(key)
    }

    fun replaceAll(key: NavKey){
        backstack.clear()
        backstack.add(key)
    }

    fun switchTab(tab : TopLevelDestination){
        backstack.clear()
        backstack.add(MyAnimals)
        if (tab.key != MyAnimals) backstack.add(tab.key)
    }
}
