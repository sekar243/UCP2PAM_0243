package com.example.ternakku.uicontroller.route

import com.example.ternakku.R

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit"
    override val titleRes = R.string.judul_edit
    const val itemIdArg = "idHewan"
    val routeWithArgs = "$route/{$itemIdArg}"
}