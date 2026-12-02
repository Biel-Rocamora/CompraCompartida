package cat.bielmatias.compracompartida.domain

import cat.bielmatias.compracompartida.data.model.Category
import cat.bielmatias.compracompartida.data.model.Product

data class ProductGroup(val categoryId: String?, val name: String, val products: List<Product>)

object ShoppingLogic {
    fun availableTags(products: List<Product>): List<String> =
        products.flatMap { it.tags }.distinctBy { it.lowercase() }.sortedBy { it.lowercase() }

    fun filterByTag(products: List<Product>, selectedTag: String?): List<Product> =
        if (selectedTag == null) products
        else products.filter { product -> product.tags.any { it.equals(selectedTag, ignoreCase = true) } }

    fun groups(categories: List<Category>, products: List<Product>): List<ProductGroup> {
        val validIds = categories.map { it.id }.toSet()
        val pending = products.filterNot { it.completed }.sortedBy { it.name.lowercase() }
        val groups = categories.sortedBy { it.name.lowercase() }.map { category ->
            ProductGroup(category.id, category.name, pending.filter { it.categoryId == category.id })
        }
        // Conservo els productes quan la categoria desapareix.
        val unassigned = pending.filter { it.categoryId !in validIds }
        return groups + ProductGroup(null, "Sense categoria", unassigned)
    }
}

