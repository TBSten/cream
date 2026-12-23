package me.tbsten.cream.ksp.testing.snapshot

/** Thrown when [assertMatchesSnapshot] is called with a block that adds no facet. */
internal class SnapshotWithoutFacetException(
    val snapshotName: String,
) : IllegalArgumentException(
        "assertMatchesSnapshot(\"$snapshotName\") got no facet. " +
            "The golden file would be empty, so the test would check nothing. " +
            "Add at least one facet inside its block.",
    )
