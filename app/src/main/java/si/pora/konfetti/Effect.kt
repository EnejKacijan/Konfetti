package si.pora.konfetti

import nl.dionsegijn.konfetti.core.Angle
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import nl.dionsegijn.konfetti.core.models.Shape
import nl.dionsegijn.konfetti.core.models.Size

enum class Effect(val count: Int, val speed: Int, val duration: Int) {
    BURST(150, 22, 3),
    RAIN(200, 8, 24),
    PARADE(180, 25, 12),
    STARS(80, 16, 8);

    fun create(
        colors: List<Int>,
        amount: Int,
        maxSpeed: Int,
        durationMs: Long,
        points: Int
    ): List<Party> {
        val party = Party(
            colors = colors,
            speed = maxSpeed / 4f,
            maxSpeed = maxSpeed.toFloat(),
            emitter = Emitter(durationMs).max(amount)
        )

        return when (this) {
            BURST -> listOf(party)
            RAIN -> {
                val rain = party.copy(
                    position = Position.Relative(0.0, 0.0).between(Position.Relative(1.0, 0.0)),
                    angle = Angle.BOTTOM,
                    spread = 25,
                    damping = 0.98f
                )
                listOf(rain)
            }
            PARADE -> {
                val left = party.copy(
                    position = Position.Relative(0.0, 0.85),
                    angle = 320,
                    spread = 50,
                    emitter = Emitter(durationMs).max(amount / 2)
                )
                val right = left.copy(position = Position.Relative(1.0, 0.85), angle = 220)
                listOf(left, right)
            }
            STARS -> {
                require(points <= 12)
                val stars = party.copy(
                    shapes = listOf(Shape.Polygon.star(points)),
                    size = listOf(Size(14), Size(20))
                )
                listOf(stars)
            }
        }
    }
}
