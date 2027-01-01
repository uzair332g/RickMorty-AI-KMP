package io.github.uzair332g.rickmorty.ai

// "(ID 8)", "(IDs: 8, 12)" or "(character ID 8)", with the space before it.
private val ID_IN_BRACKETS =
    Regex("""\s*\((?:character |episode |location )?IDs?:?\s*#?\d+(?:,\s*\d+)*\)""", RegexOption.IGNORE_CASE)

/**
 * The model's answer as the chat shows it. Models sometimes use bold text or add internal IDs even when told not to,
 * and the chat shows plain text for people.
 */
internal fun String.toAnswerText(): String = replace("**", "").replace(ID_IN_BRACKETS, "")
