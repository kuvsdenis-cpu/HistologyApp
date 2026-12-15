package com.vet.histology.manager

import android.content.Context
import com.vet.histology.data.datastore.GamePreferences
import kotlinx.coroutines.flow.first

/**
 * Менеджер магазина компонентов (Вариант C).
 * Позволяет покупать компоненты за ATP.
 */
class ComponentShopManager(
    private val context: Context,
    private val gamePrefs: GamePreferences,
    private val petManager: PetManager
) {
    data class ShopItem(
        val componentId: String,
        val name: String,
        val emoji: String,
        val priceATP: Int,
        val description: String
    )

    companion object {
        const val PRICE_EPITHELIUM = 50
        const val PRICE_CONNECTIVE = 50
        const val PRICE_MUSCLE = 60
        const val PRICE_BONE = 60
        const val PRICE_NEURAL = 70
        const val PRICE_BLOOD = 50
        const val PRICE_BLOOD_VESSEL = 70
        const val PRICE_LIGHT_SENSOR = 80
    }

    private val shopItems = listOf(
        ShopItem(
            componentId = "epithelium",
            name = "Эпителий",
            emoji = "🧬",
            priceATP = PRICE_EPITHELIUM,
            description = "Базовый компонент для создания кожи"
        ),
        ShopItem(
            componentId = "connective_tissue",
            name = "Соединительная ткань",
            emoji = "🔗",
            priceATP = PRICE_CONNECTIVE,
            description = "Базовый компонент для создания кожи"
        ),
        ShopItem(
            componentId = "muscle",
            name = "Мышечная ткань",
            emoji = "💪",
            priceATP = PRICE_MUSCLE,
            description = "Для конечностей, сердца и тела"
        ),
        ShopItem(
            componentId = "bone",
            name = "Костная ткань",
            emoji = "🦴",
            priceATP = PRICE_BONE,
            description = "Для конечностей и мозга"
        ),
        ShopItem(
            componentId = "neural_tissue",
            name = "Нервная ткань",
            emoji = "⚡",
            priceATP = PRICE_NEURAL,
            description = "Для глаза и мозга"
        ),
        ShopItem(
            componentId = "blood",
            name = "Кровь",
            emoji = "🩸",
            priceATP = PRICE_BLOOD,
            description = "Базовый компонент для продвинутых рецептов"
        ),
        ShopItem(
            componentId = "blood_vessel",
            name = "Сосуд",
            emoji = "🫀",
            priceATP = PRICE_BLOOD_VESSEL,
            description = "Для создания сердца"
        ),
        ShopItem(
            componentId = "light_sensor",
            name = "Светочувствительный орган",
            emoji = "👁️",
            priceATP = PRICE_LIGHT_SENSOR,
            description = "Для создания глаза"
        )
    )

    fun getShopItems(): List<ShopItem> = shopItems

    /**
     * Купить компонент за ATP.
     * @return true если покупка успешна, false если недостаточно ATP.
     */
    suspend fun buyComponent(componentId: String): Boolean {
        val item = shopItems.find { it.componentId == componentId } ?: return false

        val currentEnergy = gamePrefs.getPetEnergy().first()
        if (currentEnergy < item.priceATP) return false

        val consumed = gamePrefs.consumePetEnergy(item.priceATP)
        if (!consumed) return false

        petManager.unlockComponent(componentId)
        return true
    }

    /**
     * Проверить, хватает ли ATP на покупку.
     */
    suspend fun canBuy(componentId: String): Boolean {
        val item = shopItems.find { it.componentId == componentId } ?: return false
        val currentEnergy = gamePrefs.getPetEnergy().first()
        return currentEnergy >= item.priceATP
    }
}