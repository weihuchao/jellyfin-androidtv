package org.jellyfin.androidtv.ui.playback.overlay.action

import android.content.Context
import android.graphics.Rect
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.CheckedTextView
import android.widget.AbsListView
import android.widget.GridView
import android.widget.PopupWindow
import androidx.appcompat.content.res.AppCompatResources
import org.jellyfin.androidtv.R
import org.jellyfin.androidtv.ui.playback.PlaybackController
import org.jellyfin.androidtv.ui.playback.VideoSpeedController
import org.jellyfin.androidtv.ui.playback.overlay.CustomPlaybackTransportControlGlue
import org.jellyfin.androidtv.ui.playback.overlay.VideoPlayerAdapter
import java.util.Locale

class PlaybackSpeedAction(
	context: Context,
	customPlaybackTransportControlGlue: CustomPlaybackTransportControlGlue,
	playbackController: PlaybackController
) : CustomAction(context, customPlaybackTransportControlGlue) {
	private val speedController = VideoSpeedController(playbackController)
	private val speeds = VideoSpeedController.SpeedSteps.entries.toTypedArray()
	private var popup: PopupWindow? = null

	init {
		initializeWithIcon(R.drawable.ic_playback_speed)
	}


	private companion object {
		// Enough room for the radio button and the speed label in each column
		const val COLUMN_WIDTH_DP = 120
		const val COLUMN_COUNT = 3
	}
	override fun handleClickAction(
		playbackController: PlaybackController,
		videoPlayerAdapter: VideoPlayerAdapter,
		context: Context,
		view: View,
	) {
		videoPlayerAdapter.leanbackOverlayFragment.setFading(false)
		dismissPopup()

		// A dismissal that is not a selection comes from the back key and cancels the whole menu
		var dismissedBySelection = false
		// The grid fills row by row, so list the speeds column by column to keep them
		// ascending from top to bottom in each column
		val rowCount = (speeds.size + COLUMN_COUNT - 1) / COLUMN_COUNT
		val displaySpeeds = List(speeds.size) { speeds[(it % COLUMN_COUNT) * rowCount + it / COLUMN_COUNT] }
		val selectedIndex = displaySpeeds.indexOf(speedController.currentSpeed).coerceAtLeast(0)
		val labels = displaySpeeds.map { String.format(Locale.US, "%.2fx", it.speed) }

		val gridView = GridView(context).apply {
			numColumns = COLUMN_COUNT
			adapter = SpeedAdapter(context, labels, selectedIndex)
			choiceMode = AbsListView.CHOICE_MODE_SINGLE
		}
		val speedPopup = PopupWindow(
			gridView,
			// The radio button of the single choice layout is wide, give each column enough room
			(COLUMN_WIDTH_DP * COLUMN_COUNT * context.resources.displayMetrics.density).toInt(),
			ViewGroup.LayoutParams.WRAP_CONTENT,
			// Focusable, otherwise the remote control events stay on the playback screen
			true
		)
		// A background is required for the back key and outside touches to dismiss the popup
		speedPopup.setBackgroundDrawable(AppCompatResources.getDrawable(context, R.drawable.popup_menu_back))

		gridView.setOnItemClickListener { _, _, position, _ ->
			dismissedBySelection = true
			speedController.currentSpeed = displaySpeeds[position]
			speedPopup.dismiss()
			// A chosen speed applies right away and closes the whole settings menu
			videoPlayerAdapter.leanbackOverlayFragment.hideOverlay()
		}
		speedPopup.setOnDismissListener {
			videoPlayerAdapter.leanbackOverlayFragment.setFading(true)
			popup = null
			if (!dismissedBySelection) videoPlayerAdapter.leanbackOverlayFragment.hideOverlay()
		}

		popup = speedPopup
		// Open above the button, opening downward would cover the progress bar
		val backgroundPadding = Rect()
		speedPopup.background?.getPadding(backgroundPadding)
		gridView.measure(
			View.MeasureSpec.makeMeasureSpec(speedPopup.width, View.MeasureSpec.EXACTLY),
			View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
		)
		val popupHeight = gridView.measuredHeight + backgroundPadding.top + backgroundPadding.bottom
		speedPopup.showAsDropDown(view, 0, -view.height - popupHeight, Gravity.END)

		// Open the menu on the currently selected speed: check it, scroll it into view and focus it
		gridView.setItemChecked(selectedIndex, true)
		gridView.setSelection(selectedIndex)
		view.post { gridView.requestFocus() }
	}

	fun dismissPopup() {
		popup?.dismiss()
	}
}


	private class SpeedAdapter(
		context: Context,
		labels: List<String>,
		private val selectedIndex: Int,
	) : ArrayAdapter<String>(context, android.R.layout.simple_list_item_single_choice, labels) {
		override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
			val view = super.getView(position, convertView, parent)
			if (view is CheckedTextView) {
				view.isChecked = position == selectedIndex
			}
			return view
		}
	}
