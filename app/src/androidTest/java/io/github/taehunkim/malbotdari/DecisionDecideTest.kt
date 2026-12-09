package io.github.taehunkim.malbotdari

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.taehunkim.ondolsaem.sdk.DecisionAnswer
import io.github.taehunkim.ondolsaem.sdk.Decisions
import io.github.taehunkim.ondolsaem.sdk.OndolSaem
import io.github.taehunkim.ondolsaem.sdk.OndolSaemClient
import io.github.taehunkim.ondolsaem.sdk.decisionRequest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** OndolSaem's active decision model through the API 6 decide call (skipped on an older host or without a model). */
@RunWith(AndroidJUnit4::class)
class DecisionDecideTest {
    @Test fun receiptQuestionsInOneRequest() = runBlocking {
        val client = OndolSaemClient(ApplicationProvider.getApplicationContext())
        assumeTrue("host below API 6", runCatching { client.supports(OndolSaem.Api.V6) }.getOrDefault(false))
        val request = decisionRequest("lunch.jpg\n김밥천국 강남점 카드 결제 영수증 합계 12,000원") {
            boolean("receipt", Decisions.hypothesis("영수증"))
            boolean("trip", Decisions.hypothesis("여행"))
            choice("topic") { option("지출", "영수증, 결제, 구매"); option("여행", "여행 계획, 숙소"); option("업무", "회사 일, 회의") }
            score("amount", listOf("1만원 미만", "1만~10만원", "10만원 이상"), "결제 금액")
        }
        val t = System.currentTimeMillis()
        val a = runCatching { client.decide(request) }.getOrElse { assumeTrue("no decision model: $it", false); error("") }
        android.util.Log.i("DecisionDecideTest", "${System.currentTimeMillis() - t} ms: $a")
        // yes/no probabilities are only comparable within a model (EmbeddingGemma's are not calibrated)
        assertTrue((a.getValue("receipt") as DecisionAnswer.Bool).probability > (a.getValue("trip") as DecisionAnswer.Bool).probability)
        assertEquals("지출", (a.getValue("topic") as DecisionAnswer.Choice).selected)
        assertEquals(3, (a.getValue("amount") as DecisionAnswer.Score).probabilities.size)
    }

    /** The host cuts the text (8,000 characters, then the model's window): a long note must not fail. */
    @Test fun longTextIsCutNotRejected() = runBlocking {
        val client = OndolSaemClient(ApplicationProvider.getApplicationContext())
        assumeTrue("host below API 6", runCatching { client.supports(OndolSaem.Api.V6) }.getOrDefault(false))
        val text = "회의록: 신규 기능 출시 일정과 담당자를 정했다. " + "다음 분기 로드맵과 예산을 검토했다. ".repeat(400)
        val a = client.decide(decisionRequest(text) { boolean("work", Decisions.hypothesis("업무")) })
        android.util.Log.i("DecisionDecideTest", "long (${text.length} chars): $a")
        assertTrue(a.containsKey("work"))
    }
}
