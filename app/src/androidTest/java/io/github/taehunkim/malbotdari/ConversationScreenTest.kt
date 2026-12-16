package io.github.taehunkim.malbotdari

import android.os.SystemClock
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import io.github.taehunkim.malbotdari.chat.ChatToolNames
import io.github.taehunkim.malbotdari.data.db.ChatMessageEntity
import io.github.taehunkim.malbotdari.data.db.ChatRole
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class ConversationScreenTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun showsFileCitationAndCanExpandTheSourceResult() {
        val c = (rule.activity.application as MalbotdariApp).container
        val dao = c.db.chatDao()
        val title = "Seaside field trip"
        val file = "Field notes.pdf"
        val capture = InstrumentationRegistry.getArguments().getString("capture") == "true"
        fun hold() { if (capture) SystemClock.sleep(2_800) }
        val id = runBlocking {
            c.settings.setOnboardingDone(true)
            c.chat.newSession().also { session ->
                dao.rename(session, title)
                dao.setTools(session, "", false)
                val now = System.currentTimeMillis()
                val prompt = ChatMessageEntity(sessionId = session, role = ChatRole.USER,
                    text = "Where does the field trip start?", createdAt = now)
                dao.insertMessage(prompt)
                dao.insertMessage(prompt.copy(role = ChatRole.TOOL, toolName = ChatToolNames.SEARCH,
                    toolArgs = """{"query":"seaside field trip"}""",
                    text = """[{"item_id":42,"name":"$file","kind":"doc"}]"""))
                dao.insertMessage(prompt.copy(role = ChatRole.ASSISTANT,
                    text = "Meet at the north pier at 9 AM. The route follows the marked coastal path. Source: $file."))
            }
        }
        try {
            val session = rule.onNodeWithText(title, substring = true)
            rule.waitUntil(10_000) { runCatching { session.assertIsDisplayed() }.isSuccess }
            hold()
            session.performClick()
            rule.onNodeWithTag("chat_input").assertIsDisplayed()
            rule.onNodeWithText(file).assertIsDisplayed()
            hold()
            rule.onNodeWithText("seaside field trip", substring = true, ignoreCase = false).performClick()
            rule.onAllNodesWithText(file).assertCountEquals(2)
            hold()
        } finally { runBlocking { c.chat.deleteSession(id) } }
    }
}
