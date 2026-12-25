package lessons.lesson30.homework

import kotlin.test.*

class InventoryManagerTest {
    private val inventory = InventoryManager(10)

    //Задача 1. Проверка getItemCount
    @Test
    fun missingItemHasZeroCount() {
        assertEquals(0, inventory.getItemCount("Book"))
    }

    @Test
    fun existingItemHasCorrectCount() {
        inventory.addItem("Book", 3)
        assertEquals(3, inventory.getItemCount("Book"))
    }

    @Test
    fun countsOfDifferentItemsAreIndependent() {
        inventory.addItem("Book", 3)
        inventory.addItem("Pen", 2)
        assertEquals(3, inventory.getItemCount("Book"))
        assertEquals(2, inventory.getItemCount("Pen"))
    }

    //Задача 2. Проверка addItem и checkCapacity
    @Test
    fun addingSameItemAccumulatesQuantity() {
        inventory.addItem("Book", 3)
        inventory.addItem("Book", 4)
        assertEquals(7, inventory.getItemCount("Book"))
    }

    @Test
    fun addingUpToCapacityIsAllowed() {
        inventory.addItem("Book", 4)
        inventory.addItem("Pen", 6)
        assertEquals(6, inventory.getItemCount("Pen"))
    }

    @Test
    fun exceedingCapacityWithNewItemThrows() {
        inventory.addItem("Book", 8)
        assertFailsWith<IllegalStateException> { inventory.addItem("Pen", 3) }
        assertEquals(0, inventory.getItemCount("Pen"))
        assertEquals(8, inventory.getItemCount("Book"))
    }

    @Test
    fun exceedingCapacityWithExistingItemThrows() {
        inventory.addItem("Book", 9)
        assertFailsWith<IllegalStateException> { inventory.addItem("Book", 2) }
        assertEquals(9, inventory.getItemCount("Book"))
    }

    @Test
    fun negativeAdditionIsRejected() {
        assertFailsWith<IllegalArgumentException> { inventory.addItem("Book", -1) }
        assertEquals(0, inventory.getItemCount("Book"))
    }

    @Test
    fun zeroAdditionDoesNotChangeCount() {
        inventory.addItem("Book", 3)
        inventory.addItem("Book", 0)
        assertEquals(3, inventory.getItemCount("Book"))
    }

    //Задача 3. Проверка removeItem
    @Test
    fun partialRemovalReturnsTrueAndReducesCount() {
        inventory.addItem("Book", 5)
        assertTrue(inventory.removeItem("Book", 2))
        assertEquals(3, inventory.getItemCount("Book"))
    }

    @Test
    fun fullRemovalReturnsTrueAndLeavesZero() {
        inventory.addItem("Book", 5)
        assertTrue(inventory.removeItem("Book", 5))
        assertEquals(0, inventory.getItemCount("Book"))
    }

    @Test
    fun missingItemCannotBeRemoved() {
        assertFalse(inventory.removeItem("Book", 1))
        assertEquals(0, inventory.getItemCount("Book"))
    }

    @Test
    fun insufficientQuantityCannotBeRemoved() {
        inventory.addItem("Book", 3)
        assertFalse(inventory.removeItem("Book", 4))
        assertEquals(3, inventory.getItemCount("Book"))
    }

    @Test
    fun removalFreesCapacity() {
        inventory.addItem("Book", 10)
        assertTrue(inventory.removeItem("Book", 4))
        inventory.addItem("Pen", 4)
        assertEquals(4, inventory.getItemCount("Pen"))
    }

    @Test
    fun negativeRemovalIsRejected() {
        inventory.addItem("Book", 3)
        assertFailsWith<IllegalArgumentException> { inventory.removeItem("Book", -1) }
        assertEquals(3, inventory.getItemCount("Book"))
    }

    @Test
    fun zeroRemovalDoesNotChangeCount() {
        inventory.addItem("Book", 3)
        assertTrue(inventory.removeItem("Book", 0))
        assertEquals(3, inventory.getItemCount("Book"))
    }
}
