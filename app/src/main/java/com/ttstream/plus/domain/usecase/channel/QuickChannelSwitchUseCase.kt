package com.ttstream.plus.domain.usecase.channel

import com.ttstream.plus.data.repository.PlayerStateManager
import com.ttstream.plus.domain.model.Channel
import javax.inject.Inject

// Hızlı kanal geçişi Use Case'i
// Oxi-Test referans: minimum gecikme ile kanal değiştirme
class QuickChannelSwitchUseCase @Inject constructor(
    private val playerStateManager: PlayerStateManager
) {
    operator fun invoke(channelList: List<Channel>, direction: Direction): Channel? {
        val currentChannel = playerStateManager.currentChannel.value ?: return null
        val currentIndex = channelList.indexOfFirst { it.id == currentChannel.id }
        if (currentIndex == -1) return channelList.firstOrNull()

        val adjacentChannel = playerStateManager.getAdjacentChannel(
            currentIndex,
            channelList,
            direction.value
        )

        adjacentChannel?.let { playerStateManager.addToRecent(it) }
        return adjacentChannel
    }

    enum class Direction(val value: Int) {
        NEXT(1),
        PREVIOUS(-1)
    }
}