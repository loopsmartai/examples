package com.loopsai.chatexample.data

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf
import com.loopsai.chat.LoopsHeaderAction
import com.loopsai.chat.LoopsHeaderLayout
import com.loopsai.chatexample.chat.ChatIntent
import com.loopsai.chatexample.model.Product

enum class ChatPresentation(val title: String) {
    SHEET("Bottom sheet"),
    FULL_SCREEN("Full screen")
}

data class ChatConfigOverrides(
    val showCloseButton: Boolean? = null,
    val closeButtonSlotWidthDp: Int? = null,
    val headerLayout: LoopsHeaderLayout? = null,
    val agentPath: String? = null
)

enum class TestResult(val title: String) {
    UNTESTED("Untested"),
    PASSED("Passed"),
    FAILED("Failed")
}

enum class ScenarioAction { OPEN, OPEN_WITH_PRODUCT, SEARCH, ASK_ABOUT_PRODUCT, VIRTUAL_TRY_ON, SUGGEST_SIZE }

data class TestScenario(
    val id: String,
    val title: String,
    val expectation: String,
    val action: ScenarioAction = ScenarioAction.OPEN,
    val presentation: ChatPresentation? = null,
    val overrides: ChatConfigOverrides = ChatConfigOverrides()
) {
    fun intent(sampleProduct: Product?): ChatIntent {
        val product = sampleProduct?.sdkProductContext.orEmpty()
        return when (action) {
            ScenarioAction.OPEN, ScenarioAction.OPEN_WITH_PRODUCT -> ChatIntent.Open
            ScenarioAction.SEARCH -> ChatIntent.Search("shirt")
            ScenarioAction.ASK_ABOUT_PRODUCT -> ChatIntent.AskAboutProduct(product)
            ScenarioAction.VIRTUAL_TRY_ON -> ChatIntent.VirtualTryOn(product)
            ScenarioAction.SUGGEST_SIZE -> ChatIntent.SuggestSize
        }
    }

    fun seedProduct(sampleProduct: Product?): Map<String, String>? = when (action) {
        ScenarioAction.OPEN_WITH_PRODUCT, ScenarioAction.SUGGEST_SIZE -> sampleProduct?.sdkProductContext
        else -> null
    }

    companion object {
        val all = listOf(
            TestScenario(
                "sheet-lab",
                "Sheet lab",
                "Opens a seeded chat with products and outfits. Product details and outfit sheets open below the header, dim the header and the close button, cascade 8 px when stacked, and the close button closes the top sheet first.",
                overrides = ChatConfigOverrides(agentPath = "sheet-lab")
            ),
            TestScenario(
                "open-sheet",
                "Open as bottom sheet",
                "Close button top-right, favorites 12 dp to its left, header icons vertically aligned with it. Tapping outside or the close button dismisses.",
                presentation = ChatPresentation.SHEET
            ),
            TestScenario(
                "open-full-screen",
                "Open full screen",
                "Chat covers the whole screen below the status bar with the same header. The close button dismisses it.",
                presentation = ChatPresentation.FULL_SCREEN
            ),
            TestScenario(
                "panels-share-header",
                "Panels share the header",
                "History, favorites, product details, cart and try-on screens keep the same header height and position. Panels show a dismiss chevron on the left and leave the close button area free."
            ),
            TestScenario(
                "product-search",
                "AI product search",
                "Starts a fresh conversation and shows product results for the query.",
                action = ScenarioAction.SEARCH
            ),
            TestScenario(
                "ask-about-product",
                "Ask about a product",
                "The product card appears above the input. No message is sent automatically.",
                action = ScenarioAction.ASK_ABOUT_PRODUCT
            ),
            TestScenario(
                "virtual-try-on",
                "Virtual try-on",
                "The try-on flow opens for the product and every try-on screen keeps the shared header.",
                action = ScenarioAction.VIRTUAL_TRY_ON
            ),
            TestScenario(
                "suggest-size",
                "Size suggestion",
                "The size guidance flow starts for the product.",
                action = ScenarioAction.SUGGEST_SIZE
            ),
            TestScenario(
                "product-context",
                "Product context",
                "The assistant answers with the current product in context.",
                action = ScenarioAction.OPEN_WITH_PRODUCT
            ),
            TestScenario(
                "close-button-hidden",
                "Close button hidden",
                "No native close button and no reserved gap: favorites sit at the right edge. Back or tapping outside dismisses.",
                presentation = ChatPresentation.SHEET,
                overrides = ChatConfigOverrides(showCloseButton = false)
            ),
            TestScenario(
                "wide-close-slot",
                "Wider close button slot",
                "With closeButtonSlotWidthDp 56, favorites sit 20 dp further from the close button than the default.",
                overrides = ChatConfigOverrides(closeButtonSlotWidthDp = 56)
            ),
            TestScenario(
                "custom-header-layout",
                "Custom header layout",
                "Favorites then history on the left, only the cart on the right next to the close button.",
                overrides = ChatConfigOverrides(
                    headerLayout = LoopsHeaderLayout(
                        left = listOf(LoopsHeaderAction.FAVORITES, LoopsHeaderAction.HISTORY),
                        right = listOf(LoopsHeaderAction.CART)
                    )
                )
            ),
            TestScenario(
                "product-link",
                "Product link",
                "Go to Product opens the product page in a Custom Tab over the chat. Native product routing is not wired in this sample yet."
            )
        )
    }
}

object TestResults {
    private const val PREFS = "loops.testResults"
    private val results = mutableStateMapOf<String, TestResult>()

    fun load(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        results.clear()
        prefs.all.forEach { (id, value) ->
            TestResult.entries.firstOrNull { it.name == value }?.let { results[id] = it }
        }
    }

    fun get(scenario: TestScenario): TestResult = results[scenario.id] ?: TestResult.UNTESTED

    fun set(context: Context, scenario: TestScenario, result: TestResult) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        if (result == TestResult.UNTESTED) {
            results.remove(scenario.id)
            prefs.remove(scenario.id)
        } else {
            results[scenario.id] = result
            prefs.putString(scenario.id, result.name)
        }
        prefs.apply()
    }

    fun reset(context: Context) {
        results.clear()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun count(result: TestResult): Int = TestScenario.all.count { get(it) == result }
}
