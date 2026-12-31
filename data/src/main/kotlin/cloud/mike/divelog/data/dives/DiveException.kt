package cloud.mike.divelog.data.dives

sealed class DiveException(
    message: String? = null,
    cause: Throwable? = null,
) : Exception(message, cause) {
    class LocationNameTakenException : DiveException()
}
