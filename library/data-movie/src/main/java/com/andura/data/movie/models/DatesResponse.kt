package com.andura.data.movie.models

import com.google.gson.annotations.SerializedName

internal data class DatesResponse(
    @SerializedName("maximum")
    val maximum: String? = null,
    @SerializedName("minimum")
    val minimum: String? = null
) {
    companion object
}

internal fun DatesResponse.Companion.mock() =
    DatesResponse(
        maximum = "2024-02-21",
        minimum = "2024-01-10"
    )
