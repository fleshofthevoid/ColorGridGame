package com.example.colorgridgame

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.widget.GridLayout
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import kotlin.math.min
import kotlin.random.Random

class MainActivity : AppCompatActivity() {
    private lateinit var scoreView: TextView
    private lateinit var roundView: TextView
    private lateinit var levelView: TextView
    private lateinit var messageView: TextView
    private lateinit var gridBoard: GridLayout

    private var score = 0
    private var round = 1
    private var gridSize = 3
    private var targetIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        scoreView = findViewById(R.id.tvScore)
        roundView = findViewById(R.id.tvRound)
        levelView = findViewById(R.id.tvLevel)
        messageView = findViewById(R.id.tvMessage)
        gridBoard = findViewById(R.id.gridBoard)

        findViewById<MaterialButton>(R.id.btnRestart).setOnClickListener {
            restartGame()
        }

        startRound()
    }

    private fun restartGame() {
        score = 0
        round = 1
        gridSize = 3
        messageView.text = "Гру скинуто. Знайди іншу плитку."
        startRound()
    }

    private fun startRound() {
        updateStats()
        buildGrid()
    }

    private fun updateStats() {
        scoreView.text = score.toString()
        roundView.text = round.toString()
        levelView.text = "$gridSize x $gridSize"
    }

    private fun buildGrid() {
        val totalCells = gridSize * gridSize
        targetIndex = Random.nextInt(totalCells)
        val baseColor = randomColor()
        val oddColor = createOddColor(baseColor)

        gridBoard.removeAllViews()
        gridBoard.columnCount = gridSize
        gridBoard.rowCount = gridSize

        repeat(totalCells) { index ->
            val button = MaterialButton(this).apply {
                cornerRadius = dpToPx(18)
                insetTop = 0
                insetBottom = 0
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = dpToPx(if (gridSize >= 5) 56 else 72)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dpToPx(4), dpToPx(4), dpToPx(4), dpToPx(4))
                }
                backgroundTintList = ColorStateList.valueOf(if (index == targetIndex) oddColor else baseColor)
                setOnClickListener { handleGuess(index) }
            }
            gridBoard.addView(button)
        }
    }

    private fun handleGuess(index: Int) {
        if (index == targetIndex) {
            score += 10
            round += 1
            if (round % 3 == 0) {
                gridSize = min(5, gridSize + 1)
            }
            messageView.text = "Влучно! Наступний раунд складніший."
        } else {
            score = maxOf(0, score - 4)
            messageView.text = "Майже. Спробуй ще раз на новій сітці."
        }
        startRound()
    }

    private fun randomColor(): Int {
        val hue = Random.nextFloat() * 360f
        val saturation = 0.45f + Random.nextFloat() * 0.35f
        val value = 0.7f + Random.nextFloat() * 0.2f
        return Color.HSVToColor(floatArrayOf(hue, saturation, value))
    }

    private fun createOddColor(color: Int): Int {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(color, hsl)
        hsl[2] = (hsl[2] + 0.12f).coerceIn(0f, 1f)
        return ColorUtils.HSLToColor(hsl)
    }

    private fun dpToPx(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
