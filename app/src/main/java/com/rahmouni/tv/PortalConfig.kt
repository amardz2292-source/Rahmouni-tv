
package com.rahmouni.tv

data class PortalConfig(
    val serverUrl: String = "",
    val username: String = "",
    val password: String = "",
    val macAddress: String = "",
    val portalType: PortalType = PortalType.XTREAM
) {
    fun isValid(): Boolean {
        return when (portalType) {
            PortalType.XTREAM ->
                serverUrl.isNotBlank() &&
                username.isNotBlank() &&
                password.isNotBlank()

            PortalType.STALKER ->
                serverUrl.isNotBlank() &&
                macAddress.isNotBlank()
        }
    }
}

enum class PortalType {
    XTREAM,
    STALKER
}
