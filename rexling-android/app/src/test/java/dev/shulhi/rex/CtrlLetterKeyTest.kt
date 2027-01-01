package dev.shulhi.rex

import android.view.KeyEvent
import dev.shulhi.rex.CtrlLetterKey.Decision
import org.junit.Assert.*
import org.junit.Test

class CtrlLetterKeyTest {
    private fun decide(
        keyCode: Int = KeyEvent.KEYCODE_B, action: Int = KeyEvent.ACTION_DOWN,
        control: Boolean = true, shift: Boolean = false, alt: Boolean = false,
    ) = CtrlLetterKey.decide(keyCode, action, control, shift, alt)

    @Test fun ctrlLetterDownSendsTheControlByteAndUpIsConsumed() {
        assertEquals(Decision.SEND, decide())
        assertEquals(Decision.CONSUME, decide(action = KeyEvent.ACTION_UP))
        // The byte TerminalView sends for a SEND decision (tmux prefix is Ctrl+B).
        assertEquals("\u0002", TerminalInput.modified(CtrlLetterKey.letter(KeyEvent.KEYCODE_B).toString(), control = true, alt = false))
        assertEquals("\u0001", TerminalInput.modified(CtrlLetterKey.letter(KeyEvent.KEYCODE_A).toString(), control = true, alt = false))
        assertEquals("\u001a", TerminalInput.modified(CtrlLetterKey.letter(KeyEvent.KEYCODE_Z).toString(), control = true, alt = false))
        assertEquals('b', CtrlLetterKey.letter(KeyEvent.KEYCODE_B))
    }
    @Test fun plainShiftAltAndNonLetterKeysPassThrough() {
        assertEquals(Decision.PASS_THROUGH, decide(control = false))
        assertEquals(Decision.PASS_THROUGH, decide(shift = true))
        assertEquals(Decision.PASS_THROUGH, decide(alt = true))
        assertEquals(Decision.PASS_THROUGH, decide(action = KeyEvent.ACTION_UP, control = false))
        for (keyCode in listOf(KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_ESCAPE, KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_CTRL_LEFT)) {
            assertEquals(Decision.PASS_THROUGH, decide(keyCode = keyCode))
        }
    }
}
