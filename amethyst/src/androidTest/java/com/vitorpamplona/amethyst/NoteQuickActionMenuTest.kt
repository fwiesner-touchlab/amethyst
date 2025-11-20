/**
 * Copyright (c) 2024 Vitor Pamplona
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to use,
 * copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the
 * Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
 * FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
 * COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN
 * AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package com.vitorpamplona.amethyst

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.vitorpamplona.amethyst.model.Note
import com.vitorpamplona.amethyst.model.User
import com.vitorpamplona.amethyst.ui.navigation.EmptyNav
import com.vitorpamplona.amethyst.ui.note.NoteQuickActionMenu
import com.vitorpamplona.amethyst.ui.screen.loggedIn.AccountViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Rule
import org.junit.Test

class NoteQuickActionMenuTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testEditDraftTriggersEditCallbackButNotDismiss() {
        // The note has to be a draft and user not null
        // (the logged user is actually defined in accountViewModel.isLoggedUser)
        val note = mockk<Note>(relaxed = true)
        every { note.isDraft() } returns true
        every { note.author } returns mockk(relaxed = true)

        // mock "isLoggedUser" because the user has to be the owner of the note
        val accountViewModel = mockk<AccountViewModel>(relaxed = true)
        every { accountViewModel.isLoggedUser(any<User>()) } returns true

        // Mock callbacks so we can check if they are called
        val onDismiss = mockk<() -> Unit>(relaxed = true)
        val onWantsToEditDraft = mockk<() -> Unit>(relaxed = true)

        composeTestRule.setContent {
            NoteQuickActionMenu(
                note = note,
                onDismiss = onDismiss,
                onWantsToEditDraft = onWantsToEditDraft,
                accountViewModel = accountViewModel,
                nav = EmptyNav,
            )
        }

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        composeTestRule
            .onNodeWithText(context.getString(R.string.edit_draft))
            .performClick()

        // Verify onWantsToEditDraft is called
        verify { onWantsToEditDraft.invoke() }

        // Verify onDismiss is NOT called
        verify(exactly = 0) { onDismiss.invoke() }
    }
}
