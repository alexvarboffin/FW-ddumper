package com.walhalla.presentation.view

import com.walhalla.domen.item.Obj

interface MainView {
    fun consoleLog(output: String)

    fun printOutput(list: ArrayList<Obj>)
}
