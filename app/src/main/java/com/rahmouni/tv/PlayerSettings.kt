
package com.rahmouni.tv

enum class VideoAspectRatio(val label: String) {
    FIT("Fit"),
    FILL("Fill"),
    RATIO_16_9("16:9"),
    RATIO_4_3("4:3"),
    ZOOM("Zoom")
}

object PlayerSettings {

    var aspectRatio: VideoAspectRatio =
        VideoAspectRatio.FIT

    var isFullscreen: Boolean = false

    var autoplay: Boolean = true
}
