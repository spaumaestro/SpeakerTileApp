package com.example.speakertile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.service.quicksettings.QSTile
import android.service.quicksettings.TileService
import android.os.Build

class SpeakerTileService: TileService(){
    private val listener=object: AudioManager.OnAudioDevicesAddedCallback(){
        override fun onAudioDevicesAdded(p0:MutableList<AudioDeviceInfo>?) { if(!AudioSwitcher.speakerForced) refresh() }
        override fun onAudioDevicesRemoved(p0:MutableList<AudioDeviceInfo>?) { if(AudioSwitcher.speakerForced) { AudioSwitcher.restoreAuto(this@SpeakerTileService); refresh() } else refresh() }
    }
    override fun onStartListening(){ super.onStartListening(); (getSystemService(Context.AUDIO_SERVICE) as AudioManager).registerOnAudioDevicesAddedCallback(listener, null); refresh() }
    override fun onStopListening(){ super.onStopListening(); runCatching{ (getSystemService(Context.AUDIO_SERVICE) as AudioManager).unregisterOnAudioDevicesAddedCallback(listener) } }
    override fun onClick(){ super.onClick(); val on=AudioSwitcher.toggle(this); refresh(); /* visual feedback via toast-free tile state only */ }
    override fun onTileAdded(){ super.onTileAdded(); refresh() }
    private fun refresh(){
        qsTile?.apply{
            state=if(AudioSwitcher.speakerForced) QSTile.State.ACTIVE else QSTile.State.INACTIVE
            label=if(AudioSwitcher.speakerForced) "Speaker ON" else "Speaker / BT"
            subtitle=if(AudioSwitcher.speakerForced) "Forcing phone speaker" else if(AudioSwitcher.isExternalActive(this@SpeakerTileService)) "Tap: use phone speaker" else "Tap: force speaker"
            icon=Icon.createWithResource(this@SpeakerTileService, R.drawable.ic_tile)
            updateTile()
        }
    }
}
