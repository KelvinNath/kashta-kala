package com.kashtakala.repository

import com.kashtakala.model.Furniture
import com.kashtakala.model.FurnitureCategory

class FurnitureRepository(
    private val designs: List<Furniture>,
) {
    private val indexed = designs.associateBy { it.id }

    fun allDesigns(): List<Furniture> = designs

    fun featured(): List<Furniture> = designs.filter { it.isFeatured }

    fun byCategory(category: FurnitureCategory): List<Furniture> =
        if (category == FurnitureCategory.ALL) designs else designs.filter { it.category == category }

    fun byId(id: String): Furniture? = indexed[id]

    fun search(query: String): List<Furniture> {
        if (query.isBlank()) return designs
        val q = query.trim().lowercase()
        return designs.filter {
            it.name.lowercase().contains(q) ||
                it.description.lowercase().contains(q) ||
                it.woodType.lowercase().contains(q)
        }
    }
}
