package com.walhalla.presentation.view

import com.walhalla.domen.item.Obj

/**
 * Created by combo on 12/29/2017.
 */
interface BlockListView {
    fun showError(err: String)

    //void showError(int err);
    fun showData(data: ArrayList<Obj>?)
}
