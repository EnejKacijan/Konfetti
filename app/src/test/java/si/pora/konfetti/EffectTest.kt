package si.pora.konfetti

import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.models.Shape
import org.junit.Assert.assertEquals
import org.junit.Test

class EffectTest {
    private val colors = listOf(0xFFD454, 0x52EDBD)

    @Test
    fun burstUsesSelectedValues() {
        val party = Effect.BURST.create(colors, 100, 19, 800, 5).single()
        assertEquals(colors, party.colors)
        assertEquals(19f, party.maxSpeed, 0.01f)
        assertEquals(800L, party.emitter.emittingTime)
        assertEquals(Position.Relative(0.5, 0.5), party.position)
    }

    @Test
    fun paradeStartsOnBothSides() {
        val parties = Effect.PARADE.create(colors, 120, 25, 1000, 5)
        assertEquals(2, parties.size)
        assertEquals(Position.Relative(0.0, 0.85), parties[0].position)
        assertEquals(Position.Relative(1.0, 0.85), parties[1].position)
    }

    @Test
    fun sixPointStar() {
        val party = Effect.STARS.create(colors, 80, 16, 800, 6).single()
        assertEquals(Shape.Polygon.star(6), party.shapes.single())
    }

    @Test(expected = IllegalArgumentException::class)
    fun twoPointsAreNotEnough() {
        Effect.STARS.create(colors, 80, 16, 800, 2)
    }
}
