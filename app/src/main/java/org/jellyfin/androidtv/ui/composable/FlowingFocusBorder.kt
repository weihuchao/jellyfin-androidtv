package org.jellyfin.androidtv.ui.composable

import android.graphics.Matrix
import android.graphics.SweepGradient
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp

// A colorful stream of light running around the border, based on the brand colors
private val flowColors = listOf(
	Color(0xFF00A4DC),
	Color(0xFFAA5CC3),
	Color(0xFFFFFFFF),
	Color(0xFFAA5CC3),
	Color(0xFF00A4DC),
)

// One full run of the light stream around the border
private const val FLOW_DURATION_MS = 2400

/**
 * Draw an animated border with a colorful stream of light around the content while [focused].
 * Only the focused card animates and the animation state is only read while drawing, so no
 * recompositions are triggered. The border width follows the card size: 3% of the shortest
 * side, never narrower than 2.5dp and never wider than 4dp.
 */
@Composable
fun Modifier.flowingFocusBorder(focused: Boolean, shape: Shape): Modifier {
	if (!focused) return this

	val transition = rememberInfiniteTransition(label = "FlowingFocusBorder")
	val angle by transition.animateFloat(
		initialValue = 0f,
		targetValue = 360f,
		animationSpec = infiniteRepeatable(tween(FLOW_DURATION_MS, easing = LinearEasing)),
		label = "FlowingFocusBorderAngle",
	)

	return drawWithCache {
		val strokeWidth = (size.minDimension * 0.03f).coerceIn(2.5.dp.toPx(), 4.dp.toPx())
		val shader = SweepGradient(
			size.width / 2f,
			size.height / 2f,
			flowColors.map { it.toArgb() }.toIntArray(),
			null,
		)
		val brush = object : ShaderBrush() {
			override fun createShader(size: Size): Shader = shader
		}
		val rotation = Matrix()
		val outline = shape.createOutline(size, layoutDirection, this)
		val inset = strokeWidth / 2f

		onDrawWithContent {
			drawContent()

			// Rotate the gradient instead of the border so the light runs around the card
			rotation.setRotate(angle, size.width / 2f, size.height / 2f)
			shader.setLocalMatrix(rotation)

			when (outline) {
				is Outline.Rounded -> drawRoundRect(
					brush = brush,
					topLeft = Offset(outline.roundRect.left + inset, outline.roundRect.top + inset),
					size = Size(outline.roundRect.width - strokeWidth, outline.roundRect.height - strokeWidth),
					cornerRadius = CornerRadius((outline.roundRect.topLeftCornerRadius.x - inset).coerceAtLeast(0f)),
					style = Stroke(width = strokeWidth),
				)

				is Outline.Rectangle -> drawRect(
					brush = brush,
					topLeft = Offset(inset, inset),
					size = Size(size.width - strokeWidth, size.height - strokeWidth),
					style = Stroke(width = strokeWidth),
				)

				is Outline.Generic -> drawPath(
					path = outline.path,
					brush = brush,
					style = Stroke(width = strokeWidth),
				)
			}
		}
	}
}
