package dev.hush.launcher.ui.pause

import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PauseViewModelTest {

    @Test
    fun `counts down from total to zero and fires onFinished once`() = runTest {
        var finished = 0
        val vm = PauseViewModel(
            totalSeconds = 3,
            elapsedRealtime = { testScheduler.currentTime },
            scope = backgroundScope,
            onFinished = { finished++ },
        )
        vm.start()
        runCurrent()
        assertEquals(3, vm.secondsLeft.value)
        advanceTimeBy(1_001); runCurrent()
        assertEquals(2, vm.secondsLeft.value)
        advanceTimeBy(2_001); runCurrent()
        assertEquals(0, vm.secondsLeft.value)
        assertEquals(1, finished)
        advanceTimeBy(5_000); runCurrent()
        assertEquals(1, finished) // never fires twice
    }

    @Test
    fun `countdown derives from monotonic clock not tick count`() = runTest {
        var finished = 0
        var fakeNow = 0L
        val vm = PauseViewModel(
            totalSeconds = 10,
            elapsedRealtime = { fakeNow },
            scope = backgroundScope,
            onFinished = { finished++ },
        )
        vm.start()
        runCurrent()
        // Simulate the process being suspended for 9.5s: monotonic time jumps.
        fakeNow = 9_500
        advanceTimeBy(300); runCurrent()
        assertEquals(1, vm.secondsLeft.value)
    }

    @Test
    fun `cancel stops the countdown and onFinished never fires`() = runTest {
        var finished = 0
        val vm = PauseViewModel(
            totalSeconds = 2,
            elapsedRealtime = { testScheduler.currentTime },
            scope = backgroundScope,
            onFinished = { finished++ },
        )
        vm.start()
        advanceTimeBy(1_000); runCurrent()
        vm.cancel()
        advanceTimeBy(10_000); runCurrent()
        assertEquals(0, finished)
    }

    @Test
    fun `start is idempotent`() = runTest {
        var finished = 0
        val vm = PauseViewModel(
            totalSeconds = 2,
            elapsedRealtime = { testScheduler.currentTime },
            scope = backgroundScope,
            onFinished = { finished++ },
        )
        vm.start()
        advanceTimeBy(1_000); runCurrent()
        vm.start() // must not restart the countdown
        advanceTimeBy(1_001); runCurrent()
        assertEquals(1, finished)
    }
}
