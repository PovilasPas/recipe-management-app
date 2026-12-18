package com.povilaspas.recipemanagementapp.data.enums


enum class UnitsEnum(
    val id: Long,
    val text: String,
    val abbreviation: String,
    val baseFactor: Double,
    val dimension: UnitDimensionsEnum
) {
    GRAMS(
        id = 1,
        text = "Grams",
        abbreviation = "g",
        baseFactor = 1.0,
        dimension = UnitDimensionsEnum.MASS
    ),
    MILLILITERS(
        id = 2,
        text = "Milliliters",
        abbreviation = "ml",
        baseFactor = 1.0,
        dimension = UnitDimensionsEnum.VOLUME
    ),
    UNITS(
        id = 3,
        text = "Units",
        abbreviation = "",
        baseFactor = 1.0,
        dimension = UnitDimensionsEnum.QUANTITY
    ),
    CUPS(
        id = 4,
        text = "Cups",
        abbreviation = "",
        baseFactor = 240.0,
        dimension = UnitDimensionsEnum.VOLUME
    );


    companion object {
        fun getById(id: Long): UnitsEnum? = UnitsEnum
            .entries
            .firstOrNull { it.id == id }
    }
}