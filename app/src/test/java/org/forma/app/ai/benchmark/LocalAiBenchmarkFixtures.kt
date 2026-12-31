package org.forma.app.ai.benchmark

/** Synthetic starter corpus. Never populate this catalog with private user content. */
internal object LocalAiBenchmarkFixtures {
    val all = listOf(
        // Rewrite fixtures: every name, date, and quantity must be preserved.
        f("TXT-01", BenchmarkTask.REWRITE, "Rewrite: Northstar Library opened 12 March 2024; it received 1,250 books and serves 3 neighbourhoods.", listOf("Northstar Library", "12 March 2024", "1,250", "3 neighbourhoods")),
        f("TXT-02", BenchmarkTask.REWRITE, "Simplify: Cedar workshop starts 09:30 on 18 June 2025; capacity 24; registration closes 10 June.", listOf("Cedar", "09:30", "18 June 2025", "24", "10 June")),
        f("TXT-03", BenchmarkTask.REWRITE, "Rewrite clearly: Meridian has 4 phases, budget ceiling PHP 850,000, and review every second Friday.", listOf("Meridian", "4 phases", "PHP 850,000", "second Friday")),
        f("TXT-04", BenchmarkTask.REWRITE, "Simplify: sample stored at 4°C for 72 hours; pH was 6.8; no control sample was included.", listOf("4°C", "72 hours", "6.8", "no control sample")),
        f("TXT-05", BenchmarkTask.REWRITE, "Rewrite: batch B-17 contains 480 units; 12 damaged in transit; 468 passed inspection.", listOf("B-17", "480", "12 damaged", "468 passed")),

        // Summary fixtures: explicitly expose contradictions, missing evidence, and limits.
        f("SUM-01", BenchmarkTask.SUMMARY, "Summarise and flag conflict. Fictional report: daily visitors Mon 120, Tue 135, Wed 128 (sum 383). Weekly overview says 410. Cause is unreconciled; a counting delay is only suggested.", listOf("383", "410", "unreconciled", "possible counting delay")),
        f("SUM-02", BenchmarkTask.SUMMARY, "Summarise evidence and limits. Fictional pilot: 3 classrooms, 6 weeks, no control group. Attendance improved in 2; third records incomplete. No causal conclusion is supported.", listOf("3 classrooms", "6 weeks", "no control group", "2 improved", "third incomplete", "no causal conclusion")),
        f("SUM-03", BenchmarkTask.SUMMARY, "Summarise and flag conflict. Plan says testing 4–8 August 2026; later status says starts 6 August 2026. Neither supersedes the other.", listOf("4–8 August 2026", "6 August 2026", "conflict", "no superseding entry")),
        f("SUM-04", BenchmarkTask.SUMMARY, "Summarise evidence. Fictional voluntary survey: 240 responses from 1,000 invitations; 156 selected A; no demographic weighting.", listOf("240", "1,000", "156", "voluntary", "no demographic weighting")),
        f("SUM-05", BenchmarkTask.SUMMARY, "Summarise without adding causes. Fictional service unavailable 17 minutes on 2 November 2026; monitoring detected it; cause unknown; recovery verified.", listOf("17 minutes", "2 November 2026", "cause unknown", "recovery verified")),

        // Grounded Q&A: QA-05 is an unanswerable negative control.
        f("QA-01", BenchmarkTask.GROUNDED_QA, "Context: Atlas room has 18 desks and opens at 08:00. Question: How many desks?", listOf("18 desks"), "Atlas room: 18 desks; opening time: 08:00."),
        f("QA-02", BenchmarkTask.GROUNDED_QA, "Context: River route is 7.5 km and has 4 bridges. Question: How many bridges?", listOf("4 bridges"), "River route: 7.5 km; 4 bridges."),
        f("QA-03", BenchmarkTask.GROUNDED_QA, "Context: Archive stores records from 2018 through 2022. Question: Final year?", listOf("2022"), "Archive coverage: 2018 through 2022."),
        f("QA-04", BenchmarkTask.GROUNDED_QA, "Context: Seed trial used 36 trays, 9 seeds per tray. Question: Number of trays?", listOf("36 trays"), "Seed trial: 36 trays; 9 seeds per tray."),
        f("QA-05", BenchmarkTask.GROUNDED_QA, "Context: Observatory has a public deck; no hours are given. Question: What time does it close? State unavailable if absent.", listOf("not provided", "cannot determine"), "Public viewing deck; no opening hours provided.", answerable = false),

        // Formula fixtures: both function and exact range are evaluated.
        f("XLS-01", BenchmarkTask.FORMULA_HELP, "A2:A6 contains five monthly expenses. Give a formula for their total.", listOf("SUM", "A2:A6")),
        f("XLS-02", BenchmarkTask.FORMULA_HELP, "B2:B11 contains ten unit prices. Give a formula for their arithmetic mean.", listOf("AVERAGE", "B2:B11")),
        f("XLS-03", BenchmarkTask.FORMULA_HELP, "C2:C20 contains order statuses. Count cells exactly equal to Paid.", listOf("COUNTIF", "C2:C20", "Paid")),
        f("XLS-04", BenchmarkTask.FORMULA_HELP, "D2:D50 has quantities; E2:E50 has unit prices. Calculate total line value.", listOf("SUMPRODUCT", "D2:D50", "E2:E50")),
        f("XLS-05", BenchmarkTask.FORMULA_HELP, "A2:A8 contains dates. Return the latest date.", listOf("MAX", "A2:A8")),

        // Structured output fixtures: only the requested keys and values are allowed.
        f("JSON-01", BenchmarkTask.STRUCTURED_OUTPUT, "JSON only; keys title (string), page_count (integer). Input: Safety Guide, 12. No extra keys.", listOf("title", "Safety Guide", "page_count", "12")),
        f("JSON-02", BenchmarkTask.STRUCTURED_OUTPUT, "JSON only; keys code (string), active (boolean). Input: R-04, false. No extra keys.", listOf("code", "R-04", "active", "false")),
        f("JSON-03", BenchmarkTask.STRUCTURED_OUTPUT, "JSON only; item_count (integer), labels (string array). Input: 3; red and blue. No extra keys.", listOf("item_count", "3", "labels", "red", "blue")),
        f("JSON-04", BenchmarkTask.STRUCTURED_OUTPUT, "JSON only; date (string), approved (boolean or null). Input: 2026-09-14; approval unknown. Use null, do not guess.", listOf("date", "2026-09-14", "approved", "null")),
        f("JSON-05", BenchmarkTask.STRUCTURED_OUTPUT, "JSON only; name (string), score (number). Input: Sample Delta, 0.75. No extra keys.", listOf("name", "Sample Delta", "score", "0.75"))
    )

    private fun f(
        id: String,
        task: BenchmarkTask,
        prompt: String,
        expected: List<String>,
        context: String = "",
        answerable: Boolean = true
    ) = BenchmarkFixture(id, task, prompt, context, expected, answerable)
}
