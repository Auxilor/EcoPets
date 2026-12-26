package wiki.ecohub.ecopets.core.registry

import wiki.ecohub.config.LegacyLocation

/**
 * The eco category settings a folder can change from their defaults, kept apart so
 * [ConfigDrivenRegistry] stays within six constructor parameters.
 */
class CategoryOptions(
    /** The single-file layout this folder replaced, still read so old installs keep loading. */
    val legacyLocation: LegacyLocation? = null,
    /** Runs before this folder reloads, before its old entries are cleared. */
    val onBeforeReload: () -> Unit = {}
)
