package lessons.lesson30.homework

class InventoryManager(private val capacity: Int) {
    init {
        require(capacity >= 0) { "Вместимость не может быть отрицательной" }
    }

    private val items = mutableMapOf<String, Int>()

    fun getItemCount(itemName: String): Int {
        return items[itemName] ?: 0
    }

    fun addItem(itemName: String, quantity: Int) {
        require(quantity >= 0) { "Количество не может быть отрицательным" }
        checkCapacity(quantity)
        if (quantity > 0) {
            items[itemName] = getItemCount(itemName) + quantity
        }
    }

    fun removeItem(itemName: String, quantity: Int): Boolean {
        require(quantity >= 0) { "Количество не может быть отрицательным" }
        val currentQuantity = items[itemName] ?: return false
        if (quantity > currentQuantity) {
            return false
        }
        val remaining = currentQuantity - quantity
        if (remaining == 0) {
            items.remove(itemName)
        } else {
            items[itemName] = remaining
        }
        return true
    }

    private fun checkCapacity(itemsForAdding: Int) {
        check(capacity - items.values.sum() >= itemsForAdding) {
            "Количество инвентаря не должно превышать $capacity единиц"
        }
    }
}
