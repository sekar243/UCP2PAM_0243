package com.example.ternakku.uicontroller.route

import com.example.ternakku.R

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail"
    override val titleRes = R.string.judul_detail
    const val itemIdArg = "idHewan"
    val routeWithArgs = "$route/{$itemIdArg}"
}