
package com.rahmouni.tv

data class PortalConfig(
    val serverUrl: String = "",
    val username: String = "",
    val password: String = "",
    val macAddress: String = "",
    val portalType: PortalType = PortalType.XTREAM
)

enum class PortalType {
    XTREAM,
    STALKER
}
