package si.pora.konfetti

import android.widget.EditText
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import nl.dionsegijn.konfetti.xml.KonfettiView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MainActivityTest {
    @Test
    fun startAndStopParade() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val view = activity.findViewById<KonfettiView>(R.id.konfettiView)
                val button = activity.findViewById<TextView>(R.id.start)
                activity.findViewById<TextView>(R.id.parade).performClick()
                button.performClick()
                if (KonfettiView.isReduceMotionEnabled(activity)) {
                    assertFalse(view.isActive())
                } else {
                    assertEquals(2, view.getActiveSystems().size)
                    button.performClick()
                    assertFalse(view.isActive())
                }
            }
        }
    }

    @Test
    fun correctInvalidStar() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val view = activity.findViewById<KonfettiView>(R.id.konfettiView)
                val points = activity.findViewById<EditText>(R.id.points)
                val button = activity.findViewById<TextView>(R.id.start)
                activity.findViewById<TextView>(R.id.stars).performClick()
                points.setText("2")
                button.performClick()
                assertNotNull(points.error)
                assertFalse(view.isActive())
                points.setText("6")
                button.performClick()
                if (!KonfettiView.isReduceMotionEnabled(activity)) assertTrue(view.isActive())
            }
        }
    }
}
