package com.example.speakertile
import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.util.Log

/** Power-efficient: no service/polling. Only runs on tile tap.
 *  Speaker mode: MODE_IN_CALL + speakerphone=true bypasses BT SCO / wired headset routing
 *  on most Xiaomi/HyperOS builds without disconnecting the device. Auto-reverts
 *  when a call ends / BT disconnects (see onAudioDevicesChanged) and on app restart.
 *  Alternative fallback: MODE_NORMAL + setCommunicationDevice(null) on API 31+.
 */
object AudioSwitcher {
    private const val TAG="SpeakerTile"
    @Volatile var speakerForced=false
    private fun am(ctx:Context)= ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun isExternalActive(ctx:Context):Boolean{
        return am(ctx).devices.any{ it.type==AudioDeviceInfo.TYPE_BLUETOOTH_SCO || it.type==AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || it.type==AudioDeviceInfo.TYPE_WIRED_HEADPHONES || it.type==AudioDeviceInfo.TYPE_WIRED_HEADSET || it.type==AudioDeviceInfo.TYPE_BLE_HEADSET || it.type==AudioDeviceInfo.TYPE_BLE_SPEAKER }
    }
    fun forceSpeaker(ctx:Context){
        val a=am(ctx)
        try{
            if(android.os.Build.VERSION.SDK_INT>=31){ runCatching{ a.setCommunicationDevice(null) } }
            a.mode=AudioManager.MODE_IN_CALL
            a.isSpeakerphoneOn=true
            speakerForced=true
            Log.i(TAG,"Forced speaker")
        }catch(e:Exception){ Log.e(TAG,"forceSpeaker",e) }
    }
    fun restoreAuto(ctx:Context){
        val a=am(ctx)
        try{
            a.isSpeakerphoneOn=false
            a.mode=AudioManager.MODE_NORMAL
            speakerForced=false
        }catch(e:Exception){ Log.e(TAG,"restore",e) }
    }
    fun toggle(ctx:Context):Boolean{ return if(speakerForced){ restoreAuto(ctx); false } else { forceSpeaker(ctx); true } }
}
