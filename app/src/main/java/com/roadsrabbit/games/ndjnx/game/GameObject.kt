package com.roadsrabbit.games.ndjnx.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size

sealed class GameObject(
    open var position: Offset,
    open val size: Size
) {
    fun getBounds(): Rect {
        return Rect(position, size)
    }
}

data class Rabbit(
    override var position: Offset,
    override val size: Size = Size(180f, 180f),
    var lane: Int = 0,
    var targetX: Float = 0f
) : GameObject(position, size)

data class Car(
    override var position: Offset,
    override val size: Size = Size(157.5f, 150f),
    val lane: Int,
    val speed: Float
) : GameObject(position, size)

data class Carrot(
    override var position: Offset,
    override val size: Size = Size(90f, 135f),
    val lane: Int,
    var collected: Boolean = false
) : GameObject(position, size)

data class RoadSegment(
    override var position: Offset,
    override val size: Size = Size(400f, 200f)
) : GameObject(position, size)

