package com.povilaspas.recipemanagementapp.data.enums

enum class UnitDimensionsEnum(
    val id: Long,
    val text: String,
    val defaultAmount: Double
) {
    MASS(1, "Mass", 100.0),
    VOLUME(2, "Volume", 100.0),
    QUANTITY(3, "Quantity", 1.0);

    val baseUnit: UnitsEnum
        get() = when (this) {
            MASS -> UnitsEnum.GRAMS
            VOLUME -> UnitsEnum.MILLILITERS
            QUANTITY -> UnitsEnum.UNITS
        }

    fun getUnits(): List<UnitsEnum> = UnitsEnum.entries.filter {
        it.dimension == this
    }

    companion object {
        fun getById(id: Long): UnitDimensionsEnum? = UnitDimensionsEnum
            .entries
            .firstOrNull { it.id == id }
    }
}