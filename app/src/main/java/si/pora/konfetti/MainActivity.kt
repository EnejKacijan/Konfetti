package si.pora.konfetti

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.xml.KonfettiView
import nl.dionsegijn.konfetti.xml.listeners.OnParticleSystemUpdateListener
import si.pora.konfetti.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), OnParticleSystemUpdateListener {
    private lateinit var binding: ActivityMainBinding

    private val colors by lazy {
        mapOf(
            binding.pink to R.color.pink,
            binding.yellow to R.color.yellow,
            binding.mint to R.color.mint,
            binding.blue to R.color.blue,
            binding.white to android.R.color.white
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.stage.clipToOutline = true
        binding.konfettiView.onParticleSystemUpdateListener = this

        binding.effects.setOnCheckedChangeListener { _, _ ->
            stop()
            showDefaults()
        }

        binding.count.addOnChangeListener { _, _, _ -> showValues() }
        binding.speed.addOnChangeListener { _, _, _ -> showValues() }
        binding.duration.addOnChangeListener { _, _, _ -> showValues() }

        binding.reset.setOnClickListener {
            stop()
            showDefaults()
            colors.keys.forEach { it.isChecked = true }
        }
        binding.start.setOnClickListener {
            if (binding.konfettiView.isActive()) stop() else play()
        }
        binding.stage.setOnClickListener { play() }
        binding.points.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_DONE) play()
            false
        }

        binding.effects.check(R.id.burst)
    }

    private fun selectedEffect(): Effect {
        return when (binding.effects.checkedRadioButtonId) {
            R.id.rain -> Effect.RAIN
            R.id.parade -> Effect.PARADE
            R.id.stars -> Effect.STARS
            else -> Effect.BURST
        }
    }

    private fun showDefaults() {
        val effect = selectedEffect()
        binding.starSettings.isVisible = effect == Effect.STARS
        binding.points.error = null
        binding.points.setText("5")
        binding.count.value = effect.count.toFloat()
        binding.speed.value = effect.speed.toFloat()
        binding.duration.value = effect.duration.toFloat()
        showValues()
    }

    private fun showValues() {
        binding.countValue.text = binding.count.value.toInt().toString()
        binding.speedValue.text = binding.speed.value.toInt().toString()
        binding.durationValue.text = getString(R.string.seconds, binding.duration.value / 10f)
    }

    private fun play() {
        val selected = colors.filterKeys { it.isChecked }.values.map { getColor(it) }
        if (selected.isEmpty()) {
            Toast.makeText(this, R.string.no_colors, Toast.LENGTH_SHORT).show()
            return
        }

        val parties = try {
            selectedEffect().create(
                selected,
                binding.count.value.toInt(),
                binding.speed.value.toInt(),
                binding.duration.value.toLong() * 100,
                binding.points.text.toString().toIntOrNull() ?: 0
            )
        } catch (error: IllegalArgumentException) {
            binding.points.requestFocus()
            binding.points.error = getString(R.string.bad_star)
            return
        }

        if (KonfettiView.isReduceMotionEnabled(this)) {
            Toast.makeText(this, R.string.motion_disabled, Toast.LENGTH_SHORT).show()
            return
        }

        binding.points.clearFocus()
        binding.root.smoothScrollTo(0, 0)
        binding.konfettiView.reset()
        binding.konfettiView.start(parties)
    }

    private fun stop() {
        binding.konfettiView.reset()
        binding.konfettiView.invalidate()
        binding.illustration.isVisible = true
        binding.start.setText(R.string.start)
        binding.start.setIconResource(R.drawable.ic_play)
    }

    override fun onParticleSystemStarted(view: KonfettiView, party: Party, activeSystems: Int) {
        binding.illustration.isVisible = false
        binding.start.setText(R.string.stop)
        binding.start.setIconResource(R.drawable.ic_stop)
    }

    override fun onParticleSystemEnded(view: KonfettiView, party: Party, activeSystems: Int) {
        if (activeSystems == 0) stop()
    }

    override fun onStop() {
        stop()
        super.onStop()
    }
}
