/**
 * The list of features shown on the home page and in the navigation bar.
 *
 * When you add a feature, add one entry to [FEATURES] so people can find it.
 */

/**
 * A link to one feature of the app.
 *
 * @property name Short name shown in the nav bar, e.g. "Room booking".
 * @property path URL of the feature's main page, e.g. "/rooms".
 * @property description One sentence shown on the home page.
 */
data class FeatureLink(
    val name: String,
    val path: String,
    val description: String,
)

/** Every feature in the app. Add yours here (one line each). */
val FEATURES: List<FeatureLink> = listOf(
    // FeatureLink("Room booking", "/rooms", "Find and book a free study room."),
    FeatureLink("Alerts", "/alerts", "See room changes for your lectures."),
)
