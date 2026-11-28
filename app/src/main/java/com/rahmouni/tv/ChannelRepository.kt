
package com.rahmouni.tv

object ChannelRepository {

    private val channels = mutableListOf<Channel>()

    fun getChannels(): List<Channel> {
        return channels.toList()
    }

    fun addChannel(channel: Channel) {
        channels.add(channel)
    }

    fun removeChannel(channel: Channel) {
        channels.remove(channel)
    }

    fun clearChannels() {
        channels.clear()
    }

    fun searchChannels(query: String): List<Channel> {
        return channels.filter {
            it.name.contains(query, ignoreCase = true)
        }
    }
}
