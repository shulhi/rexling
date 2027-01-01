package dev.shulhi.rex

import android.view.InputDevice
import android.view.KeyCharacterMap
import android.view.KeyEvent
import dev.shulhi.rex.BackKeyEscape.Decision
import org.junit.Assert.*
import org.junit.Test

class BackKeyEscapeTest {
    private fun decide(
        enabled: Boolean = true, controlled: Boolean = true,
        keyCode: Int = KeyEvent.KEYCODE_BACK, action: Int = KeyEvent.ACTION_DOWN,
        repeatCount: Int = 0, canceled: Boolean = false,
        source: Int = InputDevice.SOURCE_KEYBOARD, deviceId: Int = 7,
    ) = BackKeyEscape.decide(enabled, controlled, keyCode, action, repeatCount, canceled, source, deviceId)

    @Test fun physicalBackDownSendsEscapeOnceAndUpIsConsumedWithoutSending() {
        assertEquals(Decision.SEND_ESCAPE, decide())
        assertEquals(Decision.CONSUME, decide(action = KeyEvent.ACTION_UP))
    }
    @Test fun autoRepeatAndCanceledEventsDoNotSendAgain() {
        assertEquals(Decision.CONSUME, decide(repeatCount = 1))
        assertEquals(Decision.CONSUME, decide(repeatCount = 5))
        assertEquals(Decision.CONSUME, decide(action = KeyEvent.ACTION_UP, canceled = true))
        assertEquals(Decision.CONSUME, decide(canceled = true))
    }
    @Test fun disabledOrUncontrolledPassesThrough() {
        assertEquals(Decision.PASS_THROUGH, decide(enabled = false))
        assertEquals(Decision.PASS_THROUGH, decide(controlled = false))
        assertEquals(Decision.PASS_THROUGH, decide(enabled = false, action = KeyEvent.ACTION_UP))
    }
    @Test fun virtualAndNonKeyboardBackIsNeverRemapped() {
        assertEquals(Decision.PASS_THROUGH, decide(deviceId = KeyCharacterMap.VIRTUAL_KEYBOARD))
        assertEquals(Decision.PASS_THROUGH, decide(deviceId = KeyCharacterMap.VIRTUAL_KEYBOARD, action = KeyEvent.ACTION_UP))
        assertEquals(Decision.PASS_THROUGH, decide(source = InputDevice.SOURCE_DPAD))
        assertEquals(Decision.PASS_THROUGH, decide(source = 0))
    }
    @Test fun escapeAndOtherKeysAreUnaffected() {
        assertEquals(Decision.PASS_THROUGH, decide(keyCode = KeyEvent.KEYCODE_ESCAPE))
        assertEquals(Decision.PASS_THROUGH, decide(keyCode = KeyEvent.KEYCODE_ENTER))
        assertEquals(Decision.PASS_THROUGH, decide(keyCode = KeyEvent.KEYCODE_A))
    }
    @Test fun keyboardSourceMaskMayCarryOtherBits() {
        assertEquals(Decision.SEND_ESCAPE, decide(source = InputDevice.SOURCE_KEYBOARD or InputDevice.SOURCE_CLASS_BUTTON))
    }
}
