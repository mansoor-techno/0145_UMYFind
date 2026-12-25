package id.ac.umy.umyfind.ui.components

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Lets a tab screen with unsaved input ask the user before another bottom tab opens (FILE-2).
 * The screen sets [onLeave]; it receives the action that opens the other tab.
 */
class LeaveGuard {
    var onLeave: ((openTab: () -> Unit) -> Unit)? = null

    fun run(openTab: () -> Unit) {
        val ask = onLeave
        if (ask != null) ask(openTab) else openTab()
    }
}

val LocalLeaveGuard = staticCompositionLocalOf { LeaveGuard() }
