package com.maxrave.simpmusic.ui.component.island

import com.maxrave.domain.manager.DataStoreManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Stores Melophile Island preferences via [DataStoreManager.getString] / [DataStoreManager.putString]
 * so the `core` submodule stays untouched.
 */
object MelophileIslandPreferences {
    private const val KEY_ENABLED = "melophile_island_enabled"
    private const val KEY_SHOW_LYRIC = "melophile_island_show_lyric"
    private const val KEY_OFFSET_X = "melophile_island_offset_x"
    private const val KEY_OFFSET_Y = "melophile_island_offset_y"
    private const val KEY_SCALE = "melophile_island_scale"

    fun enabled(dataStore: DataStoreManager): Flow<Boolean> =
        dataStore.getString(KEY_ENABLED).map { it == DataStoreManager.TRUE }

    suspend fun setEnabled(
        dataStore: DataStoreManager,
        enabled: Boolean,
    ) {
        dataStore.putString(KEY_ENABLED, if (enabled) DataStoreManager.TRUE else DataStoreManager.FALSE)
    }

    fun showLyric(dataStore: DataStoreManager): Flow<Boolean> =
        dataStore.getString(KEY_SHOW_LYRIC).map { it != DataStoreManager.FALSE }

    suspend fun setShowLyric(
        dataStore: DataStoreManager,
        show: Boolean,
    ) {
        dataStore.putString(KEY_SHOW_LYRIC, if (show) DataStoreManager.TRUE else DataStoreManager.FALSE)
    }

    fun offsetX(dataStore: DataStoreManager): Flow<Float> =
        dataStore.getString(KEY_OFFSET_X).map { it?.toFloatOrNull() ?: 0f }

    suspend fun setOffsetX(
        dataStore: DataStoreManager,
        offsetDp: Float,
    ) {
        dataStore.putString(KEY_OFFSET_X, offsetDp.toString())
    }

    fun offsetY(dataStore: DataStoreManager): Flow<Float> =
        dataStore.getString(KEY_OFFSET_Y).map { it?.toFloatOrNull() ?: 0f }

    suspend fun setOffsetY(
        dataStore: DataStoreManager,
        offsetDp: Float,
    ) {
        dataStore.putString(KEY_OFFSET_Y, offsetDp.toString())
    }

    fun scale(dataStore: DataStoreManager): Flow<Float> =
        dataStore.getString(KEY_SCALE).map { it?.toFloatOrNull() ?: 1f }

    suspend fun setScale(
        dataStore: DataStoreManager,
        scale: Float,
    ) {
        dataStore.putString(KEY_SCALE, scale.toString())
    }

    suspend fun resetPositionAndSize(dataStore: DataStoreManager) {
        dataStore.putString(KEY_OFFSET_X, "0")
        dataStore.putString(KEY_OFFSET_Y, "0")
        dataStore.putString(KEY_SCALE, "1")
    }
}
