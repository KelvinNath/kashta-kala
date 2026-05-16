package com.kashtakala.navigation

import com.kashtakala.model.FurnitureCategory

/** Central route patterns for Compose Navigation arguments. */
object NavRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    private const val CATALOG_PREFIX = "catalog"
    const val CATALOG = "$CATALOG_PREFIX/{category}"
    private const val DETAIL_PREFIX = "detail"
    const val DETAIL = "$DETAIL_PREFIX/{furnitureId}"
    private const val ESTIMATOR_PREFIX = "estimator"
    const val ESTIMATOR = "$ESTIMATOR_PREFIX/{prefillId}"
    const val QUOTES = "quotes"
    const val PORTFOLIO = "portfolio"
    const val PROFILE = "profile"

    fun catalog(category: FurnitureCategory): String = "$CATALOG_PREFIX/${category.name}"

    fun detail(furnitureId: String): String = "$DETAIL_PREFIX/$furnitureId"

    /** Use `none` sentinel when estimator has no catalogue prefill payload. */
    fun estimator(prefillFurnitureId: String?): String =
        "${ESTIMATOR_PREFIX}/${prefillFurnitureId ?: "none"}"
}
