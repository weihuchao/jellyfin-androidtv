package org.jellyfin.androidtv.ui.playback.nextup

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.jellyfin.androidtv.preference.constant.NEXTUP_TIMER_DISABLED
import org.jellyfin.androidtv.preference.constant.NEXTUP_TIMER_NO_WAIT

class NextUpDecisionTests : FunSpec({
	test("NextUpDecision waits for the user when the timer is disabled") {
		NextUpDecision.timeoutAction(NEXTUP_TIMER_DISABLED) shouldBe NextUpTimeoutAction.WAIT_FOREVER
	}

	test("NextUpDecision plays the next item right away when there is no wait") {
		NextUpDecision.timeoutAction(NEXTUP_TIMER_NO_WAIT) shouldBe NextUpTimeoutAction.PLAY_NOW
	}

	test("NextUpDecision counts down when a duration is configured") {
		NextUpDecision.timeoutAction(7000) shouldBe NextUpTimeoutAction.COUNTDOWN
	}

	test("NextUpDecision puts the slider on the first step when the timer is disabled") {
		NextUpDecision.timeoutToSliderPosition(NEXTUP_TIMER_DISABLED) shouldBe -1f
	}

	test("NextUpDecision puts the slider on the second step when there is no wait") {
		NextUpDecision.timeoutToSliderPosition(NEXTUP_TIMER_NO_WAIT) shouldBe 0f
	}

	test("NextUpDecision puts the slider on the seconds of the timeout") {
		NextUpDecision.timeoutToSliderPosition(5000) shouldBe 5f
	}

	test("NextUpDecision disables the timer on the first slider step") {
		NextUpDecision.sliderPositionToTimeout(-1f) shouldBe NEXTUP_TIMER_DISABLED
	}

	test("NextUpDecision does not wait on the second slider step") {
		NextUpDecision.sliderPositionToTimeout(0f) shouldBe NEXTUP_TIMER_NO_WAIT
	}

	test("NextUpDecision uses the seconds of the slider step as the timeout") {
		NextUpDecision.sliderPositionToTimeout(5f) shouldBe 5000
	}

	test("NextUpDecision shows the still watching screen first") {
		NextUpDecision.nextItemAction(
			stillWatchingEnabled = true,
			showStillWatching = true,
			nextUpEnabled = true,
			nextUpTimeoutMillis = 7000,
		) shouldBe NextItemAction.SHOW_STILL_WATCHING
	}

	test("NextUpDecision shows the next up screen when there is a countdown") {
		NextUpDecision.nextItemAction(
			stillWatchingEnabled = false,
			showStillWatching = false,
			nextUpEnabled = true,
			nextUpTimeoutMillis = 7000,
		) shouldBe NextItemAction.SHOW_NEXT_UP
	}

	test("NextUpDecision shows the next up screen when the user has to wait forever") {
		NextUpDecision.nextItemAction(
			stillWatchingEnabled = false,
			showStillWatching = false,
			nextUpEnabled = true,
			nextUpTimeoutMillis = NEXTUP_TIMER_DISABLED,
		) shouldBe NextItemAction.SHOW_NEXT_UP
	}

	test("NextUpDecision plays the next item right away without a wait") {
		NextUpDecision.nextItemAction(
			stillWatchingEnabled = false,
			showStillWatching = false,
			nextUpEnabled = true,
			nextUpTimeoutMillis = NEXTUP_TIMER_NO_WAIT,
		) shouldBe NextItemAction.PLAY_NEXT
	}

	test("NextUpDecision plays the next item right away when the next up screen is disabled") {
		NextUpDecision.nextItemAction(
			stillWatchingEnabled = false,
			showStillWatching = false,
			nextUpEnabled = false,
			nextUpTimeoutMillis = 7000,
		) shouldBe NextItemAction.PLAY_NEXT
	}

	test("NextUpDecision plays the next item right away when the still watching screen is not shown now") {
		NextUpDecision.nextItemAction(
			stillWatchingEnabled = true,
			showStillWatching = false,
			nextUpEnabled = false,
			nextUpTimeoutMillis = 7000,
		) shouldBe NextItemAction.PLAY_NEXT
	}
})
