package com.lastwave.app.almadih

/**
 * Three-way merge of favorites. [base] is what phone and server agreed on last time, so what is
 * missing on one side since then was removed there, and what is new was added there.
 */
internal data class Upload(val add: Set<String>, val remove: Set<String>)

internal data class Download(val add: Set<String>, val remove: Set<String>)

internal fun uploadOf(local: Set<String>, base: Set<String>) = Upload(add = local - base, remove = base - local)

/** [server] is the server's list after it applied the upload. */
internal fun downloadOf(local: Set<String>, base: Set<String>, server: Set<String>) =
    Download(add = server - local, remove = (base intersect local) - server)
