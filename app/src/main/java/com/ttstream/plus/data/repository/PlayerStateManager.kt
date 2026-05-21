package com.ttstream.plus.data.repository

import com.ttstream.plus.domain.model.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

// Oynatıcı durumunu yönetir ve hızlı kanal geçişini optimize eder
// Oxi-Test referans: basit ve hızlı oynatıcı yönetimi
@Singleton
class PlayerStateManager @Inject constructor() {

    private val _currentChannel = MutableStateFlow<Channel?>(null)
    val currentChannel: StateFlow<Channel?> = _currentChannel

    private val _recentChannels = MutableStateFlow<List<Channel>>(emptyList())
    val recentChannels: StateFlow<List<Channel>> = _recentChannels

    // Son izlenen kanalları tutar (max 10)
    fun addToRecent(channel: Channel) {
        val current = _recentChannels.value.toMutableList()
        current.removeAll { it.id == channel.id }
        current.add(0, channel)
        if (current.size > 10) {
            current.removeAt(current.lastIndex)
        }
        _recentChannels.value = current
        _currentChannel.value = channel
    }

    // Hızlı kanal geçişi için önceki/sonraki kanalı bulur
    fun getAdjacentChannel(currentIndex: Int, channelList: List<Channel>, direction: Int): Channel? {
        if (channelList.isEmpty()) return null
        val newIndex = (currentIndex + direction + channelList.size) % channelList.size
        return channelList.getOrNull(newIndex)
    }
}