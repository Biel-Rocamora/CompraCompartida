package cat.bielmatias.compracompartida

import cat.bielmatias.compracompartida.data.model.Category
import cat.bielmatias.compracompartida.data.model.Product
import cat.bielmatias.compracompartida.domain.ShoppingLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingLogicTest {
    private fun product(id: String, category: String? = null, completed: Boolean = false, name: String = id) =
        Product(id, name, category, completed, emptyList(), "biel")

    @Test fun availableTagsAreSortedAndCaseInsensitive() {
        val products = listOf(
            product("1").copy(tags = listOf("Oferta", "bonpreu")),
            product("2", completed = true).copy(tags = listOf("BONPREU", "Ametlles"))
        )
        assertEquals(listOf("Ametlles", "bonpreu", "Oferta"), ShoppingLogic.availableTags(products))
    }
    @Test fun filterIncludesPendingAndCompleted() {
        val products = listOf(
            product("1").copy(tags = listOf("Oferta")),
            product("2", completed = true).copy(tags = listOf("oferta")),
            product("3").copy(tags = listOf("Botiga"))
        )
        assertEquals(listOf("1", "2"), ShoppingLogic.filterByTag(products, "OFERTA").map { it.id })
        assertEquals(products, ShoppingLogic.filterByTag(products, null))
        assertTrue(ShoppingLogic.filterByTag(products, "Inexistent").isEmpty())
    }
    @Test fun deletedCategoryDoesNotLoseProducts() {
        val item = product("llet", "eliminada")
        val groups = ShoppingLogic.groups(emptyList(), listOf(item))
        assertEquals(listOf(item), groups.single().products)
        assertEquals("Sense categoria", groups.single().name)
    }
    @Test fun unassignedProductsAreGroupedTogether() {
        val items = listOf(product("a"), product("b", "inexistent"))
        assertEquals(items, ShoppingLogic.groups(emptyList(), items).single().products)
    }
    @Test fun completedProductsAreNotPendingButRemainInSource() {
        val items = listOf(product("a", completed = true), product("b"))
        val grouped = ShoppingLogic.groups(emptyList(), items).flatMap { it.products }
        assertEquals(listOf("b"), grouped.map { it.id })
        assertEquals(2, items.size)
    }
    @Test fun differentCategoryIdsDoNotMixEvenWithSameName() {
        val categories = listOf(Category("c1", "Fruita"), Category("c2", "Fruita"))
        val groups = ShoppingLogic.groups(categories, listOf(product("p1", "c1"), product("p2", "c2")))
        assertEquals(listOf("p1"), groups.first { it.categoryId == "c1" }.products.map { it.id })
        assertEquals(listOf("p2"), groups.first { it.categoryId == "c2" }.products.map { it.id })
    }
    @Test fun emptyCategoriesRemainVisible() {
        val groups = ShoppingLogic.groups(listOf(Category("c", "Verdura")), emptyList())
        assertTrue(groups.first { it.categoryId == "c" }.products.isEmpty())
    }
    @Test fun sortsNamesWithoutDependingOnCapitalization() {
        val groups = ShoppingLogic.groups(emptyList(), listOf(product("p1", name = "Tomàquet"), product("p2", name = "arròs")))
        assertEquals(listOf("p2", "p1"), groups.single().products.map { it.id })
    }
}

