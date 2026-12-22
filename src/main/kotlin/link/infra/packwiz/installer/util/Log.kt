package link.infra.packwiz.installer.util

object Log {
	inline fun <T> timed(phase: String, block: () -> T): T {
		val start = System.nanoTime()
		try {
			return block()
		} finally {
			info("$phase: ${(System.nanoTime() - start) / 1_000_000} ms")
		}
	}

	fun info(message: String) = println(message)

	fun warn(message: String) = println("[Warning] $message")
	fun warn(message: String, exception: Exception) = println("[Warning] $message: $exception")

	fun fatal(message: String) {
		println("[FATAL] $message")
	}
	fun fatal(message: String, exception: Exception) {
		println("[FATAL] $message: ")
		exception.printStackTrace()
	}
}